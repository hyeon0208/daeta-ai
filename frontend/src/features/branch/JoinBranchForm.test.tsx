import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { INVITE_CODE } from '../../test/examples'
import { joinBranchAction } from './actions'
import { JoinBranchForm } from './JoinBranchForm'

const router = vi.hoisted(() => ({ push: vi.fn(), replace: vi.fn(), refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ joinBranchAction: vi.fn() }))

const join = vi.mocked(joinBranchAction)
const nickname = () => screen.getByLabelText('내 닉네임')
const button = () => screen.getByRole('button')

function fill(name = '준호') {
  fireEvent.change(nickname(), { target: { value: name } })
  fireEvent.click(screen.getByLabelText('만 14세 이상이에요'))
}

beforeEach(() => {
  vi.resetAllMocks()
})

describe('JoinBranchForm', () => {
  it('says what a new member agrees to', () => {
    render(<JoinBranchForm inviteCode={INVITE_CODE} />)

    expect(screen.getByText('판이 끝나면 누가 답을 썼는지 꼭 공개돼요.')).toBeInTheDocument()
    expect(screen.getByText('이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요.')).toBeInTheDocument()
    expect(screen.getByText(/지금 이 브라우저에서만 이어져요/)).toBeInTheDocument()
  })

  it('needs a nickname and the age check', () => {
    render(<JoinBranchForm inviteCode={INVITE_CODE} />)
    expect(button()).toHaveTextContent('들어가기')
    expect(button()).toBeDisabled()

    fireEvent.change(nickname(), { target: { value: '준호' } })
    expect(button()).toBeDisabled()

    fireEvent.click(screen.getByLabelText('만 14세 이상이에요'))
    expect(button()).toBeEnabled()
  })

  it('joins without leaving the address that was opened', async () => {
    join.mockResolvedValue({ ok: true, value: null })
    render(<JoinBranchForm inviteCode={INVITE_CODE} />)
    fill()

    fireEvent.click(button())

    await waitFor(() => expect(join).toHaveBeenCalledWith(INVITE_CODE, { nickname: '준호', ageConfirmed: true }))
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
    for (const move of Object.values(router)) expect(move).not.toHaveBeenCalled()
  })

  it.each([
    ['NICKNAME_TAKEN', '같은 닉네임이 있어요. 다른 닉네임으로 들어와 주세요.'],
    ['BRANCH_FULL', '자리가 다 찼어요. 친구들과 새 지점을 열어 보세요.'],
    ['BRANCH_NOT_FOUND', '그런 지점이 없어요. 초대 링크를 다시 확인해 주세요.'],
    ['PERSONAL_INFO_NOT_ALLOWED', '전화번호, 이메일, 주민등록번호는 쓸 수 없어요. 빼고 다시 보내 주세요.'],
  ])('says why and what to do next when it is refused with %s', async (code, text) => {
    join.mockResolvedValue({ ok: false, code })
    render(<JoinBranchForm inviteCode={INVITE_CODE} />)
    fill()

    fireEvent.click(button())

    expect(await screen.findByRole('alert')).toHaveTextContent(text)
    expect(nickname()).toHaveValue('준호')
  })
})
