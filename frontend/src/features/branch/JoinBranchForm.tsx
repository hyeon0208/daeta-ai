'use client'

import type { FormEvent } from 'react'
import { useFilledForm } from '../../platform/useFilledForm'
import { useSend } from '../../platform/useSend'
import { Refusal } from '../../shared/ui/Refusal'
import ui from '../../shared/ui/screen.module.css'
import { joinBranchAction } from './actions'
import { MemberFields } from './MemberFields'

/** The cookie the action sets makes the server draw this address again, now for a member. Nothing here moves on. */
export function JoinBranchForm({ inviteCode }: { inviteCode: string }) {
  const { form, filled, check } = useFilledForm()
  const { sending, refusal, send } = useSend()

  function join(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const typed = new FormData(event.currentTarget)
    void send(() =>
      joinBranchAction(inviteCode, {
        nickname: String(typed.get('nickname')).trim(),
        ageConfirmed: typed.has('ageConfirmed'),
      }),
    )
  }

  return (
    <form ref={form} className={ui.stack} onChange={check} onSubmit={join}>
      <MemberFields
        moreRules={<li>지금 이 브라우저에서만 이어져요. 다른 브라우저로 열면 새로 들어와야 해요.</li>}
      />
      {refusal && <Refusal code={refusal} typed />}
      <button className={ui.wideButton} disabled={!filled || sending}>
        {sending ? '들어가는 중…' : '들어가기'}
      </button>
    </form>
  )
}
