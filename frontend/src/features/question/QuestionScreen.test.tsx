import { act, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { BRANCH_PATH, INVITE_CODE, memberId, QUESTION_PATH, questionExample, readAt } from '../../test/examples'
import { claimSubstituteAction, submitGuessAction } from './actions'
import { QuestionScreen } from './QuestionScreen'

const router = vi.hoisted(() => ({ refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ claimSubstituteAction: vi.fn(), submitGuessAction: vi.fn() }))

const claim = vi.mocked(claimSubstituteAction)
const guess = vi.mocked(submitGuessAction)
type Question = ReturnType<typeof questionExample>
const answer = vi.fn<() => Promise<Response>>()
const nowOnServer = (question: Question) => answer.mockImplementation(async () => Response.json(readAt(question)))
const show = (question: Question) => render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(question)} />)
const fiveSeconds = () => act(() => vi.advanceTimersByTimeAsync(5_000))

const guessed: Question = {
  ...questionExample('guessingOther'),
  viewer: { ...questionExample('guessingOther').viewer, canGuess: false, guessedMemberId: memberId(4) },
}

beforeEach(() => {
  vi.resetAllMocks()
  vi.stubGlobal('fetch', answer)
})

afterEach(() => {
  vi.useRealTimers()
  vi.unstubAllGlobals()
})

describe('QuestionScreen', () => {
  it('follows the round while others play it', async () => {
    vi.useFakeTimers()
    nowOnServer(questionExample('answeringOther'))
    show(questionExample('waiting'))
    expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent('민지 님의 질문')
    expect(screen.getByRole('link', { name: /지점으로/ })).toHaveAttribute('href', BRANCH_PATH)

    await fiveSeconds()
    expect(screen.getByText('대타가 정해졌어요. 지금 답을 쓰고 있어요.')).toBeInTheDocument()

    nowOnServer(questionExample('guessingOther'))
    await fiveSeconds()
    expect(screen.getByText('이 답, 누가 썼을까요?')).toBeInTheDocument()

    nowOnServer(questionExample('revealed'))
    await fiveSeconds()
    expect(screen.getByText('준호', { selector: 'b' })).toBeInTheDocument()
    expect(answer).toHaveBeenLastCalledWith(`${QUESTION_PATH}/latest`, expect.anything())
  })

  it('keeps my pick while it reads again', async () => {
    vi.useFakeTimers()
    nowOnServer(questionExample('guessingOther'))
    show(questionExample('guessingOther'))
    fireEvent.click(screen.getByLabelText('도윤'))

    await fiveSeconds()

    expect(screen.getByLabelText('도윤')).toBeChecked()
  })

  it('does not go back when an older read arrives after my guess', async () => {
    let arrive: (response: Response) => void = () => {}
    answer.mockReturnValueOnce(new Promise((resolve) => (arrive = resolve)))
    answer.mockReturnValue(new Promise(() => {}))
    guess.mockResolvedValue({ ok: true, value: guessed })
    show(questionExample('guessingOther'))
    fireEvent.click(screen.getByLabelText('도윤'))
    fireEvent.click(screen.getByRole('button', { name: '도윤 님으로 정하기' }))
    await screen.findByText('도윤 님을 골랐어요')

    await act(async () => arrive(Response.json(readAt(questionExample('guessingOther')))))

    expect(screen.getByText('도윤 님을 골랐어요')).toBeInTheDocument()
  })

  it.each([
    ['refused', () => claim.mockResolvedValue({ ok: false, code: 'STATUS_CHANGED' })],
    ['lost on the way', () => claim.mockRejectedValue(new TypeError('Failed to fetch'))],
  ])('reads again at once when what I did is %s', async (_how, end) => {
    end()
    answer.mockReturnValue(new Promise(() => {}))
    show(questionExample('waiting'))
    nowOnServer(questionExample('guessingOther'))

    fireEvent.click(screen.getByRole('button', { name: '대타 서기' }))

    // Sooner than the next read of its own, which would be five seconds later.
    await waitFor(() => expect(screen.getByText('이 답, 누가 썼을까요?')).toBeInTheDocument(), { timeout: 1_000 })
  })

  it('opens the page anew when I am no longer a member', async () => {
    answer.mockResolvedValue(Response.json({ code: 'MEMBER_REQUIRED' }, { status: 401 }))
    show(questionExample('waiting'))

    await waitFor(() => expect(router.refresh).toHaveBeenCalledTimes(1))
  })
})
