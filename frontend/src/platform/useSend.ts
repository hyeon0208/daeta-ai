'use client'

import { useState } from 'react'
import { UNREACHABLE, type ApiResult } from '../shared/api/apiResult'

/**
 * Sends one thing and keeps why it was refused.
 * Not an async transition: React holds back every other transition until one ends, so a request stuck on a bad
 * connection would also stop the links of the page.
 */
export function useSend() {
  const [sending, setSending] = useState(false)
  const [refusal, setRefusal] = useState<string | null>(null)

  async function send<T>(action: () => Promise<ApiResult<T>>, onDone?: (value: T) => void, onRefused?: (code: string) => void) {
    setSending(true)
    setRefusal(null)
    const result = await action().catch(() => ({ ok: false, code: UNREACHABLE }) as const)
    setSending(false)
    if (result.ok) {
      onDone?.(result.value)
    } else {
      setRefusal(result.code)
      onRefused?.(result.code)
    }
  }

  return { sending, refusal, send, forget: () => setRefusal(null) }
}
