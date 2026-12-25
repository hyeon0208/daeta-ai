import type { Metadata } from 'next'
import { Suspense } from 'react'
import { NovelsSection } from '../../features/novel'
import { BookLoading } from '../../shared/ui/BookScreen'

export const metadata: Metadata = { title: '완성된 소설 | 다음 문장' }

export default function NovelsPage({ searchParams }: PageProps<'/novels'>) {
  return (
    <Suspense fallback={<BookLoading text="소설을 펼치고 있어요." />}>
      {searchParams.then(({ before }) => (
        <NovelsSection before={[before].flat()[0]} />
      ))}
    </Suspense>
  )
}
