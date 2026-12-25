import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { INVITE_CODE, memberId } from '../../test/examples'
import { askQuestionAction, joinBranchAction, openBranchAction } from './actions'

const jar = vi.hoisted(() => ({ get: vi.fn(), set: vi.fn() }))
vi.mock('next/headers', () => ({ cookies: async () => jar }))

const TOKEN = 'token-only-the-server-knows'
const api = vi.fn<(address: string, init: RequestInit) => Promise<Response>>()
const answer = (status: number, body: object) => api.mockImplementation(async () => Response.json(body, { status }))

const kept = {
  name: 'daeta_member',
  value: TOKEN,
  path: `/b/${INVITE_CODE}`,
  httpOnly: true,
  sameSite: 'lax',
  secure: false,
  maxAge: 60 * 60 * 24 * 30,
}

beforeEach(() => {
  vi.resetAllMocks()
  vi.stubEnv('API_BASE_URL', 'http://api.test')
  vi.stubGlobal('fetch', api)
})

afterEach(() => {
  vi.unstubAllEnvs()
  vi.unstubAllGlobals()
})

describe('opening and joining a branch', () => {
  const membership = { inviteCode: INVITE_CODE, memberId: memberId(1), memberToken: TOKEN }
  const open = () => openBranchAction({ branchName: '수요일 야식방', nickname: '민지', ageConfirmed: true })
  const join = (inviteCode = INVITE_CODE) => joinBranchAction(inviteCode, { nickname: '준호', ageConfirmed: true })

  it.each([
    ['openBranch', open, { inviteCode: INVITE_CODE }],
    ['joinBranch', join, null],
  ])('%s keeps the member token in the cookie of this branch and does not return it', async (_call, call, value) => {
    answer(201, membership)

    const result = await call()

    expect(jar.set.mock.calls).toEqual([[kept]])
    expect(result).toEqual({ ok: true, value })
  })

  it('sends the cookie over https only once it is deployed', async () => {
    vi.stubEnv('NODE_ENV', 'production')
    answer(201, membership)

    await join()

    expect(jar.set).toHaveBeenCalledWith({ ...kept, secure: true })
  })

  it('leaves the cookie alone when it is refused', async () => {
    answer(409, { code: 'NICKNAME_TAKEN', message: '', traceId: 't' })

    await expect(join()).resolves.toEqual({ ok: false, code: 'NICKNAME_TAKEN' })
    expect(jar.set).not.toHaveBeenCalled()
  })

  it.each(['../../health', 'code?x=1', 'code/questions', '', ' '])('does not call the API with the odd invite code "%s"', async (code) => {
    await expect(join(code)).resolves.toEqual({ ok: false, code: 'BRANCH_NOT_FOUND' })
    expect(api).not.toHaveBeenCalled()
    expect(jar.set).not.toHaveBeenCalled()
  })
})

describe('asking a question', () => {
  const question = { text: '주말에 뭐 하면 좋을까?', department: 'MEME', revealDelay: 'ONE_DAY' } as const

  it('sends the member token in the Authorization header only', async () => {
    jar.get.mockReturnValue({ value: TOKEN })
    answer(201, { questionId: memberId(9) })

    await expect(askQuestionAction(INVITE_CODE, question)).resolves.toEqual({ ok: true, value: { questionId: memberId(9) } })

    const [address, init] = api.mock.calls[0]
    expect(address).toBe(`http://api.test/api/v1/branches/${INVITE_CODE}/questions`)
    expect(new Headers(init.headers).get('authorization')).toBe(`Bearer ${TOKEN}`)
    expect(JSON.parse(String(init.body))).toEqual(question)
  })

  it('does not ask the API without a member token', async () => {
    await expect(askQuestionAction(INVITE_CODE, question)).resolves.toEqual({ ok: false, code: 'MEMBER_REQUIRED' })
    expect(api).not.toHaveBeenCalled()
  })
})
