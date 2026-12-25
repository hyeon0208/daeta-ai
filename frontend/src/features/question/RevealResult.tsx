import Link from 'next/link'
import ui from '../../shared/ui/screen.module.css'
import type { Question } from './api'

type Reveal = NonNullable<Question['reveal']>

const NO_POINTS = '늦게 들어와서 이번 판은 점수가 없어요.'

/** Null when nothing is known: the substitute and someone who did not guess get the same answer from the API. */
function mine(myGuessCorrect: Reveal['myGuessCorrect'], counted: boolean): string | null {
  if (myGuessCorrect == null) return counted ? null : NO_POINTS
  if (!counted) return `${myGuessCorrect ? '맞혔어요.' : '속았어요.'} ${NO_POINTS}`
  return myGuessCorrect ? '맞혔어요. 1점을 받았어요.' : '속았어요.'
}

function rightGuessers({ correctNicknames, fooledCount, myGuessCorrect }: Reveal): string {
  if (correctNicknames.length > 0) return correctNicknames.join(', ')
  if (fooledCount > 0) return '아무도 못 맞혔어요.'
  // The guess of someone who came late is in neither number, and that person knows about it.
  return myGuessCorrect == null ? '아무도 고르지 않았어요.' : '점수를 받은 사람은 없어요.'
}

export function RevealResult({ inviteCode, reveal, counted }: { inviteCode: string; reveal: Reveal; counted: boolean }) {
  const { substituteNickname, fooledCount, myGuessCorrect } = reveal
  const me = mine(myGuessCorrect, counted)
  return (
    <div className={ui.stack}>
      <h2 className={ui.who}>
        AI가 아니라 <b>{substituteNickname}</b> 님이 썼어요
      </h2>
      <dl className={ui.result}>
        {me && (
          <div>
            <dt>나는</dt>
            <dd>{me}</dd>
          </div>
        )}
        <div>
          <dt>맞힌 사람</dt>
          <dd>{rightGuessers(reveal)}</dd>
        </div>
        <div>
          <dt>대타</dt>
          <dd>
            {fooledCount > 0
              ? `${substituteNickname} 님이 ${fooledCount}명을 속여 ${fooledCount}점을 받았어요.`
              : `${substituteNickname} 님이 속인 사람은 없어요.`}
          </dd>
        </div>
      </dl>
      <Link className={ui.plainButton} href={`/b/${inviteCode}`}>
        지점에서 점수 보기
      </Link>
    </div>
  )
}
