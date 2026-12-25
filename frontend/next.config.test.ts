import { describe, expect, it } from 'vitest'
import nextConfig from './next.config'

describe('next.config', () => {
  it('tells no other site which branch a person came from', async () => {
    await expect(nextConfig.headers?.()).resolves.toEqual([
      { source: '/:path*', headers: [{ key: 'Referrer-Policy', value: 'no-referrer' }] },
    ])
  })

  it('keeps addresses and what people send out of the log of the development server', () => {
    expect(nextConfig.logging).toEqual({ incomingRequests: false, serverFunctions: false })
  })
})
