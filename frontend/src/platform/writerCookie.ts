export const WRITER_COOKIE = 'novel_writer'

const THIRTY_DAYS = 60 * 60 * 24 * 30

/** The cookie that keeps a browser the same writer for another 30 days. */
export const writerCookie = (token: string) =>
  ({
    name: WRITER_COOKIE,
    value: token,
    path: '/',
    httpOnly: true,
    sameSite: 'lax',
    secure: process.env.NODE_ENV === 'production',
    maxAge: THIRTY_DAYS,
  }) as const
