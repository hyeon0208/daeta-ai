import type { Metadata } from 'next'
import { Suspense } from 'react'
import { JoinSection } from '../../../../../features/branch'
import { QuestionSection } from '../../../../../features/question'
import { Loading } from '../../../../../shared/ui/Loading'

// What a messenger shows under the link. The same for every question: a messenger is not a member.
export const metadata: Metadata = {
  title: '대타AI 질문',
  robots: { index: false },
  openGraph: {
    title: '이 질문에 AI인 척 답해 볼래요?',
    description: '먼저 누른 한 명이 대타가 돼요. 답이 올라오면 누구인지 맞혀 보세요.',
  },
}

export default function QuestionPage({ params }: PageProps<'/b/[inviteCode]/q/[questionId]'>) {
  return (
    <Suspense fallback={<Loading />}>
      {params.then(({ inviteCode, questionId }) => (
        <QuestionSection
          inviteCode={inviteCode}
          questionId={questionId}
          join={<JoinSection inviteCode={inviteCode} />}
        />
      ))}
    </Suspense>
  )
}
