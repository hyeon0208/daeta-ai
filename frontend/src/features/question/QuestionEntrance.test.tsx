import { render, screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { BRANCH_PATH, INVITE_CODE, questionExample, readAt } from '../../test/examples'
import { QuestionEntrance } from './QuestionEntrance'

const router = vi.hoisted(() => ({ refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({}))

const join = <p>들어오기 화면</p>

beforeEach(() => {
  vi.stubGlobal('fetch', vi.fn(() => new Promise(() => {})))
})

describe('QuestionEntrance', () => {
  it('shows the question that was opened to a member', () => {
    const first = readAt(questionExample('waiting'))
    render(<QuestionEntrance inviteCode={INVITE_CODE} result={{ ok: true, value: first }} join={join} />)

    expect(screen.getByText('주말에 뭐 하면 좋을까?')).toBeInTheDocument()
    expect(screen.queryByText('들어오기 화면')).not.toBeInTheDocument()
  })

  it.each(['MEMBER_REQUIRED', 'BRANCH_NOT_FOUND'])('shows only the way in when the API says %s', (code) => {
    const { container } = render(<QuestionEntrance inviteCode={INVITE_CODE} result={{ ok: false, code }} join={join} />)

    expect(container).toHaveTextContent(/^들어오기 화면$/)
  })

  it.each(['QUESTION_NOT_FOUND', 'INVALID_REQUEST', 'BAD_REQUEST'])(
    'says that there is no such question and leads to the branch when the API says %s',
    (code) => {
      render(<QuestionEntrance inviteCode={INVITE_CODE} result={{ ok: false, code }} join={join} />)

      expect(screen.getByRole('heading')).toHaveTextContent('그런 질문이 없어요')
      expect(screen.getByRole('link', { name: '지점으로 가기' })).toHaveAttribute('href', BRANCH_PATH)
    },
  )

  it('says why a question is closed and leads to the branch', () => {
    const closed = questionExample('waiting', { status: 'CLOSED' })
    closed.viewer.canClaim = false
    render(<QuestionEntrance inviteCode={INVITE_CODE} result={{ ok: true, value: readAt(closed) }} join={join} />)

    expect(screen.getByText('24시간 동안 답할 대타가 없어서 질문이 닫혔어요.')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '지점으로 돌아가기' })).toHaveAttribute('href', BRANCH_PATH)
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('leaves it to the error screen when the API does not answer', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {})

    expect(() =>
      render(<QuestionEntrance inviteCode={INVITE_CODE} result={{ ok: false, code: 'UNREACHABLE' }} join={join} />),
    ).toThrow()
  })
})
