import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { callApi } from './callApi'

const api = vi.fn<(address: string, init: RequestInit) => Promise<Response>>()

beforeEach(() => {
  api.mockReset().mockResolvedValue(Response.json({}))
  vi.stubGlobal('fetch', api)
})

afterEach(() => {
  vi.unstubAllEnvs()
  vi.unstubAllGlobals()
  vi.restoreAllMocks()
})

describe('a server that was asleep', () => {
  it('gets twenty-five seconds to wake up', async () => {
    const limit = vi.spyOn(AbortSignal, 'timeout')

    await callApi('GET', '/novels')

    expect(limit).toHaveBeenCalledWith(25_000)
  })

  it('is called at the right address when the address given ends in a slash', async () => {
    vi.stubEnv('API_BASE_URL', 'http://api.test/')

    await callApi('GET', '/novels')

    expect(api.mock.calls[0][0]).toBe('http://api.test/api/v1/novels')
  })
})
