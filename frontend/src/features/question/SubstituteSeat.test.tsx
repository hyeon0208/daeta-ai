import { act, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { INVITE_CODE, QUESTION_ID, questionExample, readAt } from '../../test/examples'
import { claimSubstituteAction, submitAnswerAction } from './actions'
import { QuestionScreen } from './QuestionScreen'

const router = vi.hoisted(() => ({ refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ claimSubstituteAction: vi.fn(), submitAnswerAction: vi.fn() }))

const claim = vi.mocked(claimSubstituteAction)
const submit = vi.mocked(submitAnswerAction)
const latest = vi.fn<() => Promise<Response>>()
const nowOnServer = (question: ReturnType<typeof questionExample>) =>
  latest.mockImplementation(async () => Response.json(readAt(question)))

type Example = Parameters<typeof questionExample>[0]
const show = (name: Example) => render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(questionExample(name))} />)
const answer = () => screen.getByRole('textbox', { name: '답변' })
const findAnswer = () => screen.findByRole('textbox', { name: '답변' })
const write = (text: string) => fireEvent.change(answer(), { target: { value: text } })
const send = () => fireEvent.click(screen.getByRole('button', { name: 'AI인 척 보내기' }))

beforeEach(() => {
  vi.resetAllMocks()
  latest.mockReturnValue(new Promise(() => {}))
  vi.stubGlobal('fetch', latest)
})

afterEach(() => {
  vi.useRealTimers()
  vi.unstubAllGlobals()
})

describe('taking the seat', () => {
  it('says what a substitute agrees to next to the button', () => {
    show('waiting')

    expect(screen.getByRole('button', { name: '대타 서기' })).toBeEnabled()
    expect(screen.getByText(/10분 안에 답을 써야 해요/)).toBeInTheDocument()
    expect(screen.getByText('판이 끝나면 내가 썼다고 모두에게 공개돼요.')).toBeInTheDocument()
  })

  it('leads to writing in the voice of the department, with the time left', async () => {
    claim.mockResolvedValue({ ok: true, value: questionExample('answeringSubstitute') })
    show('waiting')

    fireEvent.click(screen.getByRole('button', { name: '대타 서기' }))

    expect(await findAnswer()).toBeInTheDocument()
    expect(claim.mock.calls).toEqual([[INVITE_CODE, QUESTION_ID]])
    // The seat is due at 12:12:00 and the server says it is 12:02:19.
    expect(screen.getByRole('timer')).toHaveTextContent('9:41')
    expect(screen.getByText(/걱정을 잔소리로 바꿔 보세요/)).toBeInTheDocument()
    expect(screen.getByText('이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요.')).toBeInTheDocument()
  })

  it('counts the time down by the clock of the server', () => {
    vi.useFakeTimers()
    show('answeringSubstitute')

    act(() => vi.advanceTimersByTime(3_000))

    expect(screen.getByRole('timer')).toHaveTextContent('9:38')
  })

  it('says only that there is a substitute when a friend was faster', async () => {
    claim.mockResolvedValue({ ok: false, code: 'SEAT_TAKEN' })
    nowOnServer(questionExample('answeringOther'))
    show('waiting')

    fireEvent.click(screen.getByRole('button', { name: '대타 서기' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('대타가 먼저 정해졌어요.')
    await waitFor(() => expect(screen.queryByRole('button')).not.toBeInTheDocument())
  })

  it('shows everyone else that the AI is writing, and nothing more', () => {
    show('answeringOther')

    expect(screen.getByRole('article', { name: '답변' }).textContent).toBe(
      'AI 엄마 잔소리대타가 정해졌어요. 지금 답을 쓰고 있어요.',
    )
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
    expect(screen.queryByRole('timer')).not.toBeInTheDocument()
  })
})

describe('writing the answer', () => {
  it('sends 1000 letters with one letter per line break and nothing around them', async () => {
    submit.mockResolvedValue({ ok: true, value: questionExample('guessingSubstitute') })
    show('answeringSubstitute')
    expect(answer()).toHaveAttribute('maxlength', '1000')

    write(`이불부터\r\n${'개'.repeat(995)}`)
    send()

    await waitFor(() => expect(submit).toHaveBeenCalledWith(INVITE_CODE, QUESTION_ID, `이불부터\n${'개'.repeat(995)}`))
  })

  it('needs an answer', () => {
    show('answeringSubstitute')
    write(' \n ')

    expect(screen.getByRole('button', { name: 'AI인 척 보내기' })).toBeDisabled()
  })

  it('leaves the substitute with the screen everyone has once the answer is out', async () => {
    submit.mockResolvedValue({ ok: true, value: questionExample('guessingSubstitute') })
    show('answeringSubstitute')
    write('밥은 먹었니?')
    send()
    await screen.findByText('이 답, 누가 썼을까요?')
    const mine = document.body.innerHTML
    document.body.replaceChildren()

    show('guessingSubstitute')

    expect(mine).toBe(document.body.innerHTML)
    expect(sessionStorage).toHaveLength(0)
  })

  it.each([
    ['PERSONAL_INFO_NOT_ALLOWED', '전화번호, 이메일, 주민등록번호는 쓸 수 없어요.'],
    ['UNREACHABLE', '쓰던 글은 그대로 있으니 다시 보내 주세요.'],
  ])('keeps the text when sending ends with %s', async (code, reason) => {
    submit.mockResolvedValue({ ok: false, code })
    show('answeringSubstitute')
    write('내 번호는 010-1234-5678')

    send()

    expect(await screen.findByRole('alert')).toHaveTextContent(reason)
    expect(answer()).toHaveValue('내 번호는 010-1234-5678')
  })

  it('keeps the text and offers the seat again when it was lost', async () => {
    submit.mockResolvedValue({ ok: false, code: 'SEAT_LOST' })
    nowOnServer(questionExample('waiting'))
    claim.mockResolvedValue({ ok: true, value: questionExample('answeringSubstitute') })
    show('answeringSubstitute')
    write('이불부터 개.')
    send()

    fireEvent.click(await screen.findByRole('button', { name: '다시 대타 서기' }))

    expect(await findAnswer()).toHaveValue('이불부터 개.')
  })

  it('shows the text I had when a friend took the seat after me', async () => {
    submit.mockResolvedValue({ ok: false, code: 'SEAT_LOST' })
    nowOnServer(questionExample('answeringOther'))
    show('answeringSubstitute')
    write('이불부터 개.')
    send()

    await waitFor(() => expect(screen.queryByRole('textbox')).not.toBeInTheDocument())
    expect(screen.getByText('이불부터 개.')).toBeInTheDocument()
    expect(screen.getByRole('alert')).toHaveTextContent('자리가 풀려서 보내지 못했어요.')
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('brings the text back after a reload', () => {
    const before = show('answeringSubstitute')
    write('이불부터 개.')
    before.unmount()

    show('answeringSubstitute')

    expect(answer()).toHaveValue('이불부터 개.')
    expect(Object.values(sessionStorage)).toEqual(['이불부터 개.'])
  })

  it.each([
    ['answered', questionExample('guessingOther')],
    ['closed', questionExample('waiting', { status: 'CLOSED' })],
  ])('forgets the text when the question is %s', (_how, question) => {
    const before = show('answeringSubstitute')
    write('이불부터 개.')
    before.unmount()

    render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(question)} />)

    expect(sessionStorage).toHaveLength(0)
    expect(screen.queryByText('이불부터 개.')).not.toBeInTheDocument()
  })
})
