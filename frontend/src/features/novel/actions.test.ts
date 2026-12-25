import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { addSentenceAction, skipTurnAction, takeTurnAction } from './actions'
import { TURN_ID, turnExample } from './examples'

const jar = vi.hoisted(() => ({ get: vi.fn(), set: vi.fn() }))
vi.mock('next/headers', () => ({ cookies: async () => jar }))

const TOKEN = 'token-only-the-server-knows'
const NEW_TOKEN = 'new-token-only-the-server-knows'
const api = vi.fn<(address: string, init: RequestInit) => Promise<Response>>()
const answer = (status: number, body: object) => api.mockImplementationOnce(async () => Response.json(body, { status }))
const refuse = (status: number, code: string) => answer(status, { code, message: '', traceId: 't' })
const calls = () =>
  api.mock.calls.map(([address, init]) => [address.replace('http://api.test/api/v1', ''), new Headers(init.headers).get('authorization')])

const kept = (value: string) => ({
  name: 'novel_writer',
  value,
  path: '/',
  httpOnly: true,
  sameSite: 'lax',
  secure: false,
  maxAge: 60 * 60 * 24 * 30,
})

beforeEach(() => {
  vi.resetAllMocks()
  vi.stubEnv('API_BASE_URL', 'http://api.test')
  vi.stubGlobal('fetch', api)
})

afterEach(() => {
  vi.unstubAllEnvs()
  vi.unstubAllGlobals()
})

describe('taking a turn', () => {
  it('makes a writer of someone new, keeps the token in an HttpOnly cookie and does not return it', async () => {
    answer(201, { writerToken: NEW_TOKEN })
    answer(200, turnExample())

    const result = await takeTurnAction()

    expect(calls()).toEqual([['/writers', null], ['/turns', `Bearer ${NEW_TOKEN}`]])
    expect(jar.set).toHaveBeenLastCalledWith(kept(NEW_TOKEN))
    expect(result).toEqual({ ok: true, value: { data: turnExample(), now: expect.any(Number) } })
    expect(JSON.stringify(result)).not.toContain(NEW_TOKEN)
  })

  it('stays the same writer and keeps the cookie for another 30 days', async () => {
    jar.get.mockReturnValue({ value: TOKEN })
    answer(200, turnExample())

    await takeTurnAction()

    expect(calls()).toEqual([['/turns', `Bearer ${TOKEN}`]])
    expect(jar.set.mock.calls).toEqual([[kept(TOKEN)]])
  })

  it('becomes a new writer once when the server does not know the token', async () => {
    jar.get.mockReturnValue({ value: TOKEN })
    refuse(401, 'WRITER_REQUIRED')
    answer(201, { writerToken: NEW_TOKEN })
    refuse(401, 'WRITER_REQUIRED')

    await expect(takeTurnAction()).resolves.toEqual({ ok: false, code: 'WRITER_REQUIRED' })
    expect(calls().map(([path]) => path)).toEqual(['/turns', '/writers', '/turns'])
  })

  it('sends the cookie over https only once it is deployed', async () => {
    vi.stubEnv('NODE_ENV', 'production')
    jar.get.mockReturnValue({ value: TOKEN })
    answer(200, turnExample())

    await takeTurnAction()

    expect(jar.set).toHaveBeenCalledWith({ ...kept(TOKEN), secure: true })
  })
})

describe('writing and skipping', () => {
  it('sends the sentence with the token in the Authorization header only', async () => {
    jar.get.mockReturnValue({ value: TOKEN })
    answer(200, { filledLength: 207, finishedNovelId: null })

    const result = await addSentenceAction(TURN_ID, '한 문장을 썼다.')

    expect(result).toEqual({ ok: true, value: { filledLength: 207, finishedNovelId: null } })
    expect(calls()).toEqual([[`/turns/${TURN_ID}/sentence`, `Bearer ${TOKEN}`]])
    expect(JSON.parse(String(api.mock.calls[0][1].body))).toEqual({ text: '한 문장을 썼다.' })
    // Setting a cookie makes Next.js draw the page again, which takes away the screen after the sentence.
    expect(jar.set).not.toHaveBeenCalled()
  })

  it.each([
    ['skip', () => skipTurnAction(TURN_ID)],
    ['write', () => addSentenceAction(TURN_ID, '한 문장을 썼다.')],
  ])('does not make a new writer to %s', async (_what, call) => {
    await expect(call()).resolves.toEqual({ ok: false, code: 'WRITER_REQUIRED' })
    expect(api).not.toHaveBeenCalled()
  })

  it.each(['../writers', '', 'a/b', '1'])('does not call the API with the odd turn "%s"', async (turnId) => {
    jar.get.mockReturnValue({ value: TOKEN })

    await expect(skipTurnAction(turnId)).resolves.toEqual({ ok: false, code: 'TURN_ENDED' })
    await expect(addSentenceAction(turnId, '한 문장을 썼다.')).resolves.toEqual({ ok: false, code: 'TURN_ENDED' })
    expect(api).not.toHaveBeenCalled()
  })
})
