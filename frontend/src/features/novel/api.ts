import { readAsAnyone, readAsWriter, sendAsNewWriter, sendAsWriter } from '../../platform/writerSession'
import type { Latest } from '../../platform/useLatest'
import { isUuid } from '../../shared/api/addressShapes'
import type { ApiResult } from '../../shared/api/apiResult'
import type { components } from '../../shared/api/schema'

type Schemas = components['schemas']
export type Turn = Schemas['TurnResponse']
export type Written = Schemas['AddSentenceResponse']
export type Novel = Schemas['NovelResponse']
export type NovelSummary = Schemas['NovelSummaryResponse']
export type NovelPage = Schemas['NovelPageResponse']
export type MyShelf = Schemas['ShelfResponse']

const TURN_ENDED = { ok: false, code: 'TURN_ENDED' } as const
const NOVEL_NOT_FOUND = { ok: false, code: 'NOVEL_NOT_FOUND' } as const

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

export const getShelf = (): Promise<ApiResult<MyShelf>> => readAsWriter('/shelf')
