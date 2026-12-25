import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { callApi } from './callApi'

const api = vi.fn<(address: string, init: RequestInit) => Promise<Response>>()
const log = vi.spyOn(console, 'error')
const secrets = { path: '/branches/friendsBranch000000001/questions', token: 'member-token', text: '비밀 질문', nickname: '민지' }
const call = () => callApi('POST', secrets.path, { token: secrets.token, body: { text: secrets.text, nickname: secrets.nickname } })

beforeEach(() => {
  api.mockReset()
  log.mockReset().mockImplementation(() => {})
  vi.stubEnv('API_BASE_URL', 'http://api.test')
  vi.stubGlobal('fetch', api)
})

afterEach(() => {
  vi.unstubAllEnvs()
  vi.unstubAllGlobals()
})

describe('callApi', () => {
  it('sends JSON and the member token, and returns what the API answers', async () => {
    api.mockResolvedValue(Response.json({ questionId: '1' }, { status: 201 }))

    await expect(call()).resolves.toEqual({ ok: true, value: { questionId: '1' } })

    const [address, init] = api.mock.calls[0]
    const headers = new Headers(init.headers)
    expect(address).toBe('http://api.test/api/v1/branches/friendsBranch000000001/questions')
    expect(init.method).toBe('POST')
    expect(headers.get('authorization')).toBe('Bearer member-token')
    expect(headers.get('content-type')).toBe('application/json')
    expect(JSON.parse(String(init.body))).toEqual({ text: '비밀 질문', nickname: '민지' })
  })

  it('sends no Authorization header for someone without a token', async () => {
    api.mockResolvedValue(Response.json({}))

    await callApi('GET', '/branches/friendsBranch000000001/invitation')

    expect(new Headers(api.mock.calls[0][1].headers).has('authorization')).toBe(false)
  })

  it('hands a refusal on without a log line, for the API has written one', async () => {
    api.mockResolvedValue(Response.json({ code: 'SEAT_TAKEN', message: '', traceId: 'trace-1' }, { status: 409 }))

    await expect(call()).resolves.toEqual({ ok: false, code: 'SEAT_TAKEN' })
    expect(log).not.toHaveBeenCalled()
  })

  it.each([
    ['is down', () => api.mockRejectedValue(new TypeError('fetch failed')), 'event=api_failed reason=TypeError'],
    ['is too slow', () => api.mockRejectedValue(new DOMException('timed out', 'TimeoutError')), 'event=api_failed reason=TimeoutError'],
    ['fails', () => api.mockResolvedValue(Response.json({ code: 'INTERNAL_ERROR', message: '', traceId: 'trace-1' }, { status: 500 })), 'event=api_failed status=500 traceId=trace-1'],
    ['is hidden behind a broken proxy', () => api.mockResolvedValue(new Response('<html>', { status: 502 })), 'event=api_failed status=502'],
    ['answers with half a result', () => api.mockResolvedValue(new Response('{"questionId":', { status: 200 })), 'event=api_failed status=200'],
    ['answers with a trace id that is not one', () => api.mockResolvedValue(Response.json({ traceId: '민지\n비밀 질문' }, { status: 503 })), 'event=api_failed status=503'],
  ])('writes one line without anything a person wrote when the API %s', async (_how, answer, line) => {
    answer()

    await expect(call()).resolves.toEqual({ ok: false, code: 'UNREACHABLE' })

    expect(log.mock.calls).toEqual([[line]])
  })

  it('waits twenty-five seconds at most', async () => {
    const limit = vi.spyOn(AbortSignal, 'timeout')
    api.mockResolvedValue(Response.json({}))

    await call()

    expect(limit).toHaveBeenCalledWith(25_000)
    expect(api.mock.calls[0][1].signal).toBe(limit.mock.results[0].value)
  })
})
