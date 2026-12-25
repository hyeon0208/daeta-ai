// Runs the built screen server against a stand-in for the API and looks at everything that leaves it.
// A leaked member token or nickname cannot be taken back, and unit tests see neither the HTML nor the log.
import assert from 'node:assert/strict'
import { spawn, type ChildProcess } from 'node:child_process'
import { globSync, readFileSync } from 'node:fs'
import { createServer, type Server } from 'node:http'
import type { AddressInfo } from 'node:net'
import { after, before, it } from 'node:test'
import type { components } from './src/shared/api/schema'

type Schemas = components['schemas']

const contract = JSON.parse(readFileSync('../product/features/first-round/api-contract.json', 'utf8'))
const examples: Record<string, { value: Schemas['QuestionResponse'] }> =
  contract.paths['/api/v1/branches/{inviteCode}/questions/{questionId}'].get.responses['200'].content['application/json']
    .examples

const INVITE_CODE = 'friendsBranch000000001'
const SUBSTITUTE = 'token-of-the-substitute'
const FRIEND = 'token-of-a-friend'
// The nickname in the contract is also the example in the empty form.
const askerNickname = '비밀서연'
const asSubstitute = { ...examples.answeringSubstitute.value, askerNickname }
const asFriend = { ...examples.answeringOther.value, askerNickname }
const BRANCH = `/b/${INVITE_CODE}`
const QUESTION = `${BRANCH}/q/${asFriend.questionId}`
const UNREADABLE = `${BRANCH}/q/%E0%A4%A`

const branch: Schemas['BranchResponse'] = {
  branchName: '수요일 야식방',
  myMemberId: '00000000-0000-4000-8000-000000000002',
  members: [
    { memberId: '00000000-0000-4000-8000-000000000001', nickname: '비밀민지', owner: true, score: 0 },
    { memberId: '00000000-0000-4000-8000-000000000002', nickname: '비밀준호', owner: false, score: 0 },
  ],
  membersNeeded: 2,
  canAsk: false,
  questions: [],
}

const tokens = [SUBSTITUTE, FRIEND]
const written = ['비밀민지', '비밀준호', askerNickname, asFriend.text, '비밀 새 이름']

let apiFails = false
const api = createServer((request, response) => {
  const [status, body] = answer(`${request.method} ${request.url}`, request.headers.authorization)
  response.writeHead(status, { 'content-type': 'application/json' }).end(JSON.stringify(body))
})

function answer(call: string, authorization?: string): [number, object] {
  const root = `/api/v1/branches`
  const token = authorization?.replace('Bearer ', '') ?? ''
  if (apiFails) return [500, { code: 'INTERNAL_ERROR', message: asFriend.text, traceId: 'trace-1' }]
  if (call === `POST ${root}` || call === `POST ${root}/${INVITE_CODE}/members`) {
    return [201, { inviteCode: INVITE_CODE, memberId: branch.myMemberId, memberToken: FRIEND }]
  }
  if (call === `GET ${root}/${INVITE_CODE}/invitation`) {
    return [200, { branchName: branch.branchName, memberCount: 2, full: false }]
  }
  if (!tokens.includes(token)) return [401, { code: 'MEMBER_REQUIRED', message: '', traceId: 'trace-2' }]
  if (call === `GET ${root}/${INVITE_CODE}`) return [200, branch]
  return [200, token === SUBSTITUTE ? asSubstitute : asFriend]
}

const listen = (server: Server) =>
  new Promise<number>((resolve) => server.listen(0, '127.0.0.1', () => resolve((server.address() as AddressInfo).port)))

let screens: ChildProcess
let origin = ''
let log = ''
const seen: { path: string; headers: string; cookies: string[]; body: string }[] = []

async function open(path: string, init: RequestInit & { member?: string } = {}) {
  const headers = new Headers(init.headers)
  if (init.member) headers.set('cookie', `daeta_member=${init.member}`)
  const response = await fetch(origin + path, { ...init, headers })
  const cookies = response.headers.getSetCookie()
  const body = await response.text()
  const others = [...response.headers].filter(([name]) => name !== 'set-cookie')
  seen.push({ path, headers: JSON.stringify(others), cookies, body })
  return { status: response.status, headers: response.headers, cookies, body }
}

const actions: Record<string, { exportedName: string }> = JSON.parse(
  readFileSync('.next/server/server-reference-manifest.json', 'utf8'),
).node

function act(path: string, name: string, args: unknown[], from = origin) {
  const id = Object.keys(actions).find((key) => actions[key].exportedName === name)
  assert.ok(id, `the build has no action ${name}`)
  return open(path, {
    method: 'POST',
    headers: { 'next-action': id, origin: from, 'content-type': 'text/plain;charset=UTF-8' },
    body: JSON.stringify(args),
  })
}

before(async () => {
  const apiPort = await listen(api)
  // Next.js cannot say which port it got, so a free one is found first.
  const probe = createServer()
  const port = await listen(probe)
  await new Promise((resolve) => probe.close(resolve))
  origin = `http://127.0.0.1:${port}`
  screens = spawn(process.execPath, ['node_modules/next/dist/bin/next', 'start', '-H', '127.0.0.1', '-p', `${port}`], {
    env: { ...process.env, NODE_ENV: 'production', API_BASE_URL: `http://127.0.0.1:${apiPort}` },
  })
  screens.stdout?.on('data', (chunk) => (log += chunk))
  screens.stderr?.on('data', (chunk) => (log += chunk))
  for (let tries = 0; !log.includes('Ready'); tries += 1) {
    assert.ok(tries < 300 && screens.exitCode === null, `the screen server did not start:\n${log}`)
    await new Promise((resolve) => setTimeout(resolve, 100))
  }
})

