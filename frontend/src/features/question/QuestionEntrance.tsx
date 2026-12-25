import Link from 'next/link'
import type { ReactNode } from 'react'
import type { Latest } from '../../platform/useLatest'
import { UNREACHABLE, type ApiResult } from '../../shared/api/apiResult'
import { DeadEnd } from '../../shared/ui/BrandScreen'
import ui from '../../shared/ui/screen.module.css'
import type { Question } from './api'
import { QuestionScreen } from './QuestionScreen'

type Props = { inviteCode: string; result: ApiResult<Latest<Question>>; join: ReactNode }

export function QuestionEntrance({ inviteCode, result, join }: Props) {
  if (result.ok) return <QuestionScreen inviteCode={inviteCode} first={result.value} />
  // The way in looks the branch up for itself, and says so when there is none.
  if (result.code === 'MEMBER_REQUIRED' || result.code === 'BRANCH_NOT_FOUND') return join
  if (result.code === UNREACHABLE) throw new Error('The question could not be read.')
  // The API has more than one code for an id it does not know.
  return (
    <DeadEnd title="그런 질문이 없어요" text="질문 링크가 잘리지 않았는지 확인하거나 지점에서 찾아보세요.">
      <Link className={ui.button} href={`/b/${inviteCode}`}>
        지점으로 가기
      </Link>
    </DeadEnd>
  )
}
