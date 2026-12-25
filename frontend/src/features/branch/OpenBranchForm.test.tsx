import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { renderToString } from 'react-dom/server'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { INVITE_CODE } from '../../test/examples'
import { openBranchAction } from './actions'
import { OpenBranchForm } from './OpenBranchForm'

const router = vi.hoisted(() => ({ replace: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ openBranchAction: vi.fn() }))

const open = vi.mocked(openBranchAction)
const branchName = () => screen.getByLabelText('지점 이름')
const nickname = () => screen.getByLabelText('내 닉네임')
const button = () => screen.getByRole('button')

function fill({ branch = '수요일 야식방', name = '민지', adult = true } = {}) {
  fireEvent.change(branchName(), { target: { value: branch } })
  fireEvent.change(nickname(), { target: { value: name } })
  if (adult) fireEvent.click(screen.getByLabelText('만 14세 이상이에요'))
}

beforeEach(() => {
  vi.resetAllMocks()
})

describe('OpenBranchForm', () => {
  it.each([
    ['branch name', { branch: '  ' }],
    ['nickname', { name: '  ' }],
    ['age check', { adult: false }],
  ])('cannot be sent without the %s', (_missing, filled) => {
    render(<OpenBranchForm />)
    fill(filled)

    expect(button()).toHaveTextContent('지점 열기')
    expect(button()).toBeDisabled()
  })

  it('says before opening that the substitute is always revealed and what not to write', () => {
    render(<OpenBranchForm />)

    expect(screen.getByText('판이 끝나면 누가 답을 썼는지 꼭 공개돼요.')).toBeInTheDocument()
    expect(screen.getByText('이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요.')).toBeInTheDocument()
  })

  it('opens the branch once and goes to its screen', async () => {
    open.mockResolvedValue({ ok: true, value: { inviteCode: INVITE_CODE } })
    render(<OpenBranchForm />)
    fill()

    fireEvent.click(button())
    fireEvent.click(button())

    await waitFor(() => expect(router.replace).toHaveBeenCalledWith(`/b/${INVITE_CODE}`))
    expect(open.mock.calls).toEqual([[{ branchName: '수요일 야식방', nickname: '민지', ageConfirmed: true }]])
  })

  it('shows that it is sending', async () => {
    open.mockReturnValue(new Promise(() => {}))
    render(<OpenBranchForm />)
    fill()

    fireEvent.click(button())

    expect(button()).toHaveTextContent('여는 중…')
    expect(button()).toBeDisabled()
  })

  it('keeps the names and says why when the text is refused', async () => {
    open.mockResolvedValue({ ok: false, code: 'PERSONAL_INFO_NOT_ALLOWED' })
    render(<OpenBranchForm />)
    fill({ branch: '010-1234-5678 모임' })

    fireEvent.click(button())

    expect(await screen.findByRole('alert')).toHaveTextContent('전화번호, 이메일, 주민등록번호는 쓸 수 없어요.')
    expect(branchName()).toHaveValue('010-1234-5678 모임')
    expect(nickname()).toHaveValue('민지')
    expect(router.replace).not.toHaveBeenCalled()
  })

  it('keeps the names and can be sent again when the connection breaks', async () => {
    open.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    render(<OpenBranchForm />)
    fill()

    fireEvent.click(button())

    expect(await screen.findByRole('alert')).toHaveTextContent('연결이 끊겨 보내지 못했을 수 있어요.')
    expect(branchName()).toHaveValue('수요일 야식방')
    await waitFor(() => expect(button()).toBeEnabled())
  })

  it('counts what was typed before the page became interactive', () => {
    const container = document.createElement('div')
    document.body.append(container)
    container.innerHTML = renderToString(<OpenBranchForm />)
    for (const [label, value] of [['지점 이름', '수요일 야식방'], ['내 닉네임', '민지']]) {
      screen.getByLabelText<HTMLInputElement>(label).value = value
    }
    screen.getByLabelText<HTMLInputElement>('만 14세 이상이에요').checked = true

    render(<OpenBranchForm />, { container, hydrate: true })

    expect(button()).toBeEnabled()
  })
})
