'use client'

import { useRouter } from 'next/navigation'
import { useEffect, useRef, useState } from 'react'

/** Something read from the server and the time of the server when it was read. */
export type Latest<T> = { data: T; now: number }

const EVERY_MS = 5_000
const SLOWEST_MS = 40_000
const LONGEST_WAIT_MS = 10_000

/** Keeps a screen in step with what others do by reading `address` again and again while the page is visible. */
export function useLatest<T>(address: string, first: Latest<T>) {
  const router = useRouter()
  const [latest, setLatest] = useState(first)
  const [offline, setOffline] = useState(false)
  const reading = useRef<{ now: () => void; later: () => void } | null>(null)

  useEffect(() => {
    let onTheWay: AbortController | null = null
    let timer: ReturnType<typeof setTimeout>
    let pause = EVERY_MS

    function stop() {
      clearTimeout(timer)
      onTheWay?.abort()
      onTheWay = null
    }

    async function read() {
      stop()
      const mine = new AbortController()
      onTheWay = mine
      const giveUp = setTimeout(() => mine.abort(), LONGEST_WAIT_MS)
      let status = 0
      let next: Latest<T> | null = null
      try {
        const response = await fetch(address, { signal: mine.signal })
        status = response.status
        if (response.ok) next = await response.json()
      } catch {
        // Offline, too slow or not an answer of ours. The next read tries again.
      }
      clearTimeout(giveUp)
      // Something newer happened while this read was on the way.
      if (onTheWay !== mine) return
      onTheWay = null

      if (status === 401 || status === 404) {
        router.refresh()
        return
      }
      if (next) setLatest(next)
      setOffline(!next)
      pause = next ? EVERY_MS : Math.min(pause * 2, SLOWEST_MS)
      timer = setTimeout(read, pause)
    }

    function readIfVisible() {
      if (document.visibilityState === 'visible') void read()
      else stop()
    }

    reading.current = {
      now: readIfVisible,
      later() {
        stop()
        pause = EVERY_MS
        timer = setTimeout(readIfVisible, pause)
      },
    }
    readIfVisible()
    document.addEventListener('visibilitychange', readIfVisible)
    window.addEventListener('online', readIfVisible)
    return () => {
      stop()
      reading.current = null
      document.removeEventListener('visibilitychange', readIfVisible)
      window.removeEventListener('online', readIfVisible)
    }
  }, [address, router])

  return {
    ...latest,
    offline,
    /** Shows what my own action brought back. A read that left before it is dropped. */
    show(data: T) {
      reading.current?.later()
      setLatest(({ now }) => ({ data, now }))
      setOffline(false)
    },
    readNow() {
      reading.current?.now()
    },
  }
}
