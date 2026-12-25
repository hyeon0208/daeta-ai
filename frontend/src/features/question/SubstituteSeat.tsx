'use client'

import { useRef, type FormEvent } from 'react'
import { saveDraft, useDraft } from '../../platform/useDraft'
import { useSend } from '../../platform/useSend'
import { Refusal } from '../../shared/ui/Refusal'
import ui from '../../shared/ui/screen.module.css'
import { claimSubstituteAction, submitAnswerAction } from './actions'
import type { Question } from './api'
import { minutesAndSeconds } from './timeLeft'
import { VoiceGuide } from './VoiceGuide'

const LONGEST = 1_000

type Props = { inviteCode: string; question: Question; onPlayed: (question: Question) => void; onRefused: () => void }

const answerDraft = (questionId: string) => `draft:answer:${questionId}`

/** What is left of an answer would tell whoever holds the phone who the substitute was. */
export const forgetAnswerDraft = (questionId: string) => saveDraft(answerDraft(questionId), '')

export function SubstituteSeat({ inviteCode, question, onPlayed, onRefused }: Props) {
  const text = useDraft(answerDraft(question.questionId))
  const { sending, refusal, send } = useSend()
  // Text that is still here was never sent: the seat was lost before.
  const why = refusal ?? (text ? 'SEAT_LOST' : null)

  return (
    <div className={ui.stack}>
      {why && <Refusal code={why} />}
      {text && (
        <div className={ui.panel}>
          <p className={ui.note}>쓰던 글</p>
          <p className={ui.text}>{text}</p>
        </div>
      )}
      {question.viewer.canClaim && (
        <>
          <ul className={ui.rules}>
            <li>10분 안에 답을 써야 해요. 넘기면 자리가 풀려요.</li>
            <li>판이 끝나면 내가 썼다고 모두에게 공개돼요.</li>
          </ul>
          <button
            type="button"
            className={ui.wideButton}
            disabled={sending}
            onClick={() => void send(() => claimSubstituteAction(inviteCode, question.questionId), onPlayed, onRefused)}
          >
            {sending ? '서는 중…' : text ? '다시 대타 서기' : '대타 서기'}
          </button>
        </>
      )}
    </div>
  )
}

export function AnswerForm({ inviteCode, question, now, onPlayed, onRefused }: Props & { now: number }) {
  const box = useRef<HTMLTextAreaElement>(null)
  const draft = answerDraft(question.questionId)
  const text = useDraft(draft, box)
  const { sending, refusal, send } = useSend()

  function answer(event: FormEvent) {
    event.preventDefault()
    void send(() => submitAnswerAction(inviteCode, question.questionId, text.trim()), onPlayed, onRefused)
  }

  return (
    <form className={ui.stack} onSubmit={answer}>
      <div className={ui.between}>
        <h2>AI인 척 답을 써 주세요</h2>
        {/* Sending stays possible at 0:00: the server decides whether the seat is still mine. */}
        {question.answerDueAt && (
          <span role="timer" className={ui.timer}>
            <span className={ui.hidden}>남은 시간 </span>
            {minutesAndSeconds(Date.parse(question.answerDueAt) - now)}
          </span>
        )}
      </div>
      <VoiceGuide department={question.department} />
      <div className={ui.box}>
        <textarea
          ref={box}
          className={`${ui.write} ${ui.tall}`}
          aria-label="답변"
          maxLength={LONGEST}
          value={text}
          onChange={(event) => saveDraft(draft, event.target.value)}
        />
        {refusal && <Refusal code={refusal} typed />}
        <div className={ui.send}>
          <span className={ui.count}>
            {text.length}/{LONGEST}
          </span>
          <button className={ui.button} disabled={!text.trim() || sending}>
            {sending ? '보내는 중…' : 'AI인 척 보내기'}
          </button>
        </div>
      </div>
      <ul className={ui.rules}>
        <li>보낸 답은 고칠 수 없어요.</li>
        <li>이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요.</li>
      </ul>
    </form>
  )
}
