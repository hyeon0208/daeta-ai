'use server'

import { addSentence, skipTurn, takeTurn } from './api'

export async function takeTurnAction() {
  return takeTurn()
}

export async function skipTurnAction(turnId: string) {
  return skipTurn(turnId)
}

export async function addSentenceAction(turnId: string, text: string) {
  return addSentence(turnId, text)
}
