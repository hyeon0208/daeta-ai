import { getBranch, getInvitation } from './api'
import { BranchEntrance } from './BranchEntrance'
import { JoinEntrance } from './JoinEntrance'

export async function BranchSection({ inviteCode }: { inviteCode: string }) {
  const result = await getBranch(inviteCode)
  return <BranchEntrance inviteCode={inviteCode} result={result} join={<JoinSection inviteCode={inviteCode} />} />
}

export async function JoinSection({ inviteCode }: { inviteCode: string }) {
  return <JoinEntrance inviteCode={inviteCode} result={await getInvitation(inviteCode)} />
}
