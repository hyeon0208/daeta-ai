import { act, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { BRANCH_PATH, branchExample, INVITE_CODE, QUESTION_ID, QUESTION_PATH, readAt } from '../../test/examples'
import { askQuestionAction } from './actions'
import { BranchScreen } from './BranchScreen'

const router = vi.hoisted(() => ({ push: vi.fn(), refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ askQuestionAction: vi.fn() }))

const ask = vi.mocked(askQuestionAction)
const answer = vi.fn<() => Promise<Response>>()
const branchNow = (changes = {}) => answer.mockImplementation(async () => Response.json(readAt(branchExample(changes))))
const fiveSeconds = () => act(() => vi.advanceTimersByTimeAsync(5_000))

const newQuestion = {
  questionId: QUESTION_ID,
  text: '주말에 뭐 하면 좋을까?',
  department: 'MOM_NAGGING',
  status: 'WAITING',
  askerNickname: '준호',
  createdAt: '2026-12-25T12:00:00Z',
} as const

beforeEach(() => {
  vi.resetAllMocks()
  vi.useFakeTimers()
  vi.stubGlobal('fetch', answer)
  branchNow()
})

afterEach(() => {
  vi.useRealTimers()
  vi.unstubAllGlobals()
})

describe('BranchScreen', () => {
  it('shows what others did without touching what I am writing', async () => {
    render(<BranchScreen inviteCode={INVITE_CODE} first={readAt(branchExample())} />)
    fireEvent.change(screen.getByLabelText('질문'), { target: { value: '쓰는 중인 질문' } })
    fireEvent.click(screen.getByLabelText('사투리'))
    branchNow({ questions: [newQuestion] })

    await fiveSeconds()

    expect(screen.getByRole('link', { name: /주말에 뭐 하면 좋을까/ })).toHaveAttribute('href', QUESTION_PATH)
    expect(screen.getByText('대타 구하는 중')).toBeInTheDocument()
    expect(screen.getByLabelText('질문')).toHaveValue('쓰는 중인 질문')
    expect(screen.getByLabelText('사투리')).toBeChecked()
    expect(answer).toHaveBeenLastCalledWith(`${BRANCH_PATH}/latest`, expect.anything())
  })

  it('opens the question box as soon as enough friends came', async () => {
    const waiting = branchExample({ membersNeeded: 1, canAsk: false })
    render(<BranchScreen inviteCode={INVITE_CODE} first={readAt(waiting)} />)
    expect(screen.queryByLabelText('질문')).not.toBeInTheDocument()

    await fiveSeconds()

    expect(screen.getByLabelText('질문')).toBeInTheDocument()
  })

  it('keeps the last view and says so while the connection is broken', async () => {
    render(<BranchScreen inviteCode={INVITE_CODE} first={readAt(branchExample())} />)
    answer.mockRejectedValue(new TypeError('Failed to fetch'))

    await fiveSeconds()

    expect(screen.getByText('연결이 끊겼어요. 다시 연결되면 이어서 보여 드릴게요.')).toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent('수요일 야식방')
  })

  it('reads again at once when my question is refused, and shows where things stand', async () => {
    vi.useRealTimers()
    ask.mockResolvedValue({ ok: false, code: 'OPEN_QUESTION_EXISTS' })
    render(<BranchScreen inviteCode={INVITE_CODE} first={readAt(branchExample())} />)
    fireEvent.change(screen.getByLabelText('질문'), { target: { value: '하나 더' } })
    fireEvent.click(screen.getByLabelText('밈'))
    branchNow({ canAsk: false, questions: [{ ...newQuestion, askerNickname: '민지' }] })

    fireEvent.click(screen.getByRole('button', { name: '질문 보내기' }))

    await waitFor(() => expect(screen.getByRole('link', { name: '내가 올린 질문 보기' })).toBeInTheDocument(), { timeout: 1_000 })
  })
})
