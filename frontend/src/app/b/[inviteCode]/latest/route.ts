import { getBranch } from '../../../../features/branch'
import { answerLatest } from '../../../../platform/memberSession'

export async function GET(_request: Request, { params }: RouteContext<'/b/[inviteCode]/latest'>) {
  const { inviteCode } = await params
  return answerLatest(inviteCode, await getBranch(inviteCode))
}
