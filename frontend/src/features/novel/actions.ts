'use server'

import { addSentence, reportPrevious, reportSentence, skipTurn, takeTurn } from './api'

export async function takeTurnAction() {
  return takeTurn()
}

export async function skipTurnAction(turnId: string) {
  return skipTurn(turnId)
}

export async function reportPreviousAction(turnId: string) {
  return reportPrevious(turnId)
}

export async function reportSentenceAction(novelId: string, position: number) {
  return reportSentence(novelId, position)
}

export async function addSentenceAction(turnId: string, text: string) {
  return addSentence(turnId, text)
}
