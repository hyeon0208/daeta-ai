import type { ReactNode } from 'react'
import { NameTag } from './NameTag'
import ui from './screen.module.css'

/** A screen outside of a branch. */
export function BrandScreen({ children }: { children: ReactNode }) {
  return (
    <>
      <header className={ui.top}>
        <p className={ui.brand}>
          대타 <NameTag />
        </p>
      </header>
      <main className={ui.page}>{children}</main>
    </>
  )
}

/** Says why there is nothing to do here, and leads on. */
export function DeadEnd({ title, text, children }: { title: string; text: string; children: ReactNode }) {
  return (
    <BrandScreen>
      <div className={ui.stack}>
        <h1>{title}</h1>
        <p className={ui.soft}>{text}</p>
        {children}
      </div>
    </BrandScreen>
  )
}
