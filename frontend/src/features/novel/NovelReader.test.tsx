import { fireEvent, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { NOVEL_ID, novelExample } from './examples'
import { NovelReader, UnfinishedNovel } from './NovelReader'

vi.mock('next/navigation', () => ({ useRouter: () => ({ push: vi.fn() }) }))
vi.mock('./actions', () => ({ takeTurnAction: vi.fn() }))

const FIRST = /문이 열리자 바다 냄새가 났다/
const LAST = /입을 크게 벌린 채 잠든다/
const show = (mine?: number[]) => render(<NovelReader novelId={NOVEL_ID} novel={novelExample(mine)} />)
const next = () => screen.getByRole('button', { name: /다음 쪽/ })
const back = () => screen.getByRole('button', { name: /앞 쪽/ })

beforeEach(() => {
  vi.stubGlobal('navigator', { ...navigator, clipboard: { writeText: vi.fn().mockResolvedValue(undefined) } })
})

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('reading a finished novel', () => {
  it('turns the pages like a book, with every sentence on one of them', () => {
    show()
    expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent('엘리베이터가 4층에서 멈췄고, 문이…')
    expect(screen.getByText(FIRST)).toBeInTheDocument()
    expect(screen.queryByText(LAST)).not.toBeInTheDocument()
    expect(back()).toBeDisabled()
    expect(screen.getByText(/^1 \/ \d$/)).toBeInTheDocument()

    let read = document.body.textContent ?? ''
    while (!(next() as HTMLButtonElement).disabled) {
      fireEvent.click(next())
      read += document.body.textContent
    }

    for (const { text } of novelExample().sentences) expect(read).toContain(text)
    expect(screen.getByText('끝')).toBeInTheDocument()
    expect(screen.getByText(/지은이 9명/)).toBeInTheDocument()
    expect(screen.getByText(/첫 문장은 ‘다음 문장’이 준비했어요/)).toBeInTheDocument()

    fireEvent.click(back())
    expect(screen.queryByText('끝')).not.toBeInTheDocument()
  })

  it('turns with the arrow keys and stays inside the book', () => {
    show()
    fireEvent.keyDown(document.body, { key: 'ArrowLeft' })
    expect(screen.getByText(FIRST)).toBeInTheDocument()

    fireEvent.keyDown(document.body, { key: 'ArrowRight', altKey: true })
    fireEvent.keyDown(document.body, { key: 'ArrowRight', metaKey: true })
    expect(screen.getByText(FIRST)).toBeInTheDocument()

    for (let presses = 0; presses < 9; presses += 1) fireEvent.keyDown(document.body, { key: 'ArrowRight' })

    expect(screen.getByText(LAST)).toBeInTheDocument()
    fireEvent.keyDown(document.body, { key: 'ArrowLeft' })
    expect(screen.queryByText(LAST)).not.toBeInTheDocument()
  })

  it('turns with a swipe, but not while scrolling', () => {
    show()
    const swipe = (from: [number, number], to: [number, number]) => {
      const page = screen.getByRole('main')
      fireEvent.touchStart(page, { changedTouches: [{ clientX: from[0], clientY: from[1] }] })
      fireEvent.touchEnd(page, { changedTouches: [{ clientX: to[0], clientY: to[1] }] })
    }
    swipe([300, 100], [230, 400])
    expect(screen.getByText(FIRST)).toBeInTheDocument()

    swipe([300, 100], [200, 110])
    expect(screen.queryByText(FIRST)).not.toBeInTheDocument()
  })

  it('marks my sentence and says that only I see it', () => {
    show([0 + 1])

    expect(screen.getByText('나는 분명 치과에 가는 길이었다.').tagName).toBe('MARK')
    while (!(next() as HTMLButtonElement).disabled) fireEvent.click(next())
    expect(screen.getByText(/내가 쓴 문장이고 나에게만 보여요/)).toBeInTheDocument()
  })

  it('says nothing about my sentences when there are none', () => {
    show()
    while (!(next() as HTMLButtonElement).disabled) fireEvent.click(next())

    expect(screen.queryByText(/내가 쓴 문장/)).not.toBeInTheDocument()
  })

  it('copies the link of the novel', async () => {
    show()
    while (!(next() as HTMLButtonElement).disabled) fireEvent.click(next())
    fireEvent.click(screen.getByRole('button', { name: '링크 복사' }))

    expect(await screen.findByText(/복사했어요/)).toBeInTheDocument()
    expect(navigator.clipboard.writeText).toHaveBeenCalledWith(`${window.location.origin}/novels/${NOVEL_ID}`)
  })
})

describe('the link of a novel that is not finished', () => {
  it('leads to writing', () => {
    render(<UnfinishedNovel />)

    expect(screen.getByRole('heading')).toHaveTextContent('아직 쓰는 중인 소설이에요')
    expect(screen.getByRole('button', { name: '이어 쓰기' })).toBeEnabled()
  })
})
