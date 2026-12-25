'use client'

import { useRouter } from 'next/navigation'
import book from '../../shared/ui/book.module.css'
import { BookNotice } from '../../shared/ui/BookScreen'

export function LoadFailed() {
  const router = useRouter()

  return (
    <BookNotice title="불러오지 못했어요" text="연결을 확인하고 다시 시도해 주세요.">
      <button type="button" className={book.button} onClick={() => router.refresh()}>
        다시 불러오기
      </button>
    </BookNotice>
  )
}
