'use client'

import Link from 'next/link'
import { useRef, useState, type FormEvent } from 'react'
import { saveDraft, useDraft } from '../../platform/useDraft'
import type { Latest } from '../../platform/useLatest'
import { useSend } from '../../platform/useSend'
import { useServerNow } from '../../platform/useServerNow'
import { UNREACHABLE } from '../../shared/api/apiResult'
import { refusalText } from '../../shared/api/refusalText'
import book from '../../shared/ui/book.module.css'
import { BookNotice, BookScreen, Leaf } from '../../shared/ui/BookScreen'
import { addSentenceAction, reportPreviousAction, skipTurnAction, takeTurnAction } from './actions'
import type { Turn, Written } from './api'
import { AskReport } from './AskReport'
import styles from './novel.module.css'
import { FULL, lengthOf, longestFor, SHORTEST, timeLeft } from './sentence'

// One draft for the tab, not for the turn: a sentence that came too late goes on in the next novel.
const DRAFT = 'draft:sentence'
const ONE_MINUTE = 60_000

type Sent = Written & { text: string }

export function WriteSentence({ first }: { first: Latest<Turn | null> }) {
  const [latest, setLatest] = useState(first)
  const [sent, setSent] = useState<Sent | null>(null)
  const [reported, setReported] = useState(false)
  const { sending, refusal, send } = useSend()

  const open = (next: Latest<Turn>) => {
    setSent(null)
    setReported(false)
    setLatest(next)
  }
  const openAfterReport = (next: Latest<Turn>) => {
    open(next)
    setReported(true)
  }
  const takeAnother = (label: string) => (
    <>
      <button type="button" className={book.button} disabled={sending} onClick={() => void send(takeTurnAction, open)}>
        {sending ? '소설을 찾는 중…' : label}
      </button>
      {refusal && (
        <p role="alert" className={book.message}>
          {refusalText(refusal)}
        </p>
      )}
    </>
  )

  if (sent) return <SentenceSent sent={sent}>{takeAnother('다른 소설 이어 쓰기')}</SentenceSent>
  if (!latest.data) {
    return (
      <BookNotice title="이어 쓸 소설을 받아 볼까요?" text="앞 문장 하나를 보고 5분 안에 다음 문장을 써요.">
        {takeAnother('이어 쓰기')}
      </BookNotice>
    )
  }
  // A new turn starts without what was said about the one before.
  return (
    <WritingTurn
      key={latest.data.turnId}
      turn={latest.data}
      readAt={latest.now}
      afterReport={reported}
      onTurn={open}
      onReported={openAfterReport}
      onSent={setSent}
    />
  )
}

type WritingProps = {
  turn: Turn
  readAt: number
  afterReport: boolean
  onTurn: (next: Latest<Turn>) => void
  onReported: (next: Latest<Turn>) => void
  onSent: (sent: Sent) => void
}

