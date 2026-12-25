import { act, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { addSentenceAction, skipTurnAction, takeTurnAction } from './actions'
import { latestTurn, NOVEL_ID, NOW, TURN_ID } from './examples'
import { WriteSentence } from './WriteSentence'

const router = vi.hoisted(() => ({ push: vi.fn() }))
vi.mock('next/navigation', () => ({ useRouter: () => router }))
vi.mock('./actions', () => ({ addSentenceAction: vi.fn(), skipTurnAction: vi.fn(), takeTurnAction: vi.fn() }))

const add = vi.mocked(addSentenceAction)
const skip = vi.mocked(skipTurnAction)
const take = vi.mocked(takeTurnAction)

const MINE = '나는 마취가 되느냐고 물었고, 고등어가 천천히 고개를 끄덕였다.'
const show = (changes?: Parameters<typeof latestTurn>[0]) => render(<WriteSentence first={latestTurn(changes)} />)
const paper = () => screen.getByRole('textbox', { name: '다음 문장' })
const write = (text: string) => fireEvent.change(paper(), { target: { value: text } })
const button = (name: string) => screen.getByRole('button', { name })
const send = () => fireEvent.click(button('이 문장 보태기'))

beforeEach(() => {
  vi.resetAllMocks()
})

afterEach(() => {
  vi.useRealTimers()
})

describe('what a writer sees', () => {
  it('shows the sentence before, the time left, how full the novel is and what not to write', () => {
    show()

    expect(screen.getByText('그사이 간호사가 고등어를 들고 나와 내 이름을 불렀다.')).toBeInTheDocument()
    expect(screen.getByRole('timer')).toHaveTextContent('4분 12초 남음')
    expect(screen.getByText('172 / 400자')).toBeInTheDocument()
    expect(screen.getByText(/쓴 문장은 모두에게 공개돼요. 이름, 전화번호, 주소, 학교, 계정은 쓰지 마세요./)).toBeInTheDocument()
    expect(screen.queryByText(/마지막 문장이에요/)).not.toBeInTheDocument()
  })

  it('asks for an ending when it is the last turn', () => {
    show({ filledLength: 343, lastTurn: true })

    expect(screen.getByText('마지막 문장이에요. 이야기를 끝내 주세요.')).toBeInTheDocument()
  })

  it('counts down by the clock of the server', () => {
    vi.useFakeTimers()
    show()

    act(() => vi.advanceTimersByTime(3_000))

    expect(screen.getByRole('timer')).toHaveTextContent('4분 09초 남음')
  })

  it('offers a turn when there is none', async () => {
    take.mockResolvedValue({ ok: true, value: latestTurn() })
    render(<WriteSentence first={{ data: null, now: NOW }} />)
    expect(screen.queryByRole('textbox')).not.toBeInTheDocument()
    expect(take).not.toHaveBeenCalled()

    fireEvent.click(button('이어 쓰기'))

    expect(await screen.findByRole('textbox', { name: '다음 문장' })).toBeInTheDocument()
  })
})

describe('how long a sentence may be', () => {
  it.each([
    ['네글자임', '1글자 더 써 주세요.'],
    ['   네글자임   ', '1글자 더 써 주세요.'],
    ['가'.repeat(81), '1글자 줄여 주세요.'],
    ['😀'.repeat(81), '1글자 줄여 주세요.'],
  ])('does not send "%s" and says why', (text, reason) => {
    show()
    write(text)

    expect(button('이 문장 보태기')).toBeDisabled()
    expect(screen.getByText(reason)).toBeInTheDocument()
  })

  it.each(['다섯글자임', '가'.repeat(80), '😀'.repeat(80)])('lets "%s" be sent', (text) => {
    show()
    write(text)

    expect(button('이 문장 보태기')).toBeEnabled()
  })

  it.each([
    [{ filledLength: 319 }, 51],
    [{ filledLength: 370, lastTurn: true }, 30],
    [{ filledLength: 320, lastTurn: true }, 80],
  ])('leaves room for the ending: %o', (turn, limit) => {
    show(turn)
    write('가'.repeat(limit))
    expect(button('이 문장 보태기')).toBeEnabled()

    write('가'.repeat(limit + 1))
    expect(button('이 문장 보태기')).toBeDisabled()
    expect(screen.getByText(`5~${limit}자`)).toBeInTheDocument()
  })

  it('makes one line of what was typed or pasted on two', () => {
    show()
    write('첫 줄이다.\n둘째 줄이다.')

    expect(paper()).toHaveValue('첫 줄이다. 둘째 줄이다.')
  })
})

describe('sending', () => {
  it('sends the sentence without the space around it, forgets the draft and leads on', async () => {
    add.mockResolvedValue({ ok: true, value: { filledLength: 207, finishedNovelId: null } })
    show()
    write(`  ${MINE} `)
    send()

    expect(await screen.findByRole('heading', { name: '한 문장 보탰어요' })).toBeInTheDocument()
    expect(add.mock.calls).toEqual([[TURN_ID, MINE]])
    expect(sessionStorage).toHaveLength(0)
    expect(button('다른 소설 이어 쓰기')).toBeEnabled()
    expect(screen.getByRole('link', { name: '완성된 소설 읽기' })).toHaveAttribute('href', '/novels')
  })

  it('sends with the key of a phone keyboard, which covers the button', async () => {
    vi.stubGlobal('matchMedia', () => ({ matches: true, addEventListener: vi.fn(), removeEventListener: vi.fn() }))
    add.mockResolvedValue({ ok: true, value: { filledLength: 207, finishedNovelId: null } })
    show()
    write('짧다')
    fireEvent.keyDown(paper(), { key: 'Enter' })
    write(MINE)
    fireEvent.keyDown(paper(), { key: 'Enter', isComposing: true })
    expect(add).not.toHaveBeenCalled()

    fireEvent.keyDown(paper(), { key: 'Enter' })
    expect(await screen.findByRole('heading', { name: '한 문장 보탰어요' })).toBeInTheDocument()
    vi.unstubAllGlobals()
  })

  it('does not publish with Enter where there is a mouse', () => {
    vi.stubGlobal('matchMedia', () => ({ matches: false, addEventListener: vi.fn(), removeEventListener: vi.fn() }))
    show()
    write(MINE)
    fireEvent.keyDown(paper(), { key: 'Enter' })
    expect(add).not.toHaveBeenCalled()
    vi.unstubAllGlobals()
  })

  it('leads to the whole novel when the sentence ended it', async () => {
    add.mockResolvedValue({ ok: true, value: { filledLength: 377, finishedNovelId: NOVEL_ID } })
    show({ filledLength: 343, lastTurn: true })
    write('그래서 나는 오늘도 양치를 하고, 입을 크게 벌린 채 잠든다.')
    send()

    expect(await screen.findByRole('heading', { name: '소설이 완성됐어요' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: '처음부터 읽기' })).toHaveAttribute('href', `/novels/${NOVEL_ID}`)
  })

  it('keeps the text when the connection is lost and sends the same turn again', async () => {
    add.mockRejectedValueOnce(new Error('offline')).mockResolvedValue({ ok: true, value: { filledLength: 207, finishedNovelId: null } })
    show()
    write(MINE)
    send()

    expect(await screen.findByRole('alert')).toHaveTextContent('쓰던 글은 그대로 있으니 다시 보내 주세요.')
    expect(paper()).toHaveValue(MINE)
    fireEvent.click(button('다시 보내기'))

    await screen.findByRole('heading', { name: '한 문장 보탰어요' })
    expect(add.mock.calls).toEqual([[TURN_ID, MINE], [TURN_ID, MINE]])
  })

  it('keeps the text when there is personal information in it', async () => {
    add.mockResolvedValue({ ok: false, code: 'PERSONAL_INFO_NOT_ALLOWED' })
    show()
    write('간호사는 010-0000-0000으로 전화하라고 했다.')
    send()

    expect(await screen.findByRole('alert')).toHaveTextContent('전화번호, 이메일')
    expect(paper()).toHaveValue('간호사는 010-0000-0000으로 전화하라고 했다.')
  })
})

describe('when the five minutes are over', () => {
  it.each([
    ['the server says so', '이 자리는 이미 끝났어요.', async () => {
      add.mockResolvedValue({ ok: false, code: 'TURN_ENDED' })
      show()
      write(MINE)
      send()
    }],
    ['the clock says so', '5분이 지나 이 소설은 다음 사람에게 넘어갔어요.', async () => {
      vi.useFakeTimers()
      show()
      write(MINE)
      act(() => vi.advanceTimersByTime(253_000))
      vi.useRealTimers()
    }],
  ])('keeps the text and offers a new sentence when %s', async (_who, reason, end) => {
    const next = { turnId: '00000000-0000-4000-8000-0000000000b2', previousSentence: '새벽 3시, 냉장고가 먼저 말을 걸었다.' }
    take.mockResolvedValue({ ok: true, value: latestTurn(next) })
    await end()

    expect(await screen.findByRole('alert')).toHaveTextContent(`${reason} 쓰던 글은 그대로 있어요.`)
    fireEvent.click(button('새 문장 받아서 이어 쓰기'))

    expect(await screen.findByText('새벽 3시, 냉장고가 먼저 말을 걸었다.')).toBeInTheDocument()
    expect(paper()).toHaveValue(MINE)
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('says that a sentence may be in the novel when the answer to it was lost', async () => {
    add.mockRejectedValueOnce(new Error('offline')).mockResolvedValue({ ok: false, code: 'TURN_ENDED' })
    show()
    write(MINE)
    send()
    await screen.findByRole('button', { name: '다시 보내기' })
    write(`${MINE} 고쳤다.`)
    fireEvent.click(button('다시 보내기'))

    expect(await screen.findByRole('alert')).toHaveTextContent('앞서 보낸 문장은 들어갔을 수 있으니 내 책장에서 확인해 주세요.')
    expect(screen.getByRole('link', { name: '내 책장' })).toHaveAttribute('href', '/shelf')
  })

  it('can ask for a new sentence again after the connection was lost', async () => {
    const next = { turnId: '00000000-0000-4000-8000-0000000000b2', previousSentence: '새벽 3시, 냉장고가 먼저 말을 걸었다.' }
    take.mockRejectedValueOnce(new Error('offline')).mockResolvedValue({ ok: true, value: latestTurn(next) })
    vi.useFakeTimers()
    show()
    act(() => vi.advanceTimersByTime(253_000))
    vi.useRealTimers()
    fireEvent.click(button('새 문장 받아서 이어 쓰기'))

    expect(await screen.findByText(/연결이 끊겨/)).toBeInTheDocument()
    fireEvent.click(button('새 문장 받아서 이어 쓰기'))
    expect(await screen.findByText('새벽 3시, 냉장고가 먼저 말을 걸었다.')).toBeInTheDocument()
  })

  it('brings the text back after a reload', () => {
    const before = show()
    write(MINE)
    before.unmount()

    show()

    expect(paper()).toHaveValue(MINE)
  })
})

describe('asking for another novel', () => {
  it('shows the sentence of the other novel', async () => {
    skip.mockResolvedValue({ ok: true, value: latestTurn({ previousSentence: '새벽 3시, 냉장고가 먼저 말을 걸었다.' }) })
    show()

    fireEvent.click(button('다른 소설 받기'))

    expect(await screen.findByText('새벽 3시, 냉장고가 먼저 말을 걸었다.')).toBeInTheDocument()
    expect(skip.mock.calls).toEqual([[TURN_ID]])
  })

  it('can ask again after the connection was lost, also with nothing written', async () => {
    skip.mockRejectedValueOnce(new Error('offline')).mockResolvedValue({ ok: false, code: 'TURN_ENDED' })
    show()
    fireEvent.click(button('다른 소설 받기'))

    expect(await screen.findByRole('alert')).toHaveTextContent('연결이 끊겨')
    expect(button('이 문장 보태기')).toBeInTheDocument()
    fireEvent.click(button('다른 소설 받기'))
    expect(await screen.findByRole('button', { name: '새 문장 받아서 이어 쓰기' })).toBeEnabled()
  })

  it('keeps the turn when it was asked too often', async () => {
    skip.mockResolvedValue({ ok: false, code: 'SKIP_LIMIT' })
    show()
    fireEvent.click(button('다른 소설 받기'))

    expect(await screen.findByRole('alert')).toHaveTextContent('다른 소설은 한 시간에 5번까지 받을 수 있어요.')
    await waitFor(() => expect(screen.queryByRole('button', { name: '다른 소설 받기' })).not.toBeInTheDocument())
    expect(paper()).toBeEnabled()

    add.mockResolvedValue({ ok: false, code: 'PERSONAL_INFO_NOT_ALLOWED' })
    write('간호사는 010-0000-0000으로 전화하라고 했다.')
    send()
    expect(await screen.findByText(/전화번호, 이메일/)).toBeInTheDocument()
  })
})
