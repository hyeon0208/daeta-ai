import { connection } from 'next/server'
import { getCurrentTurn, getFinishedNovels, getNovel, getShelf } from './api'
import { LoadFailed } from './LoadFailed'
import { NovelCover } from './NovelCover'
import { FinishedNovels, Shelf } from './NovelLists'
import { MissingNovel, NovelReader, UnfinishedNovel } from './NovelReader'
import { WriteSentence } from './WriteSentence'

const ON_THE_COVER = 3

export async function CoverSection() {
  await connection()
  const page = await getFinishedNovels()
  return <NovelCover novels={page.ok ? page.value.novels.slice(0, ON_THE_COVER) : null} />
}

export async function WriteSection() {
  await connection()
  const turn = await getCurrentTurn()
  // Next.js keeps a screen that was left. The key makes a new visit start over instead of showing the last sentence sent.
  return turn.ok ? <WriteSentence key={turn.value.now} first={turn.value} /> : <LoadFailed />
}

export async function NovelsSection({ before }: { before?: string }) {
  await connection()
  const page = await getFinishedNovels(before)
  if (page.ok) return <FinishedNovels page={page.value} />
  return page.code === 'NOVEL_NOT_FOUND' ? <MissingNovel /> : <LoadFailed />
}

export async function NovelSection({ novelId }: { novelId: string }) {
  await connection()
  const novel = await getNovel(novelId)
  if (novel.ok) return <NovelReader novelId={novelId} novel={novel.value} />
  if (novel.code === 'NOVEL_NOT_FINISHED') return <UnfinishedNovel />
  return novel.code === 'NOVEL_NOT_FOUND' ? <MissingNovel /> : <LoadFailed />
}

export async function ShelfSection() {
  await connection()
  const shelf = await getShelf()
  if (shelf.ok) return <Shelf shelf={shelf.value} />
  return shelf.code === 'WRITER_REQUIRED' ? <Shelf shelf={{ finished: [], writing: [] }} /> : <LoadFailed />
}
