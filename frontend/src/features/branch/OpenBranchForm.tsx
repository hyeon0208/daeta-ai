'use client'

import { useRouter } from 'next/navigation'
import { useTransition, type FormEvent } from 'react'
import { useFilledForm } from '../../platform/useFilledForm'
import { useSend } from '../../platform/useSend'
import { Refusal } from '../../shared/ui/Refusal'
import ui from '../../shared/ui/screen.module.css'
import { openBranchAction } from './actions'
import { MemberFields, NameField } from './MemberFields'

export function OpenBranchForm() {
  const router = useRouter()
  const { form, filled, check } = useFilledForm()
  const { sending, refusal, send } = useSend()
  const [leaving, startLeaving] = useTransition()
  const busy = sending || leaving

  function open(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const typed = new FormData(event.currentTarget)
    void send(
      () =>
        openBranchAction({
          branchName: String(typed.get('branchName')).trim(),
          nickname: String(typed.get('nickname')).trim(),
          ageConfirmed: typed.has('ageConfirmed'),
        }),
      ({ inviteCode }) => startLeaving(() => router.replace(`/b/${inviteCode}`)),
    )
  }

  return (
    <form ref={form} className={ui.stack} onChange={check} onSubmit={open}>
      <NameField name="branchName" label="지점 이름" example="수요일 야식방" longest={20} />
      <MemberFields />
      {refusal && <Refusal code={refusal} typed />}
      <button className={ui.wideButton} disabled={!filled || busy}>
        {busy ? '여는 중…' : '지점 열기'}
      </button>
    </form>
  )
}
