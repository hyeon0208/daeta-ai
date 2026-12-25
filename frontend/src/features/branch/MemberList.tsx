import ui from '../../shared/ui/screen.module.css'
import type { Branch } from './api'

/** In the order they came, as the API sends them: scores are not a ranking. */
export function MemberList({ members, myMemberId }: Pick<Branch, 'members' | 'myMemberId'>) {
  return (
    <section className={ui.stack}>
      <h2>구성원 {members.length}명</h2>
      <ul className={ui.people}>
        {members.map(({ memberId, nickname, owner, score }) => (
          <li key={memberId}>
            <span>
              {nickname}
              {owner && <small> 지점장</small>}
              {memberId === myMemberId && <small> 나</small>}
            </span>
            <span>{score}점</span>
          </li>
        ))}
      </ul>
    </section>
  )
}
