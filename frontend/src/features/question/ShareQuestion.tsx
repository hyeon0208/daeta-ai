import { CopyLink } from '../../platform/CopyLink'
import ui from '../../shared/ui/screen.module.css'

type Props = { inviteCode: string; questionId: string; waiting: boolean }

export function ShareQuestion({ inviteCode, questionId, waiting }: Props) {
  return (
    <>
      <div className={ui.panel}>
        <p>
          {waiting
            ? '질문 링크를 단톡방에 올리면 친구가 대타로 설 수 있어요.'
            : '질문 링크를 올려 친구들도 맞히게 해 보세요.'}
        </p>
        <CopyLink label="질문 링크" path={`/b/${inviteCode}/q/${questionId}`} main={waiting} />
      </div>
      {waiting && <p className={ui.note}>24시간 안에 답이 없으면 질문이 닫혀요.</p>}
    </>
  )
}
