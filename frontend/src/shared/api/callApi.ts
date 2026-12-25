import { unstable_rethrow } from 'next/navigation'
import 'server-only'
import { UNREACHABLE, type ApiResult } from './apiResult'
import { baseUrl } from './client'

// The first call after a quiet while waits for the server and its database to wake up.
const LONGEST_WAIT_MS = 25_000
const TRACE_ID = /^[\w-]{1,64}$/

/** `path` starts after `/api/v1`. */
export async function callApi<T>(
  method: 'GET' | 'POST',
  path: string,
  { token, body }: { token?: string; body?: unknown } = {},
): Promise<ApiResult<T>> {
  let response: Response
  try {
    response = await fetch(`${baseUrl().replace(/\/$/, '')}/api/v1${path}`, {
      method,
      headers: {
        ...(token && { authorization: `Bearer ${token}` }),
        ...(body !== undefined && { 'content-type': 'application/json' }),
      },
      body: JSON.stringify(body),
      signal: AbortSignal.timeout(LONGEST_WAIT_MS),
    })
  } catch (error) {
    // Next.js stops a call it began while drawing ahead. That is not a failure of the API.
    unstable_rethrow(error)
    return failed(`reason=${(error as Error).name}`)
  }

  const answer = await response.json().catch(() => null)
  if (response.ok && answer) return { ok: true, value: answer }
  if (response.status >= 400 && response.status < 500 && answer?.code) return { ok: false, code: answer.code }
  const traceId = String(answer?.traceId ?? '')
  return failed(`status=${response.status}${TRACE_ID.test(traceId) ? ` traceId=${traceId}` : ''}`)
}

// The address and the body hold the invite code and what people wrote, so neither is logged.
function failed(cause: string): ApiResult<never> {
  console.error(`event=api_failed ${cause}`)
  return { ok: false, code: UNREACHABLE }
}
