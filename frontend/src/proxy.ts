import { NextResponse, type NextRequest } from 'next/server'
import { WRITER_COOKIE, writerCookie } from './platform/writerCookie'

/**
 * Someone who only comes back to see the shelf stays a writer too. A page cannot set a cookie while it is drawn,
 * so it is done here.
 */
export function proxy(request: NextRequest) {
  const response = NextResponse.next()
  const token = request.cookies.get(WRITER_COOKIE)?.value
  if (token) response.cookies.set(writerCookie(token))
  return response
}

export const config = { matcher: '/shelf' }
