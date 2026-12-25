import type { ReactNode } from 'react'
import { getQuestion } from './api'
import { QuestionEntrance } from './QuestionEntrance'

/** `join`: the way into the branch, for someone who is not a member. */
export async function QuestionSection({
  inviteCode,
  questionId,
  join,
}: {
  inviteCode: string
  questionId: string
  join: ReactNode
}) {
  return <QuestionEntrance inviteCode={inviteCode} result={await getQuestion(inviteCode, questionId)} join={join} />
}