function WritingTurn({ turn, readAt, afterReport, onTurn, onReported, onSent }: WritingProps) {
  const paper = useRef<HTMLTextAreaElement>(null)
  const text = useDraft(DRAFT, paper)
  // Apart from each other: after a lost connection the button to press again is the one that was pressed.
  const adding = useSend()
  const skipping = useSend()
  const taking = useSend()
  const reporting = useSend()
  const [asking, setAsking] = useState(false)
  const [calledOff, setCalledOff] = useState(false)
  const busy = adding.sending || skipping.sending || taking.sending || reporting.sending
  // The sentence of which nobody knows whether it arrived. Only sending the same one again tells, also after the time is over.
  const [lost, setLost] = useState<string | null>(null)
  const canResend = adding.refusal === UNREACHABLE && text.trim() === lost

  const left = Date.parse(turn.endsAt) - useServerNow(readAt)
  const refusedAsEnded = [adding.refusal, skipping.refusal, reporting.refusal].includes('TURN_ENDED')
  const ended = refusedAsEnded || (left <= 0 && !canResend && !adding.sending && !reporting.sending)
  const refusals = ended
    ? [taking.refusal && refusalText(taking.refusal)]
    : [adding.refusal && refusalText(adding.refusal, true), skipping.refusal && refusalText(skipping.refusal), !asking && reporting.refusal && refusalText(reporting.refusal)]

  const length = lengthOf(text)
  const longest = longestFor(turn)
  const missing = SHORTEST - length
  const extra = length - longest

  const canSend = !ended && !busy && !asking && missing <= 0 && extra <= 0

  function add(event: FormEvent) {
    event.preventDefault()
    const sentence = text.trim()
    void adding.send(
      () => addSentenceAction(turn.turnId, sentence),
      (written) => {
        saveDraft(DRAFT, '')
        onSent({ ...written, text: sentence })
      },
      (code) => {
        if (code === UNREACHABLE) setLost(sentence)
      },
    )
  }

  function report() {
    void reporting.send(
      () => reportPreviousAction(turn.turnId),
      onReported,
      (code) => {
        if (code !== UNREACHABLE) setAsking(false)
      },
    )
  }

  return (
    <BookScreen
      aside={
        <span role="timer">{ended ? '시간이 지났어요' : `${timeLeft(left)} 남음`}</span>
      }
      foot={`${turn.filledLength} / ${FULL}자`}
    >
      <Leaf>
        {afterReport && (
          <p role="status" className={styles.done}>
            신고했어요. 다른 소설을 가져왔어요.
          </p>
        )}
        <div>
          <p className={book.note}>앞 이야기는 완성되면 펼쳐져요</p>
          <CoveredLines filledLength={turn.filledLength} />
        </div>
        {turn.lastTurn && <p className={styles.ending}>마지막 문장이에요. 이야기를 끝내 주세요.</p>}
        <p className={book.prose}>{turn.previousSentence}</p>
      </Leaf>
      <Leaf>
        <form className={book.stack} onSubmit={add}>
          <textarea
            ref={paper}
            className={styles.paper}
            aria-label="다음 문장"
            aria-describedby="sentence-length"
            placeholder="다음 문장을 써 주세요"
            enterKeyHint="send"
            onKeyDown={(event) => {
              // The keyboard of a phone covers the button, so its own key sends. With a mouse at hand, Enter must not
              // publish by habit. While a letter is being composed the key only ends the letter.
              if (event.key !== 'Enter' || event.nativeEvent.isComposing || !window.matchMedia?.('(pointer: coarse)').matches) return
              event.preventDefault()
              if (canSend) event.currentTarget.form?.requestSubmit()
            }}
            value={text}
            onChange={(event) => saveDraft(DRAFT, event.target.value.replace(/\s*[\r\n]+\s*/g, ' '))}
          />
          <div className={styles.count}>
            <span>
              {SHORTEST}~{longest}자
            </span>
            <span>
              <b>{length}</b> / {longest}자
            </span>
          </div>
          <p id="sentence-length" className={book.note}>
            {length > 0 && missing > 0 && `${missing}글자 더 써 주세요.`}
            {extra > 0 && `${extra}글자 줄여 주세요.`}
          </p>
          <p role="status" className={book.hidden}>
            {!ended && left <= ONE_MINUTE && '1분 남았어요.'}
          </p>
          {ended && (
            <p role="alert" className={book.message}>
              {left <= 0 ? '5분이 지나 이 소설은 다음 사람에게 넘어갔어요.' : '이 자리는 이미 끝났어요.'}
              {lost && ' 앞서 보낸 문장은 들어갔을 수 있으니 내 책장에서 확인해 주세요.'}
              {text && ' 쓰던 글은 그대로 있어요.'}
            </p>
          )}
          {refusals.map(
            (reason) =>
              reason && (
                <p key={reason} role="alert" className={book.message}>
                  {reason}
                </p>
              ),
          )}
          <p className={book.note}>쓴 문장은 모두에게 공개돼요. 이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요. 보탠 문장은 이 소설에 계속 실려요.</p>
          {ended ? (
            <>
              <button
                type="button"
                className={book.button}
                disabled={busy}
                onClick={() => void taking.send(takeTurnAction, onTurn)}
              >
                {taking.sending ? '소설을 찾는 중…' : '새 문장 받아서 이어 쓰기'}
              </button>
              {lost && (
                <Link className={book.quietButton} href="/shelf">
                  내 책장
                </Link>
              )}
            </>
          ) : asking ? (
            <AskReport
              title="앞 문장을 신고할까요?"
              consequence="다른 소설을 받고 쓰던 글은 그대로 있어요. 앞 문장은 운영자가 이미 확인한 것이 아니면 바로 가려져요."
              label="신고하고 다른 소설 받기"
              sending={reporting.sending}
              refusal={reporting.refusal}
              onReport={report}
              onCancel={() => {
                reporting.forget()
                setAsking(false)
                setCalledOff(true)
              }}
            />
          ) : (
            <>
              <button className={book.button} disabled={!canSend}>
                {adding.sending ? '보내는 중…' : adding.refusal === UNREACHABLE ? '다시 보내기' : '이 문장 보태기'}
              </button>
              {skipping.refusal !== 'SKIP_LIMIT' && adding.refusal !== UNREACHABLE && (
                <button
                  type="button"
                  className={book.quietButton}
                  disabled={busy}
                  onClick={() => void skipping.send(() => skipTurnAction(turn.turnId), onTurn)}
                >
                  {skipping.sending ? '소설을 찾는 중…' : '다른 소설 받기'}
                </button>
              )}
              {reporting.refusal !== 'REPORT_LIMIT' && adding.refusal !== UNREACHABLE && (
                <button
                  type="button"
                  className={book.quietButton}
                  // Comes back in place of the question that had the keyboard.
                  autoFocus={calledOff}
                  disabled={busy}
                  onClick={() => setAsking(true)}
                >
                  앞 문장 신고
                </button>
              )}
            </>
          )}
        </form>
      </Leaf>
    </BookScreen>
  )
}

