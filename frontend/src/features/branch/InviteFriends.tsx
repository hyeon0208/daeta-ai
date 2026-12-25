import { CopyLink } from '../../platform/CopyLink'
import ui from '../../shared/ui/screen.module.css'

export function InviteFriends({ inviteCode, membersNeeded }: { inviteCode: string; membersNeeded: number }) {
  const waiting = membersNeeded > 0
  return (
    <div className={ui.stack}>
      {waiting && <h2 className={ui.big}>{membersNeeded}명만 더 오면 질문할 수 있어요</h2>}
      <div className={ui.panel}>
        <p>{waiting ? '초대 링크를 단톡방에 올려 주세요.' : '친구를 더 부를 수 있어요.'}</p>
        <CopyLink label="초대 링크" path={`/b/${inviteCode}`} main={waiting} />
      </div>
    </div>
  )
}
