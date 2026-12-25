'use server'

import { keepMember } from '../../platform/memberSession'
import type { ApiResult } from '../../shared/api/apiResult'
import {
  askQuestion,
  joinBranch,
  openBranch,
  type AskQuestionInput,
  type JoinBranchInput,
  type OpenBranchInput,
} from './api'

// What an action returns goes to the browser, so the member token stays out of it.

export async function openBranchAction(input: OpenBranchInput): Promise<ApiResult<{ inviteCode: string }>> {
  const opened = await openBranch(input)
  if (!opened.ok) return opened

  const { inviteCode, memberToken } = opened.value
  await keepMember(inviteCode, memberToken)
  return { ok: true, value: { inviteCode } }
}

export async function joinBranchAction(inviteCode: string, input: JoinBranchInput): Promise<ApiResult<null>> {
  const joined = await joinBranch(inviteCode, input)
  if (!joined.ok) return joined

  await keepMember(inviteCode, joined.value.memberToken)
  return { ok: true, value: null }
}

export async function askQuestionAction(inviteCode: string, input: AskQuestionInput) {
  return askQuestion(inviteCode, input)
}
