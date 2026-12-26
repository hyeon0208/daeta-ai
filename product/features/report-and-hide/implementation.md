# report-and-hide 구현 계획

무엇을 만드는지는 `intent.md`, 기준은 `acceptance.json`, 화면은 `frontend/design/report-and-hide/index.html`이다. 상태: 승인 (2026-12-26, hyeonjun).

## 구조

```mermaid
flowchart LR
  R[읽는 사람] -->|순서 번호| N["POST /novels/{id}/sentences/{position}/report"]
  W[쓰는 사람] -->|자리 번호| T["POST /turns/{id}/report"]
  N --> S[(sentence.review_state)]
  T --> S
  T -->|다른 소설의 자리| W
  O[운영자] -->|Neon SQL| S
```

새 라이브러리, 새 표, 새 환경 변수는 없다.

## 표 (`V4__report_sentence.sql`)

| 표 | 더하는 칸 | 뜻 |
|---|---|---|
| `sentence` | `review_state` 기본값 `NONE`, 네 값만 받음 | `NONE`, `REPORTED`, `KEPT`, `REMOVED` |
| `sentence` | `reported_at` | 신고 목록의 순서 |
| `turn` | `reported_at` | 신고로 끝난 자리. 넘기기 횟수에서 빼고 신고 횟수로 센다 |

이미 글이 "(지운 문장)"인 줄은 `REMOVED`로 옮긴다.

## API

| 호출 | 표 | 성공 | 거절 |
|---|---|---|---|
| `POST /novels/{novelId}/sentences/{position}/report` | 필요 없음 | 200 그 문장. 가려졌으면 `REPORTED`, 되살린 것이면 `SHOWN` | 404 NOVEL_NOT_FOUND, 404 SENTENCE_NOT_FOUND, 409 NOVEL_NOT_FINISHED |
| `POST /turns/{turnId}/report` | 필요 | 200 다른 소설의 자리. 같은 신고를 다시 보내면 지금 자리 | 409 TURN_ENDED, 429 REPORT_LIMIT |
| `GET /novels/{novelId}` | 그대로 | 문장마다 `state`(`SHOWN`, `REPORTED`, `REMOVED`)가 늘고, `SHOWN`이 아니면 `text`가 비어 있다 | 그대로 |

자리 응답의 모양은 바꾸지 않는다. 내 책장은 가린 문장 대신 정해진 말을 준다.

## 겹치지 않게

1. 신고는 `NONE`이고 준비한 첫 문장이 아닐 때만 `REPORTED`로 바꾸는 UPDATE 하나다.
2. 쓰는 화면의 신고는 지금처럼 사람, 소설 순서로 잠근다. `held_until`을 신고 시각에서 5분 뒤로 적어, 신고 직전을 읽은 요청도 그 소설을 받지 못하게 한다.
3. 자리 고르기는 `REPORTED` 문장이 있는 소설을 뺀다. 앞 문장은 `REMOVED`가 아닌 마지막 문장이다.
4. 사라진 소설의 자리는 `TURN_ENDED`로 답한다.

## 작업 순서

한 작업, 한 브랜치로 한다. 화면이 서버 API를 기다려야 해서 나누지 않는다.

1. 기준 6개의 시험을 먼저 쓰고 실패하는 것을 본다.
2. 서버: 표, 신고 두 가지, 가리기, 자리 고르기, 로그. `openapi.json`과 화면의 API 타입을 다시 만든다.
3. 운영자 명령을 `docs/topics/deployment.md`에 적고 시험이 그대로 돌린다: 목록, 되살리기, 한꺼번에 되돌리기, 문장 지우기, 소설 지우기, 앞 버전으로 되돌리기 전.
4. 화면: 읽기, 쓰기.
5. PostgreSQL 18에서 V4, 틀린 상태 거절, 겹침, 운영자 명령을 돌리고, 실제 브라우저에서 휴대폰과 데스크탑 크기로 신고해 본다.
6. 코드 검토, 주제 문서와 결정 기록, PR.

## 남는 위험

- 완성작 신고에 횟수 제한이 없다. T-008까지는 장난으로 많이 가려지면 운영자가 한꺼번에 되돌린다(2026-12-26 사람 결정).
- 신고가 와도 알림이 없다(T-014).
