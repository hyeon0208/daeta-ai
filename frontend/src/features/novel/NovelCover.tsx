import Link from 'next/link'
import book from '../../shared/ui/book.module.css'
import { BookScreen, Leaf } from '../../shared/ui/BookScreen'
import type { NovelSummary } from './api'
import styles from './novel.module.css'
import { NovelTitles } from './NovelTitles'
import { StartWriting } from './StartWriting'

/** `novels`: null when they are not read yet or could not be read. */
export function NovelCover({ novels }: { novels: NovelSummary[] | null }) {
  return (
    <BookScreen home={<span />}>
      <Leaf>
        <h1 className={book.title}>다음 문장</h1>
        <p className={book.lead}>앞 문장 하나만 보고 이어 쓰세요. 다 차면 어떤 소설이 됐는지 펼쳐집니다.</p>
        <div className={`${book.stack} ${book.start}`}>
          <StartWriting />
          <p className={book.note}>가입 없이 바로, 한 문장에 5분</p>
        </div>
      </Leaf>
      <Leaf>
        {novels && (
          <section className={styles.contents}>
            <h2>새로 완성된 소설</h2>
            {novels.length > 0 ? (
              <NovelTitles novels={novels} />
            ) : (
              <p className={book.lead}>아직 없어요. 한 문장 보태면 첫 편이 가까워져요.</p>
            )}
          </section>
        )}
        <div className={book.actions}>
          {novels?.length !== 0 && (
            <Link className={book.plainButton} href="/novels">
              완성된 소설 모두 보기
            </Link>
          )}
          <Link className={book.plainButton} href="/shelf">
            내 책장
          </Link>
        </div>
      </Leaf>
    </BookScreen>
  )
}
