'use client'

import Link from 'next/link'
import { useEffect, useRef, useState, type RefObject, type TouchEvent } from 'react'
import { CopyLink } from '../../platform/CopyLink'
import { useSend } from '../../platform/useSend'
import { useWideScreen } from '../../platform/useWideScreen'
import book from '../../shared/ui/book.module.css'
import { BookNotice } from '../../shared/ui/BookScreen'
import { reportSentenceAction } from './actions'
import type { Novel } from './api'
import { AskReport } from './AskReport'
import styles from './novel.module.css'
import { pagesOf, wordsOf, type Sentence } from './pages'
import { StartWriting } from './StartWriting'

const SWIPE = 50
const COVERED = '신고했어요. 운영자가 확인할 때까지 가려 둘게요.'
const LOOKED_AT = '운영자가 이미 확인한 문장이라 그대로 두었어요.'

type Placed = Sentence & { position: number }

export function NovelReader({ novelId, novel }: { novelId: string; novel: Novel }) {
  // Paged by the novel as it came: covering a sentence must not move the others to another page.
  const pages = pagesOf(novel.sentences.map((sentence, position): Placed => ({ ...sentence, position })))
  const [states, setStates] = useState<Record<number, Sentence['state']>>({})
  const [picking, setPicking] = useState(false)
  const [picked, setPicked] = useState<number | null>(null)
  const [notice, setNotice] = useState('')
  const status = useRef<HTMLParagraphElement>(null)
  const pickedButton = useRef<HTMLButtonElement>(null)
  const reporting = useSend()
  const step = useWideScreen() ? 2 : 1
  const [turned, setTurned] = useState({ page: 0, forward: true })
  // On a wide screen the left page is always the first, third, fifth.
  const at = turned.page - (turned.page % step)
  const shown = pages
    .slice(at, at + step)
    .map((page) => page.map((sentence) => ({ ...sentence, state: states[sentence.position] ?? sentence.state })))
  const isFirst = at === 0
  const isLast = at + step >= pages.length

  function turn(forward: boolean) {
    // While a report is on its way the page stays, so that its answer is seen.
    if ((forward ? isLast : isFirst) || reporting.sending) return
    choose(null)
    setNotice('')
    setTurned({ page: forward ? at + step : at - step, forward })
  }

  function choose(position: number | null) {
    setPicked(position)
    reporting.forget()
  }

  function pick(starting: boolean) {
    setPicking(starting)
    choose(null)
    setNotice('')
  }

  function report(position: number) {
    void reporting.send(
      () => reportSentenceAction(novelId, position),
      ({ state }) => {
        pick(false)
        setStates((before) => ({ ...before, [position]: state }))
        setNotice(state === 'SHOWN' ? LOOKED_AT : COVERED)
        // What was pressed is gone, so the keyboard goes to what came of it.
        status.current?.focus()
      },
    )
  }

  useEffect(() => {
    function onKey({ key, target, altKey, ctrlKey, metaKey, shiftKey }: KeyboardEvent) {
      // With another key held down an arrow belongs to the browser: back, forward or selecting text.
      if (altKey || ctrlKey || metaKey || shiftKey || target instanceof HTMLInputElement) return
      if (key === 'ArrowRight') turn(true)
      if (key === 'ArrowLeft') turn(false)
    }
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  })

  const touched = useRef({ x: 0, y: 0 })
  function onTouchStart({ changedTouches }: TouchEvent) {
    const { clientX, clientY } = changedTouches[0]
    touched.current = { x: clientX, y: clientY }
  }
  function onTouchEnd({ changedTouches }: TouchEvent) {
    const { clientX, clientY } = changedTouches[0]
    const across = clientX - touched.current.x
    // A finger that moves more down than across is scrolling.
    if (Math.abs(across) > SWIPE && Math.abs(across) > Math.abs(clientY - touched.current.y)) turn(across < 0)
  }

  return (
    <div className={book.book}>
      <header className={book.top}>
        <Link href="/novels">완성된 소설</Link>
        <button type="button" className={styles.report} disabled={reporting.sending} onClick={() => pick(!picking)}>
          {picking ? '그만두기' : '문장 신고'}
        </button>
      </header>
      <main className={book.spread} onTouchStart={onTouchStart} onTouchEnd={onTouchEnd}>
        <div key={at} className={turned.forward ? styles.forward : styles.backward}>
          {shown.map((sentences, order) => (
            <div key={order} className={book.leaf}>
              {at + order === 0 && <h1 className={book.heading}>{novel.title}</h1>}
              {order === 0 && (
                <p ref={status} tabIndex={-1} role="status" className={picking || notice ? styles.done : book.hidden}>
                  {picking ? '신고할 문장을 눌러 주세요.' : notice}
                </p>
              )}
              {picking ? (
                <Choices sentences={sentences} picked={picked} sending={reporting.sending} onPick={choose} pickedButton={pickedButton} />
              ) : (
                <Prose sentences={sentences} />
              )}
              {picked !== null && sentences.some(({ position }) => position === picked) && (
                <AskReport
                  key={picked}
                  title="이 문장을 신고할까요?"
                  consequence="바로 모두에게 가려지고, 운영자가 확인해요."
                  label="신고하기"
                  sending={reporting.sending}
                  refusal={reporting.refusal}
                  onReport={() => report(picked)}
                  onCancel={() => {
                    pickedButton.current?.focus()
                    choose(null)
                  }}
                />
              )}
              {at + order === pages.length - 1 && <Ending novelId={novelId} novel={novel} />}
            </div>
          ))}
        </div>
      </main>
      <footer className={book.foot}>
        <nav className={styles.turning} aria-label="쪽 넘기기">
          <button type="button" disabled={isFirst} onClick={() => turn(false)}>
            ← 앞 쪽
          </button>
          <span role="status">
            {shown.length > 1 ? `${at + 1}-${at + shown.length}` : at + 1} / {pages.length}
          </span>
          <button type="button" disabled={isLast} onClick={() => turn(true)}>
            다음 쪽 →
          </button>
        </nav>
      </footer>
    </div>
  )
}

