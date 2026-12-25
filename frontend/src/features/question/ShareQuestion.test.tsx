import { fireEvent, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { INVITE_CODE, QUESTION_PATH, questionExample, readAt } from '../../test/examples'
import { QuestionScreen } from './QuestionScreen'

const router = vi.hoisted(() => ({ refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({}))

const link = `http://localhost:3000${QUESTION_PATH}`
const asker = { ...questionExample('waiting').viewer, asker: true, canClaim: false }

beforeEach(() => {
  vi.stubGlobal('fetch', vi.fn(() => new Promise(() => {})))
})

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('ShareQuestion', () => {
  it('gives the link of the question to the person who asked', async () => {
    const writeText = vi.fn().mockResolvedValue(undefined)
    vi.stubGlobal('navigator', Object.create(navigator, { clipboard: { value: { writeText } } }))
    render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(questionExample('waiting', { viewer: asker }))} />)

    fireEvent.click(screen.getByRole('button', { name: '질문 링크 복사' }))

    expect(await screen.findByText(/복사했어요/)).toBeInTheDocument()
    expect(writeText).toHaveBeenCalledWith(link)
    expect(screen.getByLabelText('질문 링크')).toHaveValue(link)
    expect(screen.queryByRole('button', { name: '대타 서기' })).not.toBeInTheDocument()
  })

  it('still gives the link while friends guess', () => {
    render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(questionExample('guessingAsker'))} />)

    expect(screen.getByLabelText('질문 링크')).toHaveValue(link)
  })

  it('leaves everyone else without it', () => {
    render(<QuestionScreen inviteCode={INVITE_CODE} first={readAt(questionExample('waiting'))} />)

    expect(screen.queryByLabelText('질문 링크')).not.toBeInTheDocument()
  })
})
