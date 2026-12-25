import { fireEvent, render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { INVITE_CODE } from '../../test/examples'
import { InviteFriends } from './InviteFriends'

const link = `http://localhost:3000/b/${INVITE_CODE}`
const field = () => screen.getByLabelText<HTMLInputElement>('초대 링크')
const copy = () => fireEvent.click(screen.getByRole('button', { name: '초대 링크 복사' }))

function browserWith({ writeText, execCommand }: { writeText?: () => Promise<void>; execCommand?: () => boolean }) {
  vi.stubGlobal('navigator', Object.create(navigator, { clipboard: { value: writeText && { writeText } } }))
  document.execCommand = execCommand ?? (() => false)
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('InviteFriends', () => {
  it('shows the invite link and how many more friends are needed', () => {
    render(<InviteFriends inviteCode={INVITE_CODE} membersNeeded={2} />)

    expect(screen.getByRole('heading')).toHaveTextContent('2명만 더 오면 질문할 수 있어요')
    expect(field()).toHaveValue(link)
  })

  it('does not ask for more friends than needed once the branch can play', () => {
    render(<InviteFriends inviteCode={INVITE_CODE} membersNeeded={0} />)

    expect(screen.queryByText(/더 오면/)).not.toBeInTheDocument()
    expect(field()).toHaveValue(link)
  })

  it('copies the link', async () => {
    const writeText = vi.fn().mockResolvedValue(undefined)
    browserWith({ writeText })
    render(<InviteFriends inviteCode={INVITE_CODE} membersNeeded={1} />)

    copy()

    expect(await screen.findByText(/복사했어요/)).toBeInTheDocument()
    expect(writeText).toHaveBeenCalledWith(link)
  })

  it('copies the link in a browser that only knows the older way', async () => {
    browserWith({ execCommand: () => document.activeElement === field() && field().selectionEnd === link.length })
    render(<InviteFriends inviteCode={INVITE_CODE} membersNeeded={1} />)

    copy()

    expect(await screen.findByText(/복사했어요/)).toBeInTheDocument()
  })

  it('selects the link and says to copy it by hand when the browser blocks copying', async () => {
    browserWith({ writeText: () => Promise.reject(new DOMException('denied', 'NotAllowedError')) })
    render(<InviteFriends inviteCode={INVITE_CODE} membersNeeded={1} />)

    copy()

    expect(await screen.findByText(/직접 복사해 주세요/)).toBeInTheDocument()
    expect(field()).toHaveFocus()
    expect([field().selectionStart, field().selectionEnd]).toEqual([0, link.length])
  })
})
