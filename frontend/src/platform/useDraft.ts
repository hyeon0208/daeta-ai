'use client'

import { useEffect, useSyncExternalStore, type RefObject } from 'react'

// Text the browser would not store: some block storage, some have no room for it.
const unstored = new Map<string, string>()
const listeners = new Set<() => void>()

function listen(changed: () => void) {
  listeners.add(changed)
  return () => {
    listeners.delete(changed)
  }
}

function loadDraft(key: string): string {
  try {
    return unstored.get(key) ?? sessionStorage.getItem(key) ?? ''
  } catch {
    return ''
  }
}

/** Keeps the text in this tab until it is saved as empty. */
export function saveDraft(key: string, text: string) {
  unstored.delete(key)
  try {
    if (text) sessionStorage.setItem(key, text)
    else sessionStorage.removeItem(key)
  } catch {
    unstored.set(key, text)
  }
  listeners.forEach((changed) => changed())
}

/** What a person is writing, still there when an in-app browser loads the page again. */
export function useDraft(key: string, field?: RefObject<HTMLTextAreaElement | null>): string {
  const text = useSyncExternalStore(listen, () => loadDraft(key), () => '')

  useEffect(() => {
    // Text typed before the page became interactive is only in the field.
    const typed = field?.current?.value
    if (typed && !loadDraft(key)) saveDraft(key, typed)
  }, [key, field])

  return text
}
