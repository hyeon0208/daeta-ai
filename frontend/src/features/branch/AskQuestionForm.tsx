'use client'

import { useRouter } from 'next/navigation'
import { useRef, useTransition, type FormEvent } from 'react'
import { saveDraft, useDraft } from '../../platform/useDraft'
import { useFilledForm } from '../../platform/useFilledForm'
import { useSend } from '../../platform/useSend'
import { DEPARTMENT_NAMES, type Department } from '../../shared/api/departmentNames'
import { NameTag } from '../../shared/ui/NameTag'
import { Refusal } from '../../shared/ui/Refusal'
import ui from '../../shared/ui/screen.module.css'
import { askQuestionAction } from './actions'
import type { AskQuestionInput } from './api'

const LONGEST = 300

type Props = { inviteCode: string; myMemberId: string; onRefused: () => void }

export function AskQuestionForm({ inviteCode, myMemberId, onRefused }: Props) {
  const router = useRouter()
  const box = useRef<HTMLTextAreaElement>(null)
  const draft = `draft:question:${myMemberId}`
  const text = useDraft(draft, box)
  const { form, filled, check } = useFilledForm()
  const { sending, refusal, send } = useSend()
  const [leaving, startLeaving] = useTransition()
  const busy = sending || leaving

  function ask(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const chosen = new FormData(event.currentTarget)
    void send(
      () =>
        askQuestionAction(inviteCode, {
          text: text.trim(),
          department: chosen.get('department') as Department,
          revealDelay: chosen.get('revealDelay') as AskQuestionInput['revealDelay'],
        }),
      ({ questionId }) => {
        saveDraft(draft, '')
        startLeaving(() => router.push(`/b/${inviteCode}/q/${questionId}`))
      },
      onRefused,
    )
  }

  return (
    <form ref={form} className={ui.stack} onChange={check} onSubmit={ask}>
      <h2 className={`${ui.big} ${ui.greeting}`}>
        <NameTag /> 오늘은 뭘 물어볼까요?
      </h2>
      <div className={ui.box}>
        <textarea
          ref={box}
          className={ui.write}
          aria-label="질문"
          placeholder="예: 주말에 뭐 하면 좋을까?"
          maxLength={LONGEST}
          value={text}
          onChange={(event) => saveDraft(draft, event.target.value)}
        />
        <fieldset>
          <legend className={ui.legend}>답변 말투</legend>
          <div className={ui.chips}>
            {Object.entries(DEPARTMENT_NAMES).map(([department, name]) => (
              <label key={department} className={ui.choice}>
                <input type="radio" name="department" value={department} required />
                <span className={ui.chip}>{name}</span>
              </label>
            ))}
          </div>
        </fieldset>
        {refusal && <Refusal code={refusal} typed />}
        <div className={ui.send}>
          <label className={ui.field}>
            <span className={ui.note}>정체 공개</span>
            <select className={ui.select} name="revealDelay" defaultValue="ONE_DAY">
              <option value="TEN_MINUTES">답이 나오고 10분 뒤</option>
              <option value="ONE_HOUR">답이 나오고 1시간 뒤</option>
              <option value="ONE_DAY">답이 나오고 24시간 뒤</option>
            </select>
          </label>
          <button className={ui.button} disabled={!filled || !text.trim() || busy}>
            {busy ? '보내는 중…' : '질문 보내기'}
          </button>
        </div>
      </div>
      <div className={ui.between}>
        <p className={ui.note}>이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요.</p>
        <span className={ui.count}>
          {text.length}/{LONGEST}
        </span>
      </div>
    </form>
  )
}
