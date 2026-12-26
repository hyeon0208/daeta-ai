import { readAsAnyone, readAsWriter, sendAsNewWriter, sendAsWriter } from '../../platform/writerSession'
import type { Latest } from '../../platform/useLatest'
import { isUuid } from '../../shared/api/addressShapes'
import type { ApiResult } from '../../shared/api/apiResult'
import { callApi } from '../../shared/api/callApi'
import type { components } from '../../shared/api/schema'

type Schemas = components['schemas']
export type Turn = Schemas['TurnResponse']
export type Written = Schemas['AddSentenceResponse']
export type Novel = Schemas['NovelResponse']
export type NovelSummary = Schemas['NovelSummaryResponse']
export type NovelPage = Schemas['NovelPageResponse']
export type MyShelf = Schemas['ShelfResponse']
export type Reported = Schemas['ReportSentenceResponse']

const TURN_ENDED = { ok: false, code: 'TURN_ENDED' } as const
const NOVEL_NOT_FOUND = { ok: false, code: 'NOVEL_NOT_FOUND' } as const
const SENTENCE_NOT_FOUND = { ok: false, code: 'SENTENCE_NOT_FOUND' } as const

/** With the time of the server: the clock of a phone may be wrong. */
async function withNow<T>(call: Promise<ApiResult<T>>): Promise<ApiResult<Latest<T>>> {
  const result = await call
  return result.ok ? { ok: true, value: { data: result.value, now: Date.now() } } : result
}

export const takeTurn = (): Promise<ApiResult<Latest<Turn>>> => withNow(sendAsNewWriter('/turns'))

/** The turn this browser holds, or null. */
export function getCurrentTurn(): Promise<ApiResult<Latest<Turn | null>>> {
  return withNow(
    readAsWriter<Turn>('/turns/current').then((result) =>
      result.ok || !['TURN_NOT_FOUND', 'WRITER_REQUIRED'].includes(result.code) ? result : { ok: true, value: null },
    ),
  )
}

export async function skipTurn(turnId: string): Promise<ApiResult<Latest<Turn>>> {
  return isUuid(turnId) ? withNow(sendAsWriter(`/turns/${turnId}/skip`)) : TURN_ENDED
}

/** Covers the sentence before and gives another novel. */
export async function reportPrevious(turnId: string): Promise<ApiResult<Latest<Turn>>> {
  return isUuid(turnId) ? withNow(sendAsWriter(`/turns/${turnId}/report`)) : TURN_ENDED
}

export async function addSentence(turnId: string, text: string): Promise<ApiResult<Written>> {
  return isUuid(turnId) ? sendAsWriter(`/turns/${turnId}/sentence`, { text }) : TURN_ENDED
}

export async function getFinishedNovels(before?: string): Promise<ApiResult<NovelPage>> {
  if (before === undefined) return readAsAnyone('/novels')
  return isUuid(before) ? readAsAnyone(`/novels?before=${before}`) : NOVEL_NOT_FOUND
}

export async function getNovel(novelId: string): Promise<ApiResult<Novel>> {
  return isUuid(novelId) ? readAsAnyone(`/novels/${novelId}`) : NOVEL_NOT_FOUND
}

/** Anyone may report, so the token of the writer stays out of it. */
export async function reportSentence(novelId: string, position: number): Promise<ApiResult<Reported>> {
  if (!isUuid(novelId)) return NOVEL_NOT_FOUND
  // A Server Action can be called with anything, whatever its type says.
  if (!Number.isInteger(position) || position < 0) return SENTENCE_NOT_FOUND
  return callApi('POST', `/novels/${novelId}/sentences/${position}/report`)
}

export const getShelf = (): Promise<ApiResult<MyShelf>> => readAsWriter('/shelf')
