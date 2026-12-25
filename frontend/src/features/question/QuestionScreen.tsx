'use client'

import Link from 'next/link'
import { useEffect, useRef } from 'react'
import { useLatest, type Latest } from '../../platform/useLatest'
import { useServerNow } from '../../platform/useServerNow'
import { DEPARTMENT_NAMES } from '../../shared/api/departmentNames'
import { OfflineNotice } from '../../shared/ui/OfflineNotice'
import { Reply } from '../../shared/ui/Reply'
import ui from '../../shared/ui/screen.module.css'
import type { Question } from './api'
import { GuessPanel, RevealEarly } from './GuessPanel'
import { RevealResult } from './RevealResult'
import { ShareQuestion } from './ShareQuestion'
import { AnswerForm, forgetAnswerDraft, SubstituteSeat } from './SubstituteSeat'

export function QuestionScreen({ inviteCode, first }: { inviteCode: string; first: Latest<Question> }) {
  const branch = `/b/${inviteCode}`
  const { questionId } = first.data
  const { data: question, now: readAt, offline, show, readNow } = useLatest(`${branch}/q/${questionId}/latest`, first)
  const now = useServerNow(readAt)
  const step = useRef<HTMLElement>(null)
  const { status, viewer, reveal } = question
  const answered = status !== 'WAITING' && status !== 'ANSWERING'

  useEffect(() => {
    if (answered) forgetAnswerDraft(questionId)
  }, [answered, questionId])

  const play = {
    inviteCode,
    question,
    onPlayed(next: Question) {
      show(next)
      // The button that was pressed is gone with the step before.
      step.current?.focus()
    },
    onRefused: readNow,
  }

  return (
    <>
      <OfflineNotice offline={offline} />
      <header className={ui.top}>
        <Link href={branch}>‹ 지점으로</Link>
      </header>
      <main className={ui.page}>
        <h1 className={ui.small}>{question.askerNickname} 님의 질문</h1>
        <div className={ui.talk} aria-live="polite">
          <p className={ui.asked}>{question.text}</p>
          {!viewer.writing && <Answer question={question} />}
        </div>
        <section ref={step} tabIndex={-1} aria-label="지금 할 일" className={ui.step}>
          {status === 'WAITING' && viewer.asker && (
            <ShareQuestion inviteCode={inviteCode} questionId={questionId} waiting />
          )}
          {!answered && viewer.writing && <AnswerForm {...play} now={now} />}
          {!answered && !viewer.writing && !viewer.asker && <SubstituteSeat {...play} />}
          {status === 'GUESSING' && <GuessPanel {...play} now={now} />}
          {status === 'GUESSING' && viewer.asker && (
            <ShareQuestion inviteCode={inviteCode} questionId={questionId} waiting={false} />
          )}
          {viewer.canReveal && <RevealEarly {...play} />}
          {reveal && <RevealResult inviteCode={inviteCode} reveal={reveal} counted={viewer.counted} />}
          {status === 'CLOSED' && (
            <Link className={ui.plainButton} href={branch}>
              지점으로 돌아가기
            </Link>
          )}
        </section>
      </main>
    </>
  )
}

function Answer({ question: { status, viewer, department, answerText, reveal } }: { question: Question }) {
  return (
    <Reply name={reveal?.substituteNickname} department={DEPARTMENT_NAMES[department]}>
      {status === 'WAITING' && (
        <p className={ui.text}>
          {viewer.asker ? '아직 자리에 아무도 없어요. 대타를 기다리고 있어요.' : 'AI 자리가 비어 있어요. 대타로 서 볼래요?'}
        </p>
      )}
      {status === 'ANSWERING' && (
        <>
          <span className={ui.dots} aria-hidden="true">
            <i />
            <i />
            <i />
          </span>
          <p className={ui.soft}>대타가 정해졌어요. 지금 답을 쓰고 있어요.</p>
        </>
      )}
      {status === 'CLOSED' && <p className={ui.text}>24시간 동안 답할 대타가 없어서 질문이 닫혔어요.</p>}
      {answerText && <p className={ui.text}>{answerText}</p>}
    </Reply>
  )
}
