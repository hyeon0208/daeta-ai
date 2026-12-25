import { OpenBranchForm } from '../features/branch'
import { BrandScreen } from '../shared/ui/BrandScreen'
import { Reply } from '../shared/ui/Reply'
import ui from '../shared/ui/screen.module.css'

export default function Home() {
  return (
    <BrandScreen>
      <div className={ui.tightStack}>
        <h1>AI인 척 답한 친구를 맞혀 보세요</h1>
        <p className={ui.soft}>단톡방 친구 네 명이 모이면 시작해요. 회원가입은 없어요.</p>
      </div>
      <div className={ui.talk}>
        <p className={ui.asked}>주말에 뭐 하면 좋을까?</p>
        <Reply name="준호" department="엄마 잔소리">
          <p className={ui.text}>주말이라고 늦잠 잘 생각부터 하지 말고 이불부터 개. 밥은 먹었니?</p>
        </Reply>
      </div>
      <OpenBranchForm />
    </BrandScreen>
  )
}
