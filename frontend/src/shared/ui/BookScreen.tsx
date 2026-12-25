import Link from 'next/link'
import type { ReactNode } from 'react'
import book from './book.module.css'

type Props = { children: ReactNode; home?: ReactNode; aside?: ReactNode; foot?: ReactNode }

/** An open book. Its children are one or two leaves: side by side when there is room, one below the other on a phone. */
export function BookScreen({ children, home = <Link href="/">다음 문장</Link>, aside, foot }: Props) {
  return (
    <div className={book.book}>
      <header className={book.top}>
        {home}
        {aside}
      </header>
      <main className={book.spread}>{children}</main>
      <footer className={book.foot}>{foot}</footer>
    </div>
  )
}

export function Leaf({ children }: { children: ReactNode }) {
  return <div className={book.leaf}>{children}</div>
}

/** A page with one thing to say and what to do next. */
export function BookNotice({ title, text, children }: { title: string; text: string; children: ReactNode }) {
  return (
    <BookScreen>
      <Leaf>
        <h1 className={book.heading}>{title}</h1>
        <p className={book.lead}>{text}</p>
      </Leaf>
      <Leaf>
        <div className={book.actions}>{children}</div>
      </Leaf>
    </BookScreen>
  )
}

export function BookLoading({ text }: { text: string }) {
  return (
    <BookScreen>
      <Leaf>
        <p role="status" className={book.lead}>
          {text}
        </p>
      </Leaf>
    </BookScreen>
  )
}
