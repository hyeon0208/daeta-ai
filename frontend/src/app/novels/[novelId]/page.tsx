import type { Metadata } from 'next'
import { Suspense } from 'react'
import { NovelSection } from '../../../features/novel'
import { BookLoading } from '../../../shared/ui/BookScreen'

// What a messenger shows under the link.
export const metadata: Metadata = {
  title: '완성된 소설 | 다음 문장',
  openGraph: {
    title: '모르는 사람들이 한 문장씩 이어 쓴 소설',
    description: '앞 문장 하나만 보고 이어 썼더니 이렇게 됐어요.',
  },
}

export default function NovelPage({ params }: PageProps<'/novels/[novelId]'>) {
  return (
    <Suspense fallback={<BookLoading text="소설을 펼치고 있어요." />}>
      {params.then(({ novelId }) => (
        <NovelSection novelId={novelId} />
      ))}
    </Suspense>
  )
}
