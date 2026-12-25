import { readFileSync } from 'node:fs'
import { matchesGlob } from 'node:path'
import { describe, expect, it } from 'vitest'

const vercel = JSON.parse(readFileSync('../vercel.json', 'utf8'))

describe('vercel.json', () => {
  it('opens only the screens to the internet', () => {
    expect(vercel.rewrites).toEqual([{ source: '/(.*)', destination: { service: 'frontend' } }])
    expect(vercel.routes).toBeUndefined()
  })

  it('lets the screens call the API, close to the database', () => {
    expect(vercel.services).toEqual({
      frontend: {
        root: 'frontend/',
        framework: 'nextjs',
        bindings: [{ type: 'service', service: 'backend', format: 'url', env: 'API_BASE_URL' }],
      },
      backend: { root: 'backend/', runtime: 'container', entrypoint: 'Dockerfile' },
    })
    expect(vercel.regions).toEqual(['sin1'])
  })

  it.each([
    ['main', true],
    ['dev', false],
    ['feat/x', false],
    ['feat/T-010-public-deploy/again', false],
  ])('deploys the branch %s: %s', (branch, deployed) => {
    const rules = Object.entries<boolean>(vercel.git.deploymentEnabled).filter(([pattern]) => matchesGlob(branch, pattern))

    // Vercel deploys a branch that no rule names, and one that any matching rule allows.
    expect(rules.length === 0 || rules.some(([, allowed]) => allowed)).toBe(deployed)
  })

  it('sends the addresses of the earlier game to the first page', () => {
    expect(vercel.redirects).toEqual([{ source: '/b/:path*', destination: '/', permanent: false }])
  })
})
