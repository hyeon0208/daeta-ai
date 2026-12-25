import type { ReactNode } from 'react'
import { NameTag } from './NameTag'
import ui from './screen.module.css'

export function Reply({ name, department, children }: { name?: string; department: string; children: ReactNode }) {
  return (
    <article className={ui.reply} aria-label="답변">
      <p className={ui.by}>
        <NameTag name={name} /> {department}
      </p>
      {children}
    </article>
  )
}
