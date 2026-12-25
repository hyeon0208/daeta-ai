import type { Metadata } from 'next'
import { Suspense } from 'react'
import { BranchSection } from '../../../features/branch'
import { Loading } from '../../../shared/ui/Loading'

// What a messenger shows under the link. The same for every branch: a messenger is not a member.
export const metadata: Metadata = {
  title: '대타AI 지점',
  robots: { index: false },
  openGraph: {
    title: '대타AI 지점에 초대받았어요',
    description: '한 명이 AI인 척 답을 쓰면 나머지가 누구인지 맞혀요. 회원가입은 없어요.',
  },
}

export default function BranchPage({ params }: PageProps<'/b/[inviteCode]'>) {
  return (
    <Suspense fallback={<Loading />}>
      {params.then(({ inviteCode }) => (
        <BranchSection inviteCode={inviteCode} />
      ))}
    </Suspense>
  )
}
