export type ApiResult<T> = { ok: true; value: T } | { ok: false; code: string }

/** No usable answer: whether anything happened at the other end is unknown. */
export const UNREACHABLE = 'UNREACHABLE'
