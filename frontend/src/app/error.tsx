'use client'

import book from '../shared/ui/book.module.css'
import { BookNotice } from '../shared/ui/BookScreen'

export default function RouteError({ retry }: { error: unknown; retry: () => void }) {
  return (
    <BookNotice title="화면을 불러오지 못했어요" text="잠시 뒤에 다시 시도해 주세요.">
      <button type="button" className={book.button} onClick={() => retry()}>
        다시 시도하기
      </button>
    </BookNotice>
  )
}