after(() => {
  screens?.kill()
  api.close()
})

const kept = `daeta_member=${FRIEND}; Path=${BRANCH}; Expires=<date>; Max-Age=2592000; Secure; HttpOnly; SameSite=lax`
const withoutDate = (cookies: string[]) => cookies.map((cookie) => cookie.replace(/Expires=[^;]+/, 'Expires=<date>'))

it('keeps the member token in the cookie of the branch when it is opened or joined', async () => {
  const opened = await act('/', 'openBranchAction', [{ branchName: '새 지점', nickname: '비밀 새 이름', ageConfirmed: true }])
  assert.equal(opened.status, 200)
  assert.deepEqual(withoutDate(opened.cookies), [kept])

  const joined = await act(QUESTION, 'joinBranchAction', [INVITE_CODE, { nickname: '비밀 새 이름', ageConfirmed: true }])
  assert.deepEqual(withoutDate(joined.cookies), [kept])
  assert.ok(joined.body.includes(asFriend.text), 'the question that was opened comes back with the answer')
})

it('keeps a member for another 30 days with each read, and lets nothing store the answer', async () => {
  for (const path of [BRANCH, QUESTION]) {
    const read = await open(`${path}/latest`, { member: FRIEND })
    assert.equal(read.status, 200)
    assert.deepEqual(withoutDate(read.cookies), [kept])
    assert.equal(read.headers.get('cache-control'), 'no-store')

    const page = await open(path, { member: FRIEND })
    assert.equal(page.status, 200)
    assert.match(page.headers.get('cache-control') ?? '', /no-store/)
  }
})

it('gives nobody else what only the substitute gets, whoever asks first', async () => {
  for (const path of [QUESTION, `${QUESTION}/latest`]) {
    const mine = await open(path, { member: SUBSTITUTE })
    const friends = await open(path, { member: FRIEND })
    const again = await open(path, { member: SUBSTITUTE })

    for (const { body } of [mine, again]) assert.ok(body.includes(String(asSubstitute.answerDueAt)))
    assert.ok(friends.body.includes(asFriend.text))
    assert.ok(!friends.body.includes(String(asSubstitute.answerDueAt)))
    assert.doesNotMatch(friends.body, /\\?"writing\\?":true/)
  }
})

it('shows someone who is not a member the name of the branch and nothing that was written in it', async () => {
  for (const member of [undefined, 'token-of-a-stranger']) {
    for (const path of [BRANCH, QUESTION]) {
      const page = await open(path, { member })
      assert.ok(page.body.includes(branch.branchName))
      for (const text of written) assert.ok(!page.body.includes(text), `${path} shows ${text}`)

      const read = await open(`${path}/latest`, { member })
      assert.equal(read.status, 401)
      assert.deepEqual(read.cookies, [])
      assert.equal(read.body, '{"code":"MEMBER_REQUIRED"}')
    }
  }
})

it('says nothing about the branch when the API fails, and writes one line about it', async () => {
  apiFails = true
  const before = log.length
  const read = await open(`${QUESTION}/latest`, { member: FRIEND })
  const page = await open(QUESTION, { member: FRIEND })
  apiFails = false

  assert.equal(read.status, 503)
  assert.deepEqual(read.cookies, [])
  for (const text of written) assert.ok(!(read.body + page.body).includes(text))
  assert.equal(log.slice(before).split('event=api_failed status=500 traceId=trace-1').length, 3)
})

it('survives odd requests', async () => {
  for (const path of [
    `/b/${INVITE_CODE}%2F..%2F..%2Fhealth`,
    UNREADABLE,
    `/b/${INVITE_CODE}/q/1`,
    `/b/${INVITE_CODE}/q/1/latest`,
    `/b/${INVITE_CODE}/nothing`,
  ]) {
    await open(path, { member: FRIEND })
  }
  await act(BRANCH, 'joinBranchAction', [INVITE_CODE, { nickname: '비밀 새 이름' }], 'https://other.example')
  await act(BRANCH, 'joinBranchAction', [{ odd: '비밀 새 이름' }, null])
  await open(BRANCH, { method: 'POST', body: '["비밀 새 이름"', headers: { 'next-action': 'f'.repeat(42), origin } })
})

// The last two look at everything the tests above brought about.
it('never sent the member token anywhere but in Set-Cookie, nor the address of a branch to another site', () => {
  assert.equal(seen.length, 30)
  for (const { path, headers, body } of seen) {
    for (const token of tokens) assert.ok(!(headers + body).includes(token), `${path} holds the token`)
    // Next.js itself refuses an address it cannot decode with these words, before any header of ours.
    if (path === UNREADABLE && body === 'Internal Server Error') continue
    assert.ok(headers.includes('["referrer-policy","no-referrer"]'), `${path} has no Referrer-Policy`)
  }
  for (const file of globSync('.next/static/**/*.js')) {
    assert.doesNotMatch(readFileSync(file, 'utf8'), /daeta_member|API_BASE_URL|Bearer /, `${file} holds code of the server`)
  }
})

it('wrote a failure only when the API failed, and no token, invite code, nickname or text', () => {
  assert.equal(log.split('event=api_failed').length - 1, 2)
  for (const text of [...tokens, ...written, INVITE_CODE, asFriend.questionId]) {
    assert.ok(!log.includes(text), `the log holds ${text}`)
  }
})
