import type { Metadata } from 'next'
import { Suspense } from 'react'
import { ShelfSection } from '../../features/novel'
import { BookLoading } from '../../shared/ui/BookScreen'

export const metadata: Metadata = { title: '내 책장 | 다음 문장' }

export default function ShelfPage() {
  return (
    <Suspense fallback={<BookLoading text="책장을 펼치고 있어요." />}>
      <ShelfSection />
    </Suspense>
  )
}
