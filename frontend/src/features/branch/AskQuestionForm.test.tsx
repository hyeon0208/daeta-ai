import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { branchExample, INVITE_CODE, memberId, QUESTION_ID, QUESTION_PATH, readAt } from '../../test/examples'
import { askQuestionAction } from './actions'
import { BranchScreen } from './BranchScreen'

const router = vi.hoisted(() => ({ push: vi.fn(), refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ askQuestionAction: vi.fn() }))

const ask = vi.mocked(askQuestionAction)
const question = () => screen.getByLabelText('질문')
const send = () => screen.getByRole('button', { name: /질문 보내기|보내는 중/ })
const write = (text: string) => fireEvent.change(question(), { target: { value: text } })
const show = (changes = {}) => render(<BranchScreen inviteCode={INVITE_CODE} first={readAt(branchExample(changes))} />)

beforeEach(() => {
  vi.resetAllMocks()
  vi.stubGlobal('fetch', vi.fn(() => new Promise(() => {})))
})

afterEach(() => {
  vi.restoreAllMocks()
  vi.unstubAllGlobals()
})

describe('AskQuestionForm', () => {
  it('offers five departments and reveals after 24 hours unless changed', () => {
    show()

    const departments = within(screen.getByRole('group', { name: '답변 말투' })).getAllByRole('radio')
    expect(departments.map((radio) => radio.closest('label')?.textContent)).toEqual([
      '엄마 잔소리',
      '사장님 말투',
      '사투리',
      '운세',
      '밈',
    ])
    expect(departments.filter((radio) => (radio as HTMLInputElement).checked)).toEqual([])
    expect(screen.getByLabelText('정체 공개')).toHaveDisplayValue('답이 나오고 24시간 뒤')
    expect(screen.getByText('이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요.')).toBeInTheDocument()
  })

  it('needs a question and a department', () => {
    show()
    expect(send()).toBeDisabled()

    write('주말에 뭐 하면 좋을까?')
    expect(send()).toBeDisabled()

    fireEvent.click(screen.getByLabelText('운세'))
    expect(send()).toBeEnabled()

    write('  \n ')
    expect(send()).toBeDisabled()
  })

  it.each([
    ['300 letters with a line break', `주말에?\r\n${'가'.repeat(295)}`, `주말에?\n${'가'.repeat(295)}`],
    ['text with space around it', ' \n주말에?\r\n\r\n집에서! \n', '주말에?\n\n집에서!'],
  ])('sends %s with one letter per line break and nothing around it, then opens the question', async (_what, typed, sent) => {
    ask.mockResolvedValue({ ok: true, value: { questionId: QUESTION_ID } })
    show()

    write(typed)
    fireEvent.click(screen.getByLabelText('엄마 잔소리'))
    fireEvent.change(screen.getByLabelText('정체 공개'), { target: { value: 'TEN_MINUTES' } })
    fireEvent.click(send())

    await waitFor(() => expect(router.push).toHaveBeenCalledWith(QUESTION_PATH))
    expect(ask).toHaveBeenCalledWith(INVITE_CODE, { text: sent, department: 'MOM_NAGGING', revealDelay: 'TEN_MINUTES' })
    expect(question()).toHaveValue('')
  })

  it('takes no more than the 300 letters the API accepts', () => {
    show()

    expect(question()).toHaveAttribute('maxlength', '300')
  })

  it.each([
    ['is refused', () => ask.mockResolvedValue({ ok: false, code: 'PERSONAL_INFO_NOT_ALLOWED' }), '전화번호, 이메일, 주민등록번호는 쓸 수 없어요.'],
    ['does not get through', () => ask.mockRejectedValue(new TypeError('Failed to fetch')), '쓰던 글은 그대로 있으니 다시 보내 주세요.'],
  ])('keeps the text when it %s', async (_how, answer, reason) => {
    answer()
    show()
    write('내 번호는 010-1234-5678')
    fireEvent.click(screen.getByLabelText('밈'))

    fireEvent.click(send())

    expect(await screen.findByRole('alert')).toHaveTextContent(reason)
    expect(question()).toHaveValue('내 번호는 010-1234-5678')
    expect(router.push).not.toHaveBeenCalled()
  })

  it('brings the text back after a reload until it is sent', async () => {
    ask.mockResolvedValue({ ok: true, value: { questionId: QUESTION_ID } })
    const before = show()
    write('쓰다 만 질문')
    before.unmount()

    const reloaded = show()
    expect(question()).toHaveValue('쓰다 만 질문')
    // A reload empties everything but the storage of the tab, which must not know the way into the branch.
    expect(Object.values(sessionStorage)).toEqual(['쓰다 만 질문'])
    expect(Object.keys(sessionStorage).join()).not.toContain(INVITE_CODE)

    fireEvent.click(screen.getByLabelText('밈'))
    fireEvent.click(send())
    await waitFor(() => expect(router.push).toHaveBeenCalled())
    reloaded.unmount()
    show()
    expect(question()).toHaveValue('')
  })

  it('still takes text when the browser blocks storage', () => {
    vi.spyOn(Storage.prototype, 'getItem').mockImplementation(() => {
      throw new DOMException('blocked', 'SecurityError')
    })
    vi.spyOn(Storage.prototype, 'setItem').mockImplementation(() => {
      throw new DOMException('blocked', 'SecurityError')
    })
    show()

    write('주말에 뭐 하면 좋을까?')

    expect(question()).toHaveValue('주말에 뭐 하면 좋을까?')
  })

  it('says how many friends are missing instead of taking a question', () => {
    show({ canAsk: false, membersNeeded: 1 })

    expect(screen.queryByLabelText('질문')).not.toBeInTheDocument()
    expect(screen.getByText('1명만 더 오면 질문할 수 있어요')).toBeInTheDocument()
  })

  it('leads to my open question instead of taking another', () => {
    const asked = { text: '질문', department: 'MEME', createdAt: '2026-12-25T12:00:00Z' } as const
    show({
      canAsk: false,
      questions: [
        { ...asked, questionId: memberId(7), status: 'WAITING', askerNickname: '준호' },
        { ...asked, questionId: QUESTION_ID, status: 'GUESSING', askerNickname: '민지' },
        { ...asked, questionId: memberId(8), status: 'REVEALED', askerNickname: '민지' },
      ],
    })

    expect(screen.queryByLabelText('질문')).not.toBeInTheDocument()
    expect(screen.getByText('먼저 올린 질문이 끝나면 다시 물어볼 수 있어요')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '내가 올린 질문 보기' })).toHaveAttribute('href', QUESTION_PATH)
  })
})
