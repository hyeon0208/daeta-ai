import type { Metadata } from 'next'
import { Suspense } from 'react'
import { WriteSection } from '../../features/novel'
import { BookLoading } from '../../shared/ui/BookScreen'

export const metadata: Metadata = { title: '이어 쓰기 | 다음 문장' }

export default function WritePage() {
  return (
    <Suspense fallback={<BookLoading text="이어 쓸 소설을 찾고 있어요." />}>
      <WriteSection />
    </Suspense>
  )
}
