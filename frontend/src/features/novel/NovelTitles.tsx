import Link from 'next/link'
import type { NovelSummary } from './api'
import styles from './novel.module.css'

/** Finished novels like the contents of a book. */
export function NovelTitles({ novels }: { novels: NovelSummary[] }) {
  return (
    <ol>
      {novels.map(({ novelId, title, writerCount }) => (
        <li key={novelId}>
          <Link href={`/novels/${novelId}`}>
            <span>{title}</span> <span className={styles.dots} aria-hidden="true" />
            <span className={styles.writers}>지은이 {writerCount}명</span>
          </Link>
        </li>
      ))}
    </ol>
  )
}
