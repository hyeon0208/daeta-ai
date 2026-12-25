import { act, renderHook } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { useLatest } from './useLatest'

const router = vi.hoisted(() => ({ refresh: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))

const read = vi.fn<(address: string, init: RequestInit) => Promise<Response>>()
const works = (data: string) => read.mockImplementation(async () => Response.json({ data, now: 1_000 }))
const breaks = () => read.mockRejectedValue(new TypeError('Failed to fetch'))
const after = (seconds: number) => act(() => vi.advanceTimersByTimeAsync(seconds * 1_000))

function page(state: 'visible' | 'hidden') {
  vi.spyOn(document, 'visibilityState', 'get').mockReturnValue(state)
  return act(async () => {
    document.dispatchEvent(new Event('visibilitychange'))
    await vi.advanceTimersByTimeAsync(0)
  })
}

async function start() {
  const hook = renderHook(() => useLatest('/b/code/latest', { data: 'first', now: 0 }))
  await after(0)
  return hook.result
}

beforeEach(() => {
  vi.resetAllMocks()
  vi.useFakeTimers()
  vi.stubGlobal('fetch', read)
  works('second')
})

afterEach(() => {
  vi.useRealTimers()
  vi.restoreAllMocks()
  vi.unstubAllGlobals()
})

describe('useLatest', () => {
  it('reads at once and then every five seconds while the page is visible', async () => {
    const screen = await start()
    expect(screen.current).toMatchObject({ data: 'second', now: 1_000, offline: false })
    expect(read).toHaveBeenCalledTimes(1)

    await after(4.9)
    expect(read).toHaveBeenCalledTimes(1)
    await after(0.1)
    expect(read).toHaveBeenCalledTimes(2)
    await after(10)
    expect(read).toHaveBeenCalledTimes(4)
  })

  it('does not read while the page is hidden, and reads at once when it is back', async () => {
    const screen = await start()

    await page('hidden')
    await after(60)
    expect(read).toHaveBeenCalledTimes(1)

    works('third')
    await page('visible')
    expect(read).toHaveBeenCalledTimes(2)
    expect(screen.current.data).toBe('third')
  })

  it('keeps what it had and slows down while reading fails, then goes back to five seconds', async () => {
    const screen = await start()
    breaks()
    await after(5)
    expect(screen.current).toMatchObject({ data: 'second', offline: true })

    for (const [calls, wait] of [[2, 10], [3, 20], [4, 40], [5, 40]]) {
      expect(read).toHaveBeenCalledTimes(calls)
      await after(wait - 0.1)
      expect(read).toHaveBeenCalledTimes(calls)
      if (calls === 5) works('back')
      await after(0.1)
    }

    expect(screen.current).toMatchObject({ data: 'back', offline: false })
    await after(5)
    expect(read).toHaveBeenCalledTimes(7)
  })

  it('reads at once when the phone is online again', async () => {
    const screen = await start()
    breaks()
    await after(5)
    works('back')

    await act(async () => {
      window.dispatchEvent(new Event('online'))
      await vi.advanceTimersByTimeAsync(0)
    })

    expect(screen.current).toMatchObject({ data: 'back', offline: false })
  })

  it.each([
    ['an answer that says the server is down', () => read.mockImplementation(async () => Response.json({ code: 'UNREACHABLE' }, { status: 503 }))],
    ['a page that is not ours', () => read.mockImplementation(async () => new Response('<html>'))],
    ['no answer for ten seconds', () => read.mockImplementation((_address, { signal }) => new Promise((_resolve, reject) => signal?.addEventListener('abort', () => reject(signal.reason))))],
  ])('counts %s as a broken connection', async (_what, fail) => {
    const screen = await start()
    fail()

    await after(15)

    expect(screen.current).toMatchObject({ data: 'second', offline: true })
    expect(router.refresh).not.toHaveBeenCalled()
  })

  it('never has two reads on the way', async () => {
    const running: AbortSignal[] = []
    read.mockImplementation((_address, { signal }) => {
      running.push(signal!)
      return new Promise(() => {})
    })
    const screen = await start()

    act(() => screen.current.readNow())
    await page('visible')

    expect(running.map((signal) => signal.aborted)).toEqual([true, true, false])
  })

  it('drops a read that left before what I did, and reads five seconds later', async () => {
    let arrive: (response: Response) => void = () => {}
    const screen = await start()
    read.mockReturnValueOnce(new Promise((resolve) => (arrive = resolve)))
    await after(5)

    act(() => screen.current.show('mine'))
    await act(async () => arrive(Response.json({ data: 'older', now: 500 })))
    expect(screen.current).toMatchObject({ data: 'mine', now: 1_000 })

    await after(4.9)
    expect(screen.current.data).toBe('mine')
    await after(0.1)
    expect(screen.current.data).toBe('second')
  })

  it.each([401, 404])('stops and opens the page anew when the answer is %i', async (status) => {
    await start()
    read.mockImplementation(async () => Response.json({ code: 'GONE' }, { status }))

    await after(5)
    await after(60)

    expect(router.refresh).toHaveBeenCalledTimes(1)
    expect(read).toHaveBeenCalledTimes(2)
  })

  it('stops when the screen is left', async () => {
    const { unmount } = renderHook(() => useLatest('/b/code/latest', { data: 'first', now: 0 }))
    unmount()

    await after(60)

    expect(read).toHaveBeenCalledTimes(1)
  })
})
