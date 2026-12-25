import 'server-only'
import { cookies } from 'next/headers'
import type { ApiResult } from '../shared/api/apiResult'
import { callApi } from '../shared/api/callApi'
import type { Latest } from './useLatest'

const COOKIE = 'daeta_member'
const THIRTY_DAYS = 60 * 60 * 24 * 30

const memberToken = async () => (await cookies()).get(COOKIE)?.value

/** Calls the API as the member this browser is in the branch the address belongs to. */
export async function callAsMember<T>(method: 'GET' | 'POST', path: string, body?: unknown): Promise<ApiResult<T>> {
  const token = await memberToken()
  return token ? callApi<T>(method, path, { token, body }) : { ok: false, code: 'MEMBER_REQUIRED' }
}

/** Reads what only members see, with the time of the server: the clock of a phone may be wrong. */
export async function readAsMember<T>(path: string): Promise<ApiResult<Latest<T>>> {
  const result = await callAsMember<T>('GET', path)
  return result.ok ? { ok: true, value: { data: result.value, now: Date.now() } } : result
}

export async function keepMember(inviteCode: string, token: string): Promise<void> {
  ;(await cookies()).set({
    name: COOKIE,
    value: token,
    path: `/b/${inviteCode}`,
    httpOnly: true,
    sameSite: 'lax',
    secure: process.env.NODE_ENV === 'production',
    maxAge: THIRTY_DAYS,
  })
}

const STATUS: Record<string, number> = {
  MEMBER_REQUIRED: 401,
  BRANCH_NOT_FOUND: 404,
  QUESTION_NOT_FOUND: 404,
  INVALID_REQUEST: 404,
  BAD_REQUEST: 404,
}

/** Answers a screen that reads itself again. A read the API allowed keeps the member for another 30 days. */
export async function answerLatest<T>(inviteCode: string, result: ApiResult<Latest<T>>): Promise<Response> {
  const headers = { 'cache-control': 'no-store' }
  if (!result.ok) return Response.json({ code: result.code }, { status: STATUS[result.code] ?? 503, headers })

  const token = await memberToken()
  if (token) await keepMember(inviteCode, token)
  return Response.json(result.value, { headers })
}
