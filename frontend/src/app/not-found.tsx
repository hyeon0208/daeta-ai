import Link from 'next/link'
import book from '../shared/ui/book.module.css'
import { BookNotice } from '../shared/ui/BookScreen'

export default function NotFound() {
  return (
    <BookNotice title="그런 화면이 없어요" text="링크가 잘리지 않았는지 다시 확인해 주세요.">
      <Link className={book.button} href="/">
        첫 화면으로 가기
      </Link>
    </BookNotice>
  )
}
