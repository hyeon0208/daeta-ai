import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { branchExample, INVITE_CODE, QUESTION_ID, questionExample } from '../test/examples'
import { GET as readBranch } from './b/[inviteCode]/latest/route'
import { GET as readQuestion } from './b/[inviteCode]/q/[questionId]/latest/route'

const jar = vi.hoisted(() => ({ get: vi.fn(), set: vi.fn() }))
vi.mock('next/headers', () => ({ cookies: async () => jar }))

const TOKEN = 'token-only-the-server-knows'
const api = vi.fn<(address: string, init: RequestInit) => Promise<Response>>()
const request = new Request('http://localhost:3000/')

const branch = (inviteCode = INVITE_CODE) => readBranch(request, { params: Promise.resolve({ inviteCode }) })
const question = (questionId = QUESTION_ID, inviteCode = INVITE_CODE) =>
  readQuestion(request, { params: Promise.resolve({ inviteCode, questionId }) })

beforeEach(() => {
  vi.resetAllMocks()
  vi.spyOn(console, 'error').mockImplementation(() => {})
  vi.stubEnv('API_BASE_URL', 'http://api.test')
  vi.stubGlobal('fetch', api)
  jar.get.mockReturnValue({ value: TOKEN })
})

afterEach(() => {
  vi.unstubAllEnvs()
  vi.unstubAllGlobals()
})

describe.each([
  ['branch', () => branch(), branchExample(), `/api/v1/branches/${INVITE_CODE}`],
  ['question', () => question(), questionExample('waiting'), `/api/v1/branches/${INVITE_CODE}/questions/${QUESTION_ID}`],
])('reading the %s again', (_what, read, data, path) => {
  it('answers with the data and the time, and keeps nothing on the way', async () => {
    api.mockResolvedValue(Response.json(data))
    const before = Date.now()

    const response = await read()
    const text = await response.text()

    expect(response.status).toBe(200)
    expect(response.headers.get('cache-control')).toBe('no-store')
    expect(JSON.parse(text).data).toEqual(data)
    expect(JSON.parse(text).now).toBeGreaterThanOrEqual(before)
    expect(text).not.toContain(TOKEN)
    expect(api.mock.calls[0][0]).toBe(`http://api.test${path}`)
    expect(new Headers(api.mock.calls[0][1].headers).get('authorization')).toBe(`Bearer ${TOKEN}`)
  })

  it('keeps the member for another 30 days', async () => {
    api.mockResolvedValue(Response.json(data))

    await read()

    expect(jar.set.mock.calls).toEqual([
      [
        {
          name: 'daeta_member',
          value: TOKEN,
          path: `/b/${INVITE_CODE}`,
          httpOnly: true,
          sameSite: 'lax',
          secure: false,
          maxAge: 60 * 60 * 24 * 30,
        },
      ],
    ])
  })

  it.each([
    [401, 'MEMBER_REQUIRED', 401],
    [404, 'QUESTION_NOT_FOUND', 404],
    [404, 'BRANCH_NOT_FOUND', 404],
    [429, 'TOO_MANY_REQUESTS', 503],
    [500, 'INTERNAL_ERROR', 503],
  ])('leaves the cookie alone when the API answers %i %s', async (status, code, answered) => {
    api.mockResolvedValue(Response.json({ code, message: '', traceId: 't' }, { status }))

    const response = await read()

    expect(response.status).toBe(answered)
    expect(response.headers.get('cache-control')).toBe('no-store')
    expect(jar.set).not.toHaveBeenCalled()
  })

  it('does not ask the API for someone without a member token', async () => {
    jar.get.mockReturnValue(undefined)

    expect((await read()).status).toBe(401)
    expect(api).not.toHaveBeenCalled()
  })
})

describe('an address of the wrong shape', () => {
  it.each([
    ['invite code', () => branch('../../health')],
    ['invite code of a question', () => question(QUESTION_ID, 'code/x')],
    ['question id', () => question('1')],
    ['question id with a path', () => question(`${QUESTION_ID}/../../..`)],
  ])('does not reach the API: %s', async (_what, read) => {
    const response = await read()

    expect(response.status).toBe(404)
    expect(api).not.toHaveBeenCalled()
    expect(jar.set).not.toHaveBeenCalled()
  })
})
