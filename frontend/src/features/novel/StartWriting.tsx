'use client'

import { useRouter } from 'next/navigation'
import { useSend } from '../../platform/useSend'
import { refusalText } from '../../shared/api/refusalText'
import book from '../../shared/ui/book.module.css'
import { takeTurnAction } from './actions'

/** Takes a turn and opens it. Only a press does that: a link preview or a crawler must not hold a novel. */
export function StartWriting({ label = '이어 쓰기', plain = false }: { label?: string; plain?: boolean }) {
  const router = useRouter()
  const { sending, refusal, send } = useSend()

  return (
    <>
      <button
        type="button"
        className={plain ? book.plainButton : book.button}
        disabled={sending}
        onClick={() => void send(takeTurnAction, () => router.push('/write'))}
      >
        {sending ? '소설을 찾는 중…' : label}
      </button>
      {refusal && (
        <p role="alert" className={book.message}>
          {refusalText(refusal)}
        </p>
      )}
    </>
  )
}
