import { render, screen } from '@testing-library/react'
import { expect, it, vi } from 'vitest'
import { latestTurn } from './examples'
import { WriteSentence } from './WriteSentence'

vi.mock('next/navigation', () => ({ useRouter: () => ({ push: vi.fn() }) }))
vi.mock('./actions', () => ({ addSentenceAction: vi.fn(), skipTurnAction: vi.fn(), takeTurnAction: vi.fn() }))

it('says before writing that the sentence stays in the novel', () => {
  render(<WriteSentence first={latestTurn()} />)

  expect(screen.getByText(/보탠 문장은 이 소설에 계속 실려요\./)).toBeInTheDocument()
})
