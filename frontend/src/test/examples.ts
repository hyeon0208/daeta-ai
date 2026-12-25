import { readFileSync } from 'node:fs'
import type { components } from '../shared/api/schema'

type Branch = components['schemas']['BranchResponse']
type Question = components['schemas']['QuestionResponse']
type QuestionExample =
  | 'waiting'
  | 'answeringSubstitute'
  | 'answeringOther'
  | 'guessingAsker'
  | 'guessingSubstitute'
  | 'guessingOther'
  | 'revealed'

// Read when a test runs, not imported: the Docker build checks the types here without the product folder.
const contract = JSON.parse(readFileSync('../product/features/first-round/api-contract.json', 'utf8'))
const examples =
  contract.paths['/api/v1/branches/{inviteCode}/questions/{questionId}'].get.responses['200'].content['application/json']
    .examples

export const INVITE_CODE = 'friendsBranch000000001'
export const QUESTION_ID = '00000000-0000-4000-8000-0000000000a1'
export const BRANCH_PATH = `/b/${INVITE_CODE}`
export const QUESTION_PATH = `${BRANCH_PATH}/q/${QUESTION_ID}`

export const memberId = (order: number) => `00000000-0000-4000-8000-00000000000${order}`

/** One of the answers the API contract promises. */
export function questionExample(name: QuestionExample, changes: Partial<Question> = {}): Question {
  return { ...structuredClone(examples[name].value), ...changes }
}

/** A branch of four, seen by its owner. */
export function branchExample(changes: Partial<Branch> = {}): Branch {
  return {
    branchName: '수요일 야식방',
    myMemberId: memberId(1),
    members: [
      { memberId: memberId(1), nickname: '민지', owner: true, score: 1 },
      { memberId: memberId(2), nickname: '준호', owner: false, score: 0 },
      { memberId: memberId(3), nickname: '서연', owner: false, score: 3 },
      { memberId: memberId(4), nickname: '도윤', owner: false, score: 2 },
    ],
    membersNeeded: 0,
    canAsk: true,
    questions: [],
    ...changes,
  }
}

/** What a screen starts with and what it reads again every few seconds. */
export const readAt = <T>(data: T, time = '2026-12-25T12:02:19Z') => ({ data, now: Date.parse(time) })