/** Stands for what is hidden: more lines the fuller the novel is, never the text itself. */
function CoveredLines({ filledLength }: { filledLength: number }) {
  return (
    <div className={styles.covered} aria-hidden="true">
      {Array.from({ length: Math.max(1, Math.round(filledLength / 50)) }, (_, line) => (
        <i key={line} />
      ))}
    </div>
  )
}

function SentenceSent({ sent, children }: { sent: Sent; children: React.ReactNode }) {
  const finished = sent.finishedNovelId

  return (
    <BookScreen foot={finished ? `${sent.filledLength}자로 끝` : `${sent.filledLength} / ${FULL}자`}>
      <Leaf>
        <h1 className={book.heading}>{finished ? '소설이 완성됐어요' : '한 문장 보탰어요'}</h1>
        <p className={book.prose}>
          <span className={book.mine}>{sent.text}</span>
        </p>
        <p className={book.lead}>
          {finished
            ? '이제 처음부터 읽을 수 있어요.'
            : '다음 사람은 이 문장만 보고 이어 써요. 완성되면 내 책장에서 읽을 수 있어요.'}
        </p>
      </Leaf>
      <Leaf>
        <div className={book.actions}>
          {finished && (
            <Link className={book.button} href={`/novels/${finished}`}>
              처음부터 읽기
            </Link>
          )}
          {children}
          {!finished && (
            <>
              <Link className={book.plainButton} href="/novels">
                완성된 소설 읽기
              </Link>
              <Link className={book.quietButton} href="/shelf">
                내 책장
              </Link>
            </>
          )}
        </div>
      </Leaf>
    </BookScreen>
  )
}
