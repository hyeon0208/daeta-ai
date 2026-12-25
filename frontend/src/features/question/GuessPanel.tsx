'use client'

import { useState, type FormEvent } from 'react'
import { useSend } from '../../platform/useSend'
import { Refusal } from '../../shared/ui/Refusal'
import ui from '../../shared/ui/screen.module.css'
import { revealSubstituteAction, submitGuessAction } from './actions'
import type { Question } from './api'
import { hoursAndMinutes } from './timeLeft'

type Props = { inviteCode: string; question: Question; onPlayed: (question: Question) => void; onRefused: () => void }

function revealText(question: Question, now: number): string {
  const left = Date.parse(question.revealDueAt ?? '') - now
  return left > 0 ? `모두 고르거나 ${hoursAndMinutes(left)}이 지나면 정체가 공개돼요.` : '곧 정체가 공개돼요.'
}

/** The substitute sees the same, so nothing here may depend on who the viewer is. */
export function GuessPanel({ inviteCode, question, now, onPlayed, onRefused }: Props & { now: number }) {
  const [pickedId, setPickedId] = useState<string | null>(null)
  const { sending, refusal, send } = useSend()
  const { candidates, viewer } = question
  const nicknameOf = (id: string | null | undefined) => candidates.find(({ memberId }) => memberId === id)?.nickname

  if (!viewer.canGuess) {
    return (
      <div className={ui.tightStack}>
        <h2>{nicknameOf(viewer.guessedMemberId)} 님을 골랐어요</h2>
        <p className={ui.note}>{revealText(question, now)}</p>
      </div>
    )
  }

  function guess(event: FormEvent) {
    event.preventDefault()
    if (pickedId) void send(() => submitGuessAction(inviteCode, question.questionId, pickedId), onPlayed, onRefused)
  }

  const picked = nicknameOf(pickedId)
  return (
    <form className={ui.stack} onSubmit={guess}>
      <h2 id="guess-title">이 답, 누가 썼을까요?</h2>
      {!viewer.counted && <p>대타가 정해진 뒤에 들어와서 이번 판은 점수가 없어요. 그래도 골라 볼 수 있어요.</p>}
      <div role="radiogroup" aria-labelledby="guess-title" className={ui.pick}>
        {candidates.map(({ memberId, nickname }) => (
          <label key={memberId} className={ui.choice}>
            <input
              type="radio"
              name="candidate"
              value={memberId}
              checked={memberId === pickedId}
              onChange={() => setPickedId(memberId)}
            />
            <span className={ui.chip}>{nickname}</span>
          </label>
        ))}
      </div>
      {refusal && <Refusal code={refusal} />}
      <button className={ui.wideButton} disabled={!picked || sending}>
        {sending ? '보내는 중…' : picked ? `${picked} 님으로 정하기` : '정하기'}
      </button>
      <p className={ui.note}>한 번만 고를 수 있어요. {revealText(question, now)}</p>
    </form>
  )
}

export function RevealEarly({ inviteCode, question, onPlayed, onRefused }: Props) {
  const [asking, setAsking] = useState(false)
  const { sending, refusal, send } = useSend()

  if (!asking) {
    return (
      <button type="button" className={ui.plainButton} onClick={() => setAsking(true)}>
        지금 공개하기
      </button>
    )
  }

  return (
    <div className={ui.stack}>
      <p>지금 공개하면 아직 고르지 않은 친구는 더 고를 수 없어요.</p>
      {refusal && <Refusal code={refusal} />}
      <div className={ui.pick}>
        <button
          type="button"
          className={ui.button}
          disabled={sending}
          onClick={() => void send(() => revealSubstituteAction(inviteCode, question.questionId), onPlayed, onRefused)}
        >
          {sending ? '여는 중…' : '정체 공개하기'}
        </button>
        {/* The button that opened this is gone, and the harmless answer is the one to land on. */}
        <button type="button" className={ui.plainButton} autoFocus onClick={() => setAsking(false)}>
          더 기다리기
        </button>
      </div>
    </div>
  )
}
