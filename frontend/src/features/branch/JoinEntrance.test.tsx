import { render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { INVITE_CODE } from '../../test/examples'
import { JoinEntrance } from './JoinEntrance'

vi.mock('./actions', () => ({ joinBranchAction: vi.fn() }))

const invitation = { branchName: '수요일 야식방', memberCount: 3, full: false }

describe('JoinEntrance', () => {
  it('shows whose branch it is and the way in', () => {
    render(<JoinEntrance inviteCode={INVITE_CODE} result={{ ok: true, value: invitation }} />)

    expect(screen.getByRole('heading')).toHaveTextContent('수요일 야식방에 초대받았어요')
    expect(screen.getByText(/지금 3명이 있어요/)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: '들어가기' })).toBeInTheDocument()
  })

  it('says that the branch is full before a nickname is written', () => {
    render(<JoinEntrance inviteCode={INVITE_CODE} result={{ ok: true, value: { ...invitation, memberCount: 20, full: true } }} />)

    expect(screen.getByRole('heading')).toHaveTextContent('자리가 다 찼어요')
    expect(screen.queryByLabelText('내 닉네임')).not.toBeInTheDocument()
    expect(screen.getByRole('link', { name: '새 지점 열기' })).toHaveAttribute('href', '/')
  })

  it('says to check the link and offers a new branch when there is no such branch', () => {
    render(<JoinEntrance inviteCode={INVITE_CODE} result={{ ok: false, code: 'BRANCH_NOT_FOUND' }} />)

    expect(screen.getByRole('heading')).toHaveTextContent('그런 지점이 없어요')
    expect(screen.getByText(/초대 링크가 잘리지 않았는지/)).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '새 지점 열기' })).toHaveAttribute('href', '/')
  })

  it('leaves it to the error screen when the API does not answer', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {})

    expect(() => render(<JoinEntrance inviteCode={INVITE_CODE} result={{ ok: false, code: 'UNREACHABLE' }} />)).toThrow()
  })
})
