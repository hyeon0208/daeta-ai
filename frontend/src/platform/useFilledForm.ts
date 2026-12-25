'use client'

import { useEffect, useRef, useState } from 'react'

/**
 * Whether the browser finds every field of a form filled in. The fields keep their own values: what is typed before the
 * page becomes interactive would never reach React state.
 */
export function useFilledForm() {
  const form = useRef<HTMLFormElement>(null)
  const [filled, setFilled] = useState(false)
  const check = () => setFilled(form.current?.checkValidity() ?? false)
  useEffect(check, [])
  return { form, filled, check }
}
