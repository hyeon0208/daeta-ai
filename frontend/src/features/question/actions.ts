'use server'

import { claimSubstitute, revealSubstitute, submitAnswer, submitGuess } from './api'

export async function claimSubstituteAction(inviteCode: string, questionId: string) {
  return claimSubstitute(inviteCode, questionId)
}

export async function submitAnswerAction(inviteCode: string, questionId: string, text: string) {
  return submitAnswer(inviteCode, questionId, text)
}

export async function submitGuessAction(inviteCode: string, questionId: string, memberId: string) {
  return submitGuess(inviteCode, questionId, memberId)
}

export async function revealSubstituteAction(inviteCode: string, questionId: string) {
  return revealSubstitute(inviteCode, questionId)
}
