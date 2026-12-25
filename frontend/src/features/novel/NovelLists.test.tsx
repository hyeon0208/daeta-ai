import { render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { NOVEL_ID, summaryExample } from './examples'
import { FinishedNovels, Shelf } from './NovelLists'

vi.mock('next/navigation', () => ({ useRouter: () => ({ push: vi.fn() }) }))
vi.mock('./actions', () => ({ takeTurnAction: vi.fn() }))

const OTHER_ID = '00000000-0000-4000-8000-0000000000c2'

describe('finished novels', () => {
  it('lists title and number of writers, and leads to older ones', () => {
    render(
      <FinishedNovels
        page={{ novels: [summaryExample(), summaryExample({ novelId: OTHER_ID, title: '새벽 3시', writerCount: 11 })], hasNext: true }}
      />,
    )

    expect(screen.getByRole('link', { name: /엘리베이터가 4층에서.*지은이 9명/ })).toHaveAttribute('href', `/novels/${NOVEL_ID}`)
    expect(screen.getByRole('link', { name: /새벽 3시.*지은이 11명/ })).toHaveAttribute('href', `/novels/${OTHER_ID}`)
    expect(screen.getByRole('link', { name: '더 보기' })).toHaveAttribute('href', `/novels?before=${OTHER_ID}`)
  })

  it('has nothing older on the last page', () => {
    render(<FinishedNovels page={{ novels: [summaryExample()], hasNext: false }} />)

    expect(screen.queryByRole('link', { name: '더 보기' })).not.toBeInTheDocument()
  })

  it('says what to do when there are none', () => {
    render(<FinishedNovels page={{ novels: [], hasNext: false }} />)

    expect(screen.getByRole('heading')).toHaveTextContent('아직 완성된 소설이 없어요')
    expect(screen.getByRole('button', { name: '이어 쓰기' })).toBeEnabled()
  })
})

describe('my shelf', () => {
  it('shows finished novels to read, and of the others only my sentences and how full they are', () => {
    render(
      <Shelf
        shelf={{
          finished: [summaryExample()],
          writing: [{ mySentences: ['냉장고는 자기가 겨울을 대신 살고 있다고 했다.'], filledLength: 188 }],
        }}
      />,
    )

    expect(screen.getByRole('heading', { name: '완성됐어요' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: /엘리베이터가 4층에서/ })).toHaveAttribute('href', `/novels/${NOVEL_ID}`)
    expect(screen.getByRole('heading', { name: '아직 쓰는 중' })).toBeInTheDocument()
    expect(screen.getByText('냉장고는 자기가 겨울을 대신 살고 있다고 했다.')).toBeInTheDocument()
    expect(screen.getByText(/188 \/ 400자/)).toBeInTheDocument()
    expect(screen.getByText(/쿠키를 지우면 내 책장을 되살릴 수 없어요/)).toBeInTheDocument()
  })

  it('says what to do when it is empty', () => {
    render(<Shelf shelf={{ finished: [], writing: [] }} />)

    expect(screen.getByRole('heading')).toHaveTextContent('아직 쓴 문장이 없어요')
    expect(screen.getByRole('button', { name: '이어 쓰기' })).toBeEnabled()
  })
})
