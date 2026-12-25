import 'server-only'
import { cookies } from 'next/headers'
import type { ApiResult } from '../shared/api/apiResult'
import { callApi } from '../shared/api/callApi'
import type { components } from '../shared/api/schema'
import { WRITER_COOKIE, writerCookie } from './writerCookie'

const NOT_A_WRITER = { ok: false, code: 'WRITER_REQUIRED' } as const

const writerToken = async () => (await cookies()).get(WRITER_COOKIE)?.value

async function keepWriter(token: string): Promise<void> {
  ;(await cookies()).set(writerCookie(token))
}

/** Reads as the writer this browser is. Reading makes nobody a writer. */
export async function readAsWriter<T>(path: string): Promise<ApiResult<T>> {
  const token = await writerToken()
  return token ? callApi<T>('GET', path, { token }) : NOT_A_WRITER
}

/** Reads what everyone may see. The API marks what this browser wrote. */
export async function readAsAnyone<T>(path: string): Promise<ApiResult<T>> {
  return callApi<T>('GET', path, { token: await writerToken() })
}

/**
 * Changes something as the writer this browser is. Leaves the cookie alone: when an action sets one, Next.js draws the
 * page again, and the screen that says the sentence was added would be gone at once.
 */
export async function sendAsWriter<T>(path: string, body?: unknown): Promise<ApiResult<T>> {
  const token = await writerToken()
  return token ? callApi<T>('POST', path, { token, body }) : NOT_A_WRITER
}

/** The same, but someone the API does not know becomes a new writer first. The writer stays one for another 30 days. */
export async function sendAsNewWriter<T>(path: string): Promise<ApiResult<T>> {
  const token = await writerToken()
  if (token) {
    const known = await callApi<T>('POST', path, { token })
    if (known.ok) await keepWriter(token)
    if (known.ok || known.code !== NOT_A_WRITER.code) return known
  }

  const writer = await callApi<components['schemas']['WriterResponse']>('POST', '/writers')
  if (!writer.ok) return writer
  await keepWriter(writer.value.writerToken)
  return callApi<T>('POST', path, { token: writer.value.writerToken })
}
