'use client'

import { useSyncExternalStore } from 'react'

// The same width as in book.module.css, where two leaves lie side by side.
const WIDE = '(min-width: 1000px)'
const query = () => window.matchMedia?.(WIDE)

function listen(changed: () => void) {
  const wide = query()
  wide?.addEventListener('change', changed)
  return () => wide?.removeEventListener('change', changed)
}

/** Whether both pages of an open book fit next to each other. */
export const useWideScreen = () => useSyncExternalStore(listen, () => query()?.matches ?? false, () => false)
