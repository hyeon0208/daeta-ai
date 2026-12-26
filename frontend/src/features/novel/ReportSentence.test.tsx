import { fireEvent, render, screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { reportSentenceAction } from './actions'
import { NOVEL_ID, novelExample } from './examples'
import { NovelReader } from './NovelReader'

vi.mock('next/navigation', () => ({ useRouter: () => ({ push: vi.fn() }) }))
vi.mock('./actions', () => ({ takeTurnAction: vi.fn(), reportSentenceAction: vi.fn() }))

const report = vi.mocked(reportSentenceAction)
const BAD = '갈매기 한 마리가 번호표를 뽑더니 내 앞에 앉았다.'
const FIRST = '엘리베이터가 4층에서 멈췄고, 문이 열리자 바다 냄새가 났다.'
const HIDDEN = '[신고되어 확인 중인 문장이에요]'
const button = (name: string | RegExp) => screen.getByRole('button', { name })
const press = (name: string | RegExp) => fireEvent.click(button(name))
const show = (state: 'SHOWN' | 'REPORTED' | 'REMOVED' = 'SHOWN') => {
  const novel = novelExample()
  if (state !== 'SHOWN') novel.sentences[2] = { ...novel.sentences[2], text: null, state }
  render(<NovelReader novelId={NOVEL_ID} novel={novel} />)
}

beforeEach(() => {
  vi.resetAllMocks()
})

describe('reporting a sentence of a finished novel', () => {
  it('makes the sentences buttons only after it was asked for, except the prepared one', () => {
    show()
    expect(screen.queryByRole('button', { name: BAD })).not.toBeInTheDocument()

    press('문장 신고')

    expect(button(BAD)).toBeEnabled()
    expect(screen.queryByRole('button', { name: FIRST })).not.toBeInTheDocument()
    expect(screen.getByText(FIRST)).toBeInTheDocument()
    press('그만두기')
    expect(screen.queryByRole('button', { name: BAD })).not.toBeInTheDocument()
  })

  it('asks once more and sends nothing when it is called off', () => {
    show()
    press('문장 신고')
    press(BAD)
    expect(screen.getByText('이 문장을 신고할까요?')).toBeInTheDocument()

    press('취소')

    expect(screen.queryByText('이 문장을 신고할까요?')).not.toBeInTheDocument()
    expect(report).not.toHaveBeenCalled()
  })

  it('forgets the chosen sentence when the page is turned', () => {
    show()
    press('문장 신고')
    press(BAD)
    press(/다음 쪽/)

    expect(screen.queryByText('이 문장을 신고할까요?')).not.toBeInTheDocument()
  })

  it('covers the sentence where it was', async () => {
    report.mockResolvedValue({ ok: true, value: { state: 'REPORTED' } })
    show()
    press('문장 신고')
    press(BAD)
    press('신고하기')

    expect(await screen.findByText(HIDDEN)).toBeInTheDocument()
    expect(report.mock.calls).toEqual([[NOVEL_ID, 2]])
    expect(screen.queryByText(BAD)).not.toBeInTheDocument()
    expect(screen.getByText(/신고했어요/)).toBeInTheDocument()
    expect(button('문장 신고')).toBeEnabled()
  })

  it('says so when the operator has already looked at the sentence', async () => {
    report.mockResolvedValue({ ok: true, value: { state: 'SHOWN' } })
    show()
    press('문장 신고')
    press(BAD)
    press('신고하기')

    expect(await screen.findByText(/운영자가 이미 확인한 문장/)).toBeInTheDocument()
    expect(screen.getByText(BAD)).toBeInTheDocument()
  })

  it('can be sent again after the connection was lost', async () => {
    report
      .mockRejectedValueOnce(new Error('offline'))
      .mockResolvedValue({ ok: true, value: { state: 'REPORTED' } })
    show()
    press('문장 신고')
    press(BAD)
    press('신고하기')
    expect(await screen.findByRole('alert')).toHaveTextContent('연결이 끊겨')

    press('신고하기')

    expect(await screen.findByText(HIDDEN)).toBeInTheDocument()
  })

  it('does not carry the lost connection over to another sentence', async () => {
    report.mockRejectedValueOnce(new Error('offline'))
    show()
    press('문장 신고')
    press(BAD)
    press('신고하기')
    await screen.findByRole('alert')

    press('취소')
    press('나는 분명 치과에 가는 길이었다.')

    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('keeps the keyboard where the reader was', async () => {
    report.mockResolvedValue({ ok: true, value: { state: 'REPORTED' } })
    show()
    press('문장 신고')
    press(BAD)
    expect(screen.getByText('이 문장을 신고할까요?')).toHaveFocus()
    press('취소')
    expect(button(BAD)).toHaveFocus()

    press(BAD)
    press('신고하기')

    await screen.findByText(HIDDEN)
    expect(screen.getByText(/신고했어요/)).toHaveFocus()
  })
})

describe('sentences that are not shown', () => {
  it.each([
    ['REPORTED', HIDDEN],
    ['REMOVED', '(지운 문장)'],
  ] as const)('says why instead of the text and cannot be chosen: %s', (state, words) => {
    show(state)
    expect(screen.getByText(words)).toBeInTheDocument()

    press('문장 신고')

    expect(screen.getByText(words)).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: words })).not.toBeInTheDocument()
  })
})
