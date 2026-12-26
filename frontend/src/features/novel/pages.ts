import type { Novel } from './api'
import { lengthOf } from './sentence'

export type Sentence = Novel['sentences'][number]

// What fits on a phone at the usual text size together with the title. Larger text makes a page longer, never cut off.
const LETTERS_PER_PAGE = 210

/** What stands where the text of a sentence is not shown. */
export const NOT_SHOWN = { REPORTED: '[신고되어 확인 중인 문장이에요]', REMOVED: '(지운 문장)' }

export const wordsOf = ({ text, state }: Sentence): string => (state === 'SHOWN' ? (text ?? '') : NOT_SHOWN[state])

/** Splits a novel between sentences into pages of about the same length, so that no page holds a leftover sentence. */
export function pagesOf<T extends Sentence>(sentences: T[]): T[][] {
  const total = sentences.reduce((sum, sentence) => sum + lengthOf(wordsOf(sentence)), 0)
  const count = Math.max(1, Math.ceil(total / LETTERS_PER_PAGE))
  const pages: T[][] = Array.from({ length: count }, () => [])
  let before = 0
  for (const sentence of sentences) {
    const length = lengthOf(wordsOf(sentence))
    // A sentence belongs to the page its middle falls on.
    pages[Math.floor(((before + length / 2) / total) * count)].push(sentence)
    before += length
  }
  return pages
}
