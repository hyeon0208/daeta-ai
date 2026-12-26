import type { components } from '../../shared/api/schema'

type Schemas = components['schemas']

export const TURN_ID = '00000000-0000-4000-8000-0000000000b1'
export const NOVEL_ID = '00000000-0000-4000-8000-0000000000c1'

/** The server says it is 12:00:48, so 4:12 is left. */
export const NOW = Date.parse('2026-12-26T12:00:48Z')

export const turnExample = (changes: Partial<Schemas['TurnResponse']> = {}): Schemas['TurnResponse'] => ({
  turnId: TURN_ID,
  previousSentence: '그사이 간호사가 고등어를 들고 나와 내 이름을 불렀다.',
  filledLength: 172,
  endsAt: '2026-12-26T12:05:00Z',
  lastTurn: false,
  ...changes,
})

export const latestTurn = (changes?: Partial<Schemas['TurnResponse']>) => ({ data: turnExample(changes), now: NOW })

const sentences = [
  '엘리베이터가 4층에서 멈췄고, 문이 열리자 바다 냄새가 났다.',
  '나는 분명 치과에 가는 길이었다.',
  '갈매기 한 마리가 번호표를 뽑더니 내 앞에 앉았다.',
  '“저도 사랑니예요.” 갈매기가 먼저 말을 걸었다.',
  '갈매기에게 이가 없다는 사실을 말해 줘야 할지 3분쯤 고민했다.',
  '그사이 간호사가 고등어를 들고 나와 내 이름을 불렀다.',
  '나는 마취가 되느냐고 물었고, 고등어가 천천히 고개를 끄덕였다.',
  '눈을 떠 보니 입안에 작은 등대가 하나 서 있었다.',
  '말을 할 때마다 불빛이 새어 나와서 버스 기사님이 선글라스를 꺼내 썼다.',
  '그날 이후 우리 동네 배들은 내가 하품하기만을 기다렸다.',
  '엄마는 전기 요금이 줄었다며 저녁마다 나를 거실 한가운데에 앉혔다.',
  '그래서 나는 오늘도 양치를 하고, 입을 크게 벌린 채 잠든다.',
]

export const novelExample = (mine: number[] = []): Schemas['NovelResponse'] => ({
  title: '엘리베이터가 4층에서 멈췄고, 문이…',
  writerCount: 9,
  sentences: sentences.map((text, order) => ({ text, mine: mine.includes(order), prepared: order === 0, state: 'SHOWN' })),
})

export const summaryExample = (changes: Partial<Schemas['NovelSummaryResponse']> = {}): Schemas['NovelSummaryResponse'] => ({
  novelId: NOVEL_ID,
  title: '엘리베이터가 4층에서 멈췄고, 문이…',
  writerCount: 9,
  ...changes,
})
