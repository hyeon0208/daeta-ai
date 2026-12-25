import Link from 'next/link'
import book from '../../shared/ui/book.module.css'
import { BookNotice, BookScreen, Leaf } from '../../shared/ui/BookScreen'
import type { MyShelf, NovelPage } from './api'
import styles from './novel.module.css'
import { NovelTitles } from './NovelTitles'
import { FULL } from './sentence'
import { StartWriting } from './StartWriting'

export function FinishedNovels({ page: { novels, hasNext } }: { page: NovelPage }) {
  const last = novels.at(-1)
  if (!last) {
    return (
      <BookNotice title="아직 완성된 소설이 없어요" text="한 문장씩 모이면 여기에서 읽을 수 있어요.">
        <StartWriting />
      </BookNotice>
    )
  }

  return (
    <BookScreen>
      <Leaf>
        <h1 className={book.heading}>완성된 소설</h1>
        <div className={styles.contents}>
          <NovelTitles novels={novels} />
        </div>
      </Leaf>
      <Leaf>
        <div className={book.actions}>
          {hasNext && (
            <Link className={book.plainButton} href={`/novels?before=${last.novelId}`}>
              더 보기
            </Link>
          )}
          <StartWriting />
        </div>
      </Leaf>
    </BookScreen>
  )
}

export function Shelf({ shelf: { finished, writing } }: { shelf: MyShelf }) {
  if (finished.length + writing.length === 0) {
    return (
      <BookNotice title="아직 쓴 문장이 없어요" text="한 문장을 보태면 그 소설이 여기에 꽂혀요.">
        <StartWriting />
      </BookNotice>
    )
  }

  return (
    <BookScreen>
      <Leaf>
        <h1 className={book.heading}>내 책장</h1>
        {finished.length > 0 && (
          <section className={styles.contents}>
            <h2>완성됐어요</h2>
            <NovelTitles novels={finished} />
          </section>
        )}
      </Leaf>
      <Leaf>
        {writing.length > 0 && (
          <section className={styles.contents}>
            <h2>아직 쓰는 중</h2>
            <ul>
              {writing.map(({ mySentences, filledLength }, order) => (
                <li key={order} className={styles.unfinished}>
                  {mySentences.map((text, nth) => (
                    <p key={nth} className={book.lead}>
                      {text}
                    </p>
                  ))}
                  <p className={book.note}>
                    내가 쓴 문장, {filledLength} / {FULL}자
                  </p>
                </li>
              ))}
            </ul>
          </section>
        )}
        <p className={book.note}>이 브라우저의 쿠키를 지우면 내 책장을 되살릴 수 없어요.</p>
        <div className={book.actions}>
          <StartWriting />
        </div>
      </Leaf>
    </BookScreen>
  )
}
