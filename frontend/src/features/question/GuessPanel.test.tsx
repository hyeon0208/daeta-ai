import { fireEvent, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { INVITE_CODE, memberId, QUESTION_ID, questionExample, readAt } from '../../test/examples'
import { submitGuessAction } from './actions'
import { QuestionScreen } from './QuestionScreen'

const router = vi.hoisted(() => ({ refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ submitGuessAction: vi.fn() }))

const guess = vi.mocked(submitGuessAction)
type Question = ReturnType<typeof questionExample>
const show = (question: Question) => render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(question)} />)

/** The same question after its viewer picked 도윤, who can be picked in both examples. */
const picked = (question: Question): Question => ({
  ...question,
  viewer: { ...question.viewer, canGuess: false, guessedMemberId: memberId(4) },
})

beforeEach(() => {
  vi.resetAllMocks()
  vi.stubGlobal('fetch', vi.fn(() => new Promise(() => {})))
})

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('GuessPanel', () => {
  it.each([
    ['before a pick', (question: Question) => question, () => {}],
    ['with a pick', (question: Question) => question, () => fireEvent.click(screen.getByLabelText('도윤'))],
    ['after a guess', picked, () => {}],
  ])('looks the same to the substitute as to everyone else %s, but for the names to pick', (_when, change, act) => {
    const drawn = (['guessingOther', 'guessingSubstitute'] as const).map((name) => {
      const question = change(questionExample(name))
      const { container, unmount } = show(question)
      act()
      let html = container.innerHTML
      question.candidates.forEach((candidate, order) => {
        // 도윤 is the last one in both examples, so the others are what differs.
        if (candidate.memberId === memberId(4)) return
        html = html.replaceAll(candidate.memberId, `id ${order}`).replaceAll(candidate.nickname, `name ${order}`)
      })
      unmount()
      return html
    })

    expect(drawn[0]).toBe(drawn[1])
  })

  it('shows the answer as the answer of an AI', () => {
    const question = questionExample('guessingOther')
    show(question)

    expect(screen.getByRole('article', { name: '답변' }).textContent).toBe(`AI 엄마 잔소리${question.answerText}`)
  })

  it('tells someone who came late that this round has no points for them, before they pick', () => {
    const question = questionExample('guessingOther')
    show({ ...question, viewer: { ...question.viewer, counted: false } })

    expect(screen.getByText(/이번 판은 점수가 없어요/)).toBeInTheDocument()
    expect(screen.getByLabelText('준호')).toBeInTheDocument()
  })

  it('does not say it to those who came in time', () => {
    show(questionExample('guessingOther'))

    expect(screen.queryByText(/점수가 없어요/)).not.toBeInTheDocument()
  })

  it('sends the guess only after it is decided, and cannot change it then', async () => {
    guess.mockResolvedValue({ ok: true, value: picked(questionExample('guessingOther')) })
    show(questionExample('guessingOther'))
    expect(screen.getByRole('button', { name: '정하기' })).toBeDisabled()

    fireEvent.click(screen.getByLabelText('준호'))
    fireEvent.click(screen.getByLabelText('도윤'))
    expect(guess).not.toHaveBeenCalled()

    fireEvent.click(screen.getByRole('button', { name: '도윤 님으로 정하기' }))

    expect(await screen.findByText('도윤 님을 골랐어요')).toBeInTheDocument()
    expect(guess.mock.calls).toEqual([[INVITE_CODE, QUESTION_ID, memberId(4)]])
    expect(screen.queryByRole('radio')).not.toBeInTheDocument()
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('says when the substitute is revealed at the latest', () => {
    // It is due at 12:06 the next day.
    render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(questionExample('guessingOther'), '2026-12-25T12:54:00Z')} />)
    expect(screen.getByText(/모두 고르거나 23시간 12분이 지나면 정체가 공개돼요/)).toBeInTheDocument()
  })

  it('does not count below zero while it waits for the reveal', () => {
    render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(questionExample('guessingOther'), '2026-12-26T12:06:01Z')} />)

    expect(screen.getByText(/곧 정체가 공개돼요/)).toBeInTheDocument()
  })
})
