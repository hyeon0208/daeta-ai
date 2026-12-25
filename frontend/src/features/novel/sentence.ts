import type { Turn } from './api'

export const SHORTEST = 5
export const FULL = 400
const LONGEST = 80
const ROOM_FOR_ENDING = 30

/** Letters as the server counts them (SentenceLength.kt): code points, without the space around the text. */
export const lengthOf = (text: string) => [...text.trim()].length

/** The same limit as NovelEntity.longestSentence: near the end it shrinks so that the last sentence has room. */
export const longestFor = ({ filledLength, lastTurn }: Pick<Turn, 'filledLength' | 'lastTurn'>) =>
  Math.min(LONGEST, (lastTurn ? FULL : FULL - ROOM_FOR_ENDING) - filledLength)

/** `4분 09초`, never below `0분 00초`. */
export function timeLeft(ms: number): string {
  const seconds = Math.max(0, Math.ceil(ms / 1_000))
  return `${Math.floor(seconds / 60)}분 ${String(seconds % 60).padStart(2, '0')}초`
}
