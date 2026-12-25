'use client'

import { useEffect, useState } from 'react'

/** The time of the server, ticking every second from the moment `readAt` arrived. */
export function useServerNow(readAt: number): number {
  const [clock, setClock] = useState({ readAt, now: readAt })

  useEffect(() => {
    const arrived = Date.now()
    const timer = setInterval(() => setClock({ readAt, now: readAt + Date.now() - arrived }), 1_000)
    return () => clearInterval(timer)
  }, [readAt])

  return clock.readAt === readAt ? clock.now : readAt
}
