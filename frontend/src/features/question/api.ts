import { callAsMember, readAsMember } from '../../platform/memberSession'
import type { Latest } from '../../platform/useLatest'
import { isInviteCode, isQuestionId } from '../../shared/api/addressShapes'
import type { ApiResult } from '../../shared/api/apiResult'
import type { components } from '../../shared/api/schema'

export type Question = components['schemas']['QuestionResponse']

async function onQuestion<T>(
  inviteCode: string,
  questionId: string,
  call: (path: string) => Promise<ApiResult<T>>,
): Promise<ApiResult<T>> {
  if (!isInviteCode(inviteCode)) return { ok: false, code: 'BRANCH_NOT_FOUND' }
  if (!isQuestionId(questionId)) return { ok: false, code: 'QUESTION_NOT_FOUND' }
  return call(`/branches/${inviteCode}/questions/${questionId}`)
}

export function getQuestion(inviteCode: string, questionId: string): Promise<ApiResult<Latest<Question>>> {
  return onQuestion(inviteCode, questionId, (path) => readAsMember(path))
}

export function claimSubstitute(inviteCode: string, questionId: string): Promise<ApiResult<Question>> {
  return onQuestion(inviteCode, questionId, (path) => callAsMember('POST', `${path}/substitute`))
}

export function submitAnswer(inviteCode: string, questionId: string, text: string): Promise<ApiResult<Question>> {
  return onQuestion(inviteCode, questionId, (path) => callAsMember('POST', `${path}/answer`, { text }))
}

export function submitGuess(inviteCode: string, questionId: string, memberId: string): Promise<ApiResult<Question>> {
  return onQuestion(inviteCode, questionId, (path) => callAsMember('POST', `${path}/guess`, { memberId }))
}

export function revealSubstitute(inviteCode: string, questionId: string): Promise<ApiResult<Question>> {
  return onQuestion(inviteCode, questionId, (path) => callAsMember('POST', `${path}/reveal`))
}
