import { Suspense } from 'react'
import { CoverSection, NovelCover } from '../features/novel'

export default function Home() {
  return (
    <Suspense fallback={<NovelCover novels={null} />}>
      <CoverSection />
    </Suspense>
  )
}
