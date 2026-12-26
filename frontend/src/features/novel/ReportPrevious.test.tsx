import { fireEvent, render, screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { reportPreviousAction } from './actions'
import { latestTurn, TURN_ID } from './examples'
import { WriteSentence } from './WriteSentence'

vi.mock('next/navigation', () => ({ useRouter: () => ({ push: vi.fn() }) }))
vi.mock('./actions', () => ({
  addSentenceAction: vi.fn(),
  reportPreviousAction: vi.fn(),
  skipTurnAction: vi.fn(),
  takeTurnAction: vi.fn(),
}))

const report = vi.mocked(reportPreviousAction)
const BAD = '그사이 간호사가 고등어를 들고 나와 내 이름을 불렀다.'
const NEXT = '새벽 3시, 냉장고가 먼저 말을 걸었다.'
const MINE = '나는 마취가 되느냐고 물었고, 고등어가 천천히 고개를 끄덕였다.'
const next = latestTurn({ turnId: '00000000-0000-4000-8000-0000000000b2', previousSentence: NEXT })
const paper = () => screen.getByRole('textbox', { name: '다음 문장' })
const press = (name: string) => fireEvent.click(screen.getByRole('button', { name }))

beforeEach(() => {
  vi.resetAllMocks()
  render(<WriteSentence first={latestTurn()} />)
  fireEvent.change(paper(), { target: { value: MINE } })
})

describe('reporting the sentence before', () => {
  it('asks once more and changes nothing when it is called off', () => {
    press('앞 문장 신고')
    expect(screen.getByText('앞 문장을 신고할까요?')).toBeInTheDocument()

    press('취소')

    expect(report).not.toHaveBeenCalled()
    expect(screen.getByText(BAD)).toBeInTheDocument()
    expect(paper()).toHaveValue(MINE)
    expect(screen.getByRole('button', { name: '이 문장 보태기' })).toBeEnabled()
  })

  it('brings another novel and keeps the text', async () => {
    report.mockResolvedValue({ ok: true, value: next })
    press('앞 문장 신고')
    press('신고하고 다른 소설 받기')

    expect(await screen.findByText(NEXT)).toBeInTheDocument()
    expect(report.mock.calls).toEqual([[TURN_ID]])
    expect(screen.queryByText(BAD)).not.toBeInTheDocument()
    expect(screen.getByText('신고했어요. 다른 소설을 가져왔어요.')).toBeInTheDocument()
    expect(paper()).toHaveValue(MINE)
  })

  it('says when it was asked too often and leaves the turn', async () => {
    report.mockResolvedValue({ ok: false, code: 'REPORT_LIMIT' })
    press('앞 문장 신고')
    press('신고하고 다른 소설 받기')

    expect(await screen.findByRole('alert')).toHaveTextContent('신고는 한 시간에 5번까지 할 수 있어요.')
    expect(screen.queryByRole('button', { name: '앞 문장 신고' })).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: '이 문장 보태기' })).toBeEnabled()
    expect(paper()).toHaveValue(MINE)
  })

  it('can be sent again after the connection was lost', async () => {
    report.mockRejectedValueOnce(new Error('offline')).mockResolvedValue({ ok: true, value: next })
    press('앞 문장 신고')
    press('신고하고 다른 소설 받기')
    expect(await screen.findByRole('alert')).toHaveTextContent('연결이 끊겨')

    press('신고하고 다른 소설 받기')

    expect(await screen.findByText(NEXT)).toBeInTheDocument()
  })

  it('forgets the lost connection when it is called off, and gives the keyboard back', async () => {
    report.mockRejectedValueOnce(new Error('offline'))
    press('앞 문장 신고')
    press('신고하고 다른 소설 받기')
    await screen.findByRole('alert')

    press('취소')

    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: '앞 문장 신고' })).toHaveFocus()
  })
})
