import { getQuestion } from '../../../../../../features/question'
import { answerLatest } from '../../../../../../platform/memberSession'

export async function GET(_request: Request, { params }: RouteContext<'/b/[inviteCode]/q/[questionId]/latest'>) {
  const { inviteCode, questionId } = await params
  return answerLatest(inviteCode, await getQuestion(inviteCode, questionId))
}
