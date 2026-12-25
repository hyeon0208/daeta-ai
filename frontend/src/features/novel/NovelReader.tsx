'use client'

import Link from 'next/link'
import { useEffect, useRef, useState, type TouchEvent } from 'react'
import { CopyLink } from '../../platform/CopyLink'
import { useWideScreen } from '../../platform/useWideScreen'
import book from '../../shared/ui/book.module.css'
import { BookNotice } from '../../shared/ui/BookScreen'
import type { Novel } from './api'
import styles from './novel.module.css'
import { pagesOf, type Sentence } from './pages'
import { StartWriting } from './StartWriting'

const SWIPE = 50

export function NovelReader({ novelId, novel }: { novelId: string; novel: Novel }) {
  const pages = pagesOf(novel.sentences)
  const step = useWideScreen() ? 2 : 1
  const [turned, setTurned] = useState({ page: 0, forward: true })
  // On a wide screen the left page is always the first, third, fifth.
  const at = turned.page - (turned.page % step)
  const shown = pages.slice(at, at + step)
  const isFirst = at === 0
  const isLast = at + step >= pages.length

  function turn(forward: boolean) {
    if (forward ? isLast : isFirst) return
    setTurned({ page: forward ? at + step : at - step, forward })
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
      </header>
      <main className={book.spread} onTouchStart={onTouchStart} onTouchEnd={onTouchEnd}>
        <div key={at} className={turned.forward ? styles.forward : styles.backward}>
          {shown.map((sentences, order) => (
            <div key={order} className={book.leaf}>
              {at + order === 0 && <h1 className={book.heading}>{novel.title}</h1>}
              <Prose sentences={sentences} />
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
      {sentences.map(({ text, mine }, order) => (
        <span key={order}>
          {mine ? <mark>{text}</mark> : <span>{text}</span>}{' '}
        </span>
      ))}
    </p>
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
