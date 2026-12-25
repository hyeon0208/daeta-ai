import type { Novel } from './api'
import { lengthOf } from './sentence'

export type Sentence = Novel['sentences'][number]

// What fits on a phone at the usual text size together with the title. Larger text makes a page longer, never cut off.
const LETTERS_PER_PAGE = 210

/** Splits a novel between sentences into pages of about the same length, so that no page holds a leftover sentence. */
export function pagesOf(sentences: Sentence[]): Sentence[][] {
  const total = sentences.reduce((sum, { text }) => sum + lengthOf(text), 0)
  const count = Math.max(1, Math.ceil(total / LETTERS_PER_PAGE))
  const pages: Sentence[][] = Array.from({ length: count }, () => [])
  let before = 0
  for (const sentence of sentences) {
    const length = lengthOf(sentence.text)
    // A sentence belongs to the page its middle falls on.
    pages[Math.floor(((before + length / 2) / total) * count)].push(sentence)
    before += length
  }
  return pages
}
