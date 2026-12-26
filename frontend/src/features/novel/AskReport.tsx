'use client'

import { useEffect, useRef } from 'react'
import { refusalText } from '../../shared/api/refusalText'
import book from '../../shared/ui/book.module.css'
import styles from './novel.module.css'

type Props = {
  title: string
  consequence: string
  label: string
  sending: boolean
  refusal: string | null
  onReport: () => void
  onCancel: () => void
}

/** Asks once more: a report covers the sentence for everyone at once. */
export function AskReport({ title, consequence, label, sending, refusal, onReport, onCancel }: Props) {
  const heading = useRef<HTMLHeadingElement>(null)
  // It opens below what was pressed, so a keyboard or a screen reader has to be brought to it.
  useEffect(() => heading.current?.focus(), [])

  return (
    <section className={styles.ask}>
      <h2 ref={heading} tabIndex={-1}>
        {title}
      </h2>
      <p className={book.note}>{consequence}</p>
      {refusal && (
        <p role="alert" className={book.message}>
          {refusalText(refusal)}
        </p>
      )}
      <button type="button" className={book.button} disabled={sending} onClick={onReport}>
        {sending ? '보내는 중…' : label}
      </button>
      <button type="button" className={book.quietButton} disabled={sending} onClick={onCancel}>
        취소
      </button>
    </section>
  )
}
