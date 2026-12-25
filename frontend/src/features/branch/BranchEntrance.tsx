import type { ReactNode } from 'react'
import type { Latest } from '../../platform/useLatest'
import type { ApiResult } from '../../shared/api/apiResult'
import type { Branch } from './api'
import { BranchScreen } from './BranchScreen'

type Props = { inviteCode: string; result: ApiResult<Latest<Branch>>; join: ReactNode }

export function BranchEntrance({ inviteCode, result, join }: Props) {
  if (result.ok) return <BranchScreen inviteCode={inviteCode} first={result.value} />
  // The way in looks the branch up for itself, and says so when there is none.
  if (result.code === 'MEMBER_REQUIRED' || result.code === 'BRANCH_NOT_FOUND') return join
  throw new Error('The branch could not be read.')
}
