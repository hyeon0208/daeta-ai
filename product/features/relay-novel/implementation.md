# relay-novel 구현 계획

무엇을 만드는지는 `intent.md`, 기준은 `acceptance.json`, 화면은 `frontend/design/relay-novel/index.html`이다. 상태: 승인 (2026-12-26, hyeonjun).

## 구조

```mermaid
flowchart LR
  B[브라우저] -->|HttpOnly 쿠키| S[화면 서버 Next.js]
  S -->|쓴 사람 표| A[NovelController]
  A --> W[쓰기: 자리 받기, 넘기기, 문장 넣기]
  A --> R[읽기: 완성작, 내 책장]
  W --> D[(writer, novel, turn, sentence)]
  R --> D
```

예전 지점·질문 코드는 고치지 않고 옆에 `novel` 패키지를 새로 둔다. 새 라이브러리는 없다.

## 표 (`V3__create_novel.sql`)

| 표 | 칸 | 지키는 것 |
|---|---|---|
| `writer` | id, token_hash, last_visited_at | token_hash 유일. 표 원문은 저장하지 않는다 |
| `novel` | id, filled_length, held_until, last_writer_id, finished_at, writer_count | held_until은 자리가 끝나는 시각. 소설 한 줄만 잠가도 자리가 비었는지 알 수 있다 |
| `turn` | id, novel_id, writer_id, ends_at, written_at, released_at | id는 추측할 수 없는 번호 |
| `sentence` | id, novel_id, position, text, turn_id, writer_id | (novel_id, position) 유일, turn_id 유일. 준비한 첫 문장은 position 0이고 turn_id와 writer_id가 없다 |

- 제목은 저장하지 않고 첫 문장에서 만든다.
- 한 문장의 한도는 `min(80, 370 - 찬 길이)`, 마지막 차례면 `min(80, 400 - 찬 길이)`다. 화면은 찬 길이와 마지막 차례인지로 같은 값을 셈한다.
- text는 160칸으로 둔다. 시험용 H2는 이모지를 두 칸으로 셀 수 있다. 80자 제한은 코드가 지킨다.

## API

주소 앞은 지금 서버와 같이 `/api/v1`이다(아래 표의 `/api`). 쓴 사람 표는 `Authorization: Bearer`로 받는다. 표가 필요한 호출에 표가 없거나 모르는 표면 401 `WRITER_REQUIRED`다.

| 호출 | 표 | 성공 | 거절 |
|---|---|---|---|
| `POST /api/writers` | 없음 | 201 writerToken | |
| `POST /api/turns` | 필요 | 200 자리. 잡고 있던 자리가 있으면 그대로 | |
| `GET /api/turns/current` | 필요 | 200 자리 (새로고침용) | 404 TURN_NOT_FOUND |
| `POST /api/turns/{turnId}/skip` | 필요 | 200 다른 소설의 자리 | 409 TURN_ENDED, 429 SKIP_LIMIT |
| `POST /api/turns/{turnId}/sentence` | 필요 | 200 filledLength, finishedNovelId (완성됐을 때만) | 400 INVALID_REQUEST, 409 TURN_ENDED |
| `GET /api/novels?before={novelId}` | 없음 | 200 완성작 20편과 다음이 있는지 | |
| `GET /api/novels/{novelId}` | 있으면 씀 | 200 title, writerCount, sentences(text, mine, prepared) | 404 NOVEL_NOT_FOUND, 409 NOVEL_NOT_FINISHED |
| `GET /api/shelf` | 필요 | 200 finished, writing(내 문장, filledLength) | |

- 자리: turnId, previousSentence, filledLength, endsAt, lastTurn. 소설 id도 넣지 않는다.
- 남의 자리 번호는 있는지 알려 주지 않고 409 TURN_ENDED로 답한다.
- 이미 쓴 자리에 같은 글이 오면 처음과 같은 성공, 다른 글이 오면 409 TURN_ENDED다.

## 자리와 문장이 겹치지 않게

1. 사람 한 줄을 잠근다. 두 탭에서 눌러도 차례로 처리된다.
2. 자리 받기: 완성되지 않고, 자리가 비었고, 내가 마지막으로 쓰지 않았고, 1시간 안에 내놓거나 시간을 넘기지 않은 소설 중 가장 많이 찬 것을 `FOR UPDATE SKIP LOCKED`로 하나 고른다. 없으면 준비한 첫 문장으로 새로 만든다.
3. 문장 넣기: 소설 한 줄을 잠그고, 그 뒤에 시각을 읽어 5분이 지났는지 본다. 문장, 길이, 마지막 쓴 사람, 완성을 한 번에 저장한다.

## 화면

| 주소 | 내용 |
|---|---|
| `/` | 첫 화면. 예전 지점 열기 대신 들어간다 |
| `/write` | 이어 쓰기. 주소를 여는 것만으로는 자리를 받지 않고, 잡은 자리가 없으면 "이어 쓰기" 버튼을 보인다 |
| `/novels`, `/novels/{novelId}` | 완성된 소설 목록과 읽기 |
| `/shelf` | 내 책장 |

- 쿠키: `Path=/`, HttpOnly, SameSite=Lax, 배포에서는 Secure, 30일. 자리를 받을 때와 내 책장을 볼 때 늘린다. 화면 코드에는 표를 넘기지 않는다.
- 모르는 표라고 답하면 새 표를 받아 한 번만 다시 시도한다.
- 쓰던 글은 그 탭에 남기고, 보내기에 성공하면 지운다.
- 예전 `/b/...` 화면은 그대로 두고 첫 화면에서 연결만 끊는다.

## 작업 순서

한 작업, 한 브랜치로 한다. 화면이 서버 API를 기다려야 해서 동시에 할 수 없고, 나누면 합치는 일만 늘어난다.

1. 기준 9개의 시험을 먼저 쓰고 실패하는 것을 확인한다.
2. 서버: 표, 자리, 문장, 완성, 읽기, 책장, 로그. `openapi.json`과 화면의 API 타입을 다시 만든다.
3. 화면: 첫 화면, 쓰기, 읽기, 목록, 책장. `built-server.check.ts`에 새 화면을 더해 표와 앞 내용이 새지 않는지 본다.
4. PostgreSQL 18에서 새 표와 동시에 누르기를 직접 돌리고, 실제 브라우저에서 처음부터 완성까지 해 본다.
5. 코드 검토, 독립 판정, 주제 문서와 결정 기록.

## 남는 위험

- 신고, 운영자 삭제, 반복 요청 제한 없이 먼저 공개한다(2026-12-26 사람 결정). 공개 직후 바로 만든다.
- 사람이 적으면 혼자서는 같은 소설을 이어 쓸 수 없어 새 소설만 늘고 완성작이 안 나온다. 시험할 때 두 명 이상이 필요하다.
