import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { takeTurnAction } from './actions'
import { latestTurn, NOVEL_ID, summaryExample } from './examples'
import { NovelCover } from './NovelCover'

const router = vi.hoisted(() => ({ push: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ takeTurnAction: vi.fn() }))

const take = vi.mocked(takeTurnAction)

beforeEach(() => {
  vi.resetAllMocks()
})

describe('the first screen', () => {
  it('says what this is and leads to writing, finished novels and my shelf', () => {
    render(<NovelCover novels={[summaryExample()]} />)

    expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent('다음 문장')
    expect(screen.getByText(/앞 문장 하나만 보고 이어 쓰세요/)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: '이어 쓰기' })).toBeEnabled()
    expect(screen.getByRole('link', { name: /엘리베이터가 4층에서/ })).toHaveAttribute('href', `/novels/${NOVEL_ID}`)
    expect(screen.getByRole('link', { name: '완성된 소설 모두 보기' })).toHaveAttribute('href', '/novels')
    expect(screen.getByRole('link', { name: '내 책장' })).toHaveAttribute('href', '/shelf')
    expect(document.body).not.toHaveTextContent(/지점|대타|닉네임/)
  })

  it('takes a turn only when asked, then opens it', async () => {
    take.mockResolvedValue({ ok: true, value: latestTurn() })
    render(<NovelCover novels={[]} />)
    expect(take).not.toHaveBeenCalled()

    fireEvent.click(screen.getByRole('button', { name: '이어 쓰기' }))

    await waitFor(() => expect(router.push).toHaveBeenCalledWith('/write'))
  })

  it('says why when no turn could be taken', async () => {
    take.mockResolvedValue({ ok: false, code: 'UNREACHABLE' })
    render(<NovelCover novels={[]} />)
    fireEvent.click(screen.getByRole('button', { name: '이어 쓰기' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('다시 눌러 주세요')
    expect(router.push).not.toHaveBeenCalled()
  })

  it('says that nothing is finished yet', () => {
    render(<NovelCover novels={[]} />)

    expect(screen.getByText('아직 없어요. 한 문장 보태면 첫 편이 가까워져요.')).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: '완성된 소설 모두 보기' })).not.toBeInTheDocument()
  })

  it('does not say so when the list could not be read', () => {
    render(<NovelCover novels={null} />)

    expect(screen.queryByText(/아직 없어요/)).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: '이어 쓰기' })).toBeEnabled()
  })
})
