import Link from 'next/link'
import { UNREACHABLE, type ApiResult } from '../../shared/api/apiResult'
import { BrandScreen, DeadEnd } from '../../shared/ui/BrandScreen'
import ui from '../../shared/ui/screen.module.css'
import type { Invitation } from './api'
import { JoinBranchForm } from './JoinBranchForm'

const openAnother = (
  <Link className={ui.button} href="/">
    새 지점 열기
  </Link>
)

export function JoinEntrance({ inviteCode, result }: { inviteCode: string; result: ApiResult<Invitation> }) {
  if (!result.ok && result.code === UNREACHABLE) throw new Error('The invitation could not be read.')
  if (!result.ok) {
    return (
      <DeadEnd title="그런 지점이 없어요" text="초대 링크가 잘리지 않았는지 단톡방에서 다시 확인해 주세요.">
        {openAnother}
      </DeadEnd>
    )
  }

  const { branchName, memberCount, full } = result.value
  if (full) {
    return (
      <DeadEnd
        title="자리가 다 찼어요"
        text={`${branchName}에는 더 들어갈 수 없어요. 한 지점에 20명까지예요. 친구들과 새 지점을 열어 보세요.`}
      >
        {openAnother}
      </DeadEnd>
    )
  }

  return (
    <BrandScreen>
      <div className={ui.tightStack}>
        <h1>{branchName}에 초대받았어요</h1>
        <p className={ui.soft}>
          지금 {memberCount}명이 있어요. 한 명이 AI인 척 답을 쓰면 나머지가 누구인지 맞혀요.
        </p>
      </div>
      <JoinBranchForm inviteCode={inviteCode} />
    </BrandScreen>
  )
}
