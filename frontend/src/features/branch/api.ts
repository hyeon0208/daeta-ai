import { callAsMember, readAsMember } from '../../platform/memberSession'
import type { Latest } from '../../platform/useLatest'
import { isInviteCode } from '../../shared/api/addressShapes'
import type { ApiResult } from '../../shared/api/apiResult'
import { callApi } from '../../shared/api/callApi'
import type { components } from '../../shared/api/schema'

type Schemas = components['schemas']
export type Branch = Schemas['BranchResponse']
export type Invitation = Schemas['InvitationResponse']
export type OpenBranchInput = Schemas['OpenBranchRequest']
export type JoinBranchInput = Schemas['JoinBranchRequest']
export type AskQuestionInput = Schemas['AskQuestionRequest']

const NO_BRANCH = { ok: false, code: 'BRANCH_NOT_FOUND' } as const

export async function openBranch(input: OpenBranchInput): Promise<ApiResult<Schemas['MembershipResponse']>> {
  return callApi('POST', '/branches', { body: input })
}

export async function getInvitation(inviteCode: string): Promise<ApiResult<Invitation>> {
  return isInviteCode(inviteCode) ? callApi('GET', `/branches/${inviteCode}/invitation`) : NO_BRANCH
}

export async function joinBranch(
  inviteCode: string,
  input: JoinBranchInput,
): Promise<ApiResult<Schemas['MembershipResponse']>> {
  return isInviteCode(inviteCode) ? callApi('POST', `/branches/${inviteCode}/members`, { body: input }) : NO_BRANCH
}

export async function getBranch(inviteCode: string): Promise<ApiResult<Latest<Branch>>> {
  return isInviteCode(inviteCode) ? readAsMember(`/branches/${inviteCode}`) : NO_BRANCH
}

export async function askQuestion(
  inviteCode: string,
  input: AskQuestionInput,
): Promise<ApiResult<Schemas['AskQuestionResponse']>> {
  return isInviteCode(inviteCode) ? callAsMember('POST', `/branches/${inviteCode}/questions`, input) : NO_BRANCH
}
