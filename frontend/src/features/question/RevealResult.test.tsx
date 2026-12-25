import { fireEvent, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { BRANCH_PATH, INVITE_CODE, QUESTION_ID, questionExample, readAt } from '../../test/examples'
import { revealSubstituteAction } from './actions'
import { QuestionScreen } from './QuestionScreen'

const router = vi.hoisted(() => ({ refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ revealSubstituteAction: vi.fn() }))

const reveal = vi.mocked(revealSubstituteAction)
type Question = ReturnType<typeof questionExample>
const show = (question: Question) => render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(question)} />)

/** What the row of the result says, or null when there is no such row. */
const row = (name: string) => screen.queryByText(name, { selector: 'dt' })?.nextElementSibling?.textContent ?? null

function revealed(result: Partial<NonNullable<Question['reveal']>> = {}, counted = true) {
  const question = questionExample('revealed')
  return {
    ...question,
    viewer: { ...question.viewer, counted },
    reveal: { ...question.reveal!, ...result },
  }
}

beforeEach(() => {
  vi.resetAllMocks()
  vi.stubGlobal('fetch', vi.fn(() => new Promise(() => {})))
})

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('RevealResult', () => {
  it('puts the nickname where the name tag of the AI was, and says who was right and what the substitute won', () => {
    const question = revealed()
    show(question)

    expect(screen.getByRole('article', { name: '답변' }).textContent).toBe(`준호 엄마 잔소리${question.answerText}`)
    expect(screen.queryByText('AI')).not.toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 2 })).toHaveTextContent('AI가 아니라 준호 님이 썼어요')
    expect(row('나는')).toBe('맞혔어요. 1점을 받았어요.')
    expect(row('맞힌 사람')).toBe('서연')
    expect(row('대타')).toBe('준호 님이 2명을 속여 2점을 받았어요.')
    expect(screen.getByRole('link', { name: '지점에서 점수 보기' })).toHaveAttribute('href', BRANCH_PATH)
  })

  it.each([
    ['guessed wrong', false, true, '속았어요.'],
    ['came late and was right', true, false, '맞혔어요. 늦게 들어와서 이번 판은 점수가 없어요.'],
    ['came late and was wrong', false, false, '속았어요. 늦게 들어와서 이번 판은 점수가 없어요.'],
    ['came late and did not guess', null, false, '늦게 들어와서 이번 판은 점수가 없어요.'],
    // The substitute gets the same answer as someone who did not guess, so nothing is claimed about either.
    ['did not guess, or is the substitute', null, true, null],
  ])('tells the viewer who %s only what is known', (_who, myGuessCorrect, counted, text) => {
    show(revealed({ myGuessCorrect }, counted))

    expect(row('나는')).toBe(text)
  })

  it('has words for a round that nobody got right', () => {
    show(revealed({ correctNicknames: [], fooledCount: 3, myGuessCorrect: false }))

    expect(row('맞힌 사람')).toBe('아무도 못 맞혔어요.')
    expect(row('대타')).toBe('준호 님이 3명을 속여 3점을 받았어요.')
  })

  it('has words for a round in which nobody guessed', () => {
    show(revealed({ correctNicknames: [], fooledCount: 0, myGuessCorrect: null }))

    expect(row('맞힌 사람')).toBe('아무도 고르지 않았어요.')
    expect(row('대타')).toBe('준호 님이 속인 사람은 없어요.')
  })

  it('names everyone who was right', () => {
    show(revealed({ correctNicknames: ['서연', '도윤'], fooledCount: 0 }))

    expect(row('맞힌 사람')).toBe('서연, 도윤')
  })
})

describe('revealing early', () => {
  it('is offered only to those the API lets', () => {
    show(questionExample('guessingOther'))

    expect(screen.queryByRole('button', { name: '지금 공개하기' })).not.toBeInTheDocument()
  })

  it('asks once more before the substitute is revealed', async () => {
    reveal.mockResolvedValue({ ok: true, value: revealed() })
    show(questionExample('guessingAsker'))

    fireEvent.click(screen.getByRole('button', { name: '지금 공개하기' }))
    expect(screen.getByText('지금 공개하면 아직 고르지 않은 친구는 더 고를 수 없어요.')).toBeInTheDocument()
    expect(reveal).not.toHaveBeenCalled()

    fireEvent.click(screen.getByRole('button', { name: '정체 공개하기' }))

    expect(await screen.findByText('지점에서 점수 보기')).toBeInTheDocument()
    expect(reveal.mock.calls).toEqual([[INVITE_CODE, QUESTION_ID]])
  })

  it('can be called off', () => {
    show(questionExample('guessingAsker'))

    fireEvent.click(screen.getByRole('button', { name: '지금 공개하기' }))
    fireEvent.click(screen.getByRole('button', { name: '더 기다리기' }))

    expect(screen.getByRole('button', { name: '지금 공개하기' })).toBeInTheDocument()
    expect(reveal).not.toHaveBeenCalled()
  })
})
