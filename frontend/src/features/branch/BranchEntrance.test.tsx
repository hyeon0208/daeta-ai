import { render, screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { branchExample, INVITE_CODE, readAt } from '../../test/examples'
import { BranchEntrance } from './BranchEntrance'

const router = vi.hoisted(() => ({ push: vi.fn(), refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ askQuestionAction: vi.fn() }))

const join = <p>들어오기 화면</p>

beforeEach(() => {
  vi.stubGlobal('fetch', vi.fn(() => new Promise(() => {})))
})

describe('BranchEntrance', () => {
  it('shows the branch at once to a member', () => {
    render(<BranchEntrance inviteCode={INVITE_CODE} result={{ ok: true, value: readAt(branchExample()) }} join={join} />)

    expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent('수요일 야식방')
    expect(screen.queryByText('들어오기 화면')).not.toBeInTheDocument()
  })

  it.each(['MEMBER_REQUIRED', 'BRANCH_NOT_FOUND'])('shows only the way in when the API says %s', (code) => {
    const { container } = render(<BranchEntrance inviteCode={INVITE_CODE} result={{ ok: false, code }} join={join} />)

    expect(container).toHaveTextContent(/^들어오기 화면$/)
  })

  it('leaves it to the error screen when the API does not answer', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {})

    expect(() =>
      render(<BranchEntrance inviteCode={INVITE_CODE} result={{ ok: false, code: 'UNREACHABLE' }} join={join} />),
    ).toThrow()
  })
})
