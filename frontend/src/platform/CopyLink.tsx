'use client'

import { useRef, useState, useSyncExternalStore } from 'react'
import ui from '../shared/ui/screen.module.css'

const never = () => () => {}

/** A link to put in the group chat. `main`: copying it is what to do now. */
export function CopyLink({ label, path, main = false }: { label: string; path: string; main?: boolean }) {
  const field = useRef<HTMLInputElement>(null)
  const [copied, setCopied] = useState<boolean | null>(null)
  const origin = useSyncExternalStore(never, () => window.location.origin, () => '')
  const link = origin + path

  async function copy() {
    try {
      await navigator.clipboard.writeText(link)
      setCopied(true)
    } catch {
      // In-app browsers may have no clipboard or refuse it. The older way copies what is selected.
      field.current?.focus()
      field.current?.setSelectionRange(0, link.length)
      setCopied(document.execCommand('copy'))
    }
  }

  return (
    <>
      <input ref={field} className={ui.input} readOnly value={link} aria-label={label} />
      <button type="button" className={main ? ui.button : ui.plainButton} onClick={copy}>
        {label} 복사
      </button>
      <p role="status" className={ui.note}>
        {copied === true && '복사했어요. 단톡방에 붙여 넣어 주세요.'}
        {copied === false && '자동으로 복사하지 못했어요. 골라진 링크를 직접 복사해 주세요.'}
      </p>
    </>
  )
}