function Prose({ sentences }: { sentences: Sentence[] }) {
  return (
    <p className={book.prose}>
      {sentences.map((sentence, order) => (
        <span key={order}>
          <Words sentence={sentence} />{' '}
        </span>
      ))}
    </p>
  )
}

function Words({ sentence }: { sentence: Sentence }) {
  const words = wordsOf(sentence)
  if (sentence.state !== 'SHOWN') return <span className={styles.gone}>{words}</span>
  return sentence.mine ? <mark>{words}</mark> : <span>{words}</span>
}

type ChoicesProps = {
  sentences: Placed[]
  picked: number | null
  pickedButton: RefObject<HTMLButtonElement | null>
  sending: boolean
  onPick: (position: number) => void
}

/** One sentence to a line, so that a finger finds it. The prepared one and those not shown cannot be reported. */
function Choices({ sentences, picked, pickedButton, sending, onPick }: ChoicesProps) {
  return (
    <ul className={styles.choices}>
      {sentences.map((sentence) => (
        <li key={sentence.position}>
          {sentence.prepared || sentence.state !== 'SHOWN' ? (
            <p>
              <Words sentence={sentence} />
            </p>
          ) : (
            <button
              ref={sentence.position === picked ? pickedButton : undefined}
              type="button"
              aria-pressed={sentence.position === picked}
              disabled={sending}
              onClick={() => onPick(sentence.position)}
            >
              <Words sentence={sentence} />
            </button>
          )}
        </li>
      ))}
    </ul>
  )
}

function Ending({ novelId, novel }: { novelId: string; novel: Novel }) {
  return (
    <>
      <p className={styles.end}>끝</p>
      <p className={book.note}>
        지은이 {novel.writerCount}명. 첫 문장은 ‘다음 문장’이 준비했어요.
        {novel.sentences.some(({ mine }) => mine) && (
          <>
            <br />
            <span className={book.mine}>밑줄</span>은 내가 쓴 문장이고 나에게만 보여요.
          </>
        )}
      </p>
      <div className={book.actions}>
        <div className={styles.copy}>
          <CopyLink label="링크" path={`/novels/${novelId}`} main />
        </div>
        <StartWriting label="나도 이어 쓰기" plain />
      </div>
    </>
  )
}

export function UnfinishedNovel() {
  return (
    <BookNotice
      title="아직 쓰는 중인 소설이에요"
      text="완성되면 이 링크에서 읽을 수 있어요. 기다리는 동안 한 문장 이어 써 보세요."
    >
      <StartWriting />
      <Link className={book.plainButton} href="/novels">
        완성된 소설 읽기
      </Link>
    </BookNotice>
  )
}

export function MissingNovel() {
  return (
    <BookNotice title="이 소설을 찾을 수 없어요" text="링크가 잘렸는지 확인해 주세요.">
      <Link className={book.button} href="/novels">
        완성된 소설 읽기
      </Link>
      <StartWriting plain />
    </BookNotice>
  )
}
