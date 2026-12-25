import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import RouteError from './error'

describe('the error screen', () => {
  it('says that the screen could not be read and tries again when asked', () => {
    const retry = vi.fn()
    render(<RouteError error={new Error('민지의 질문')} retry={retry} />)

    expect(screen.getByRole('heading')).toHaveTextContent('화면을 불러오지 못했어요')
    expect(document.body).not.toHaveTextContent('민지의 질문')
    expect(retry).not.toHaveBeenCalled()

    fireEvent.click(screen.getByRole('button', { name: '다시 시도하기' }))

    expect(retry).toHaveBeenCalledTimes(1)
  })
})
