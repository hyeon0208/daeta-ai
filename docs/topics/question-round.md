---
description: Read when changing how a question is asked, claimed, answered, guessed or revealed, how scores are counted, or what members see before the reveal.
paths:
  - backend/src/main/kotlin/**/question/**
  - backend/src/main/resources/db/migration/V2__create_question.sql
---
# 질문부터 정체 공개까지

정책은 `product/PRODUCT.md`, API의 모양은 `product/features/first-round/api-contract.json`이 기준이다. 여기에는 서버가 지금 어떻게 움직이는지만 적는다.

```mermaid
stateDiagram-v2
  [*] --> WAITING: askQuestion
  WAITING --> ANSWERING: claimSubstitute (claimed_at)
  ANSWERING --> WAITING: claimed_at + 10분
  ANSWERING --> GUESSING: submitAnswer (answered_at, reveal_at)
  WAITING --> CLOSED: asked_at + 24시간
  GUESSING --> REVEALED: reveal_at
```

## 데이터

- `question`: 지점, 질문한 사람, 글, 부서, 고른 공개 시간, `asked_at`, 대타와 `claimed_at`, 답과 `answered_at`, `reveal_at`. 단계 칸은 없다.
- `guess`: 질문, 고른 사람, 고른 대상. 질문마다 한 사람에 하나(유일 조건). 대타의 고르는 척도 똑같이 들어 있다.
- 테스트는 H2가 엔티티로 표를 만들어 이 SQL을 보지 않는다. 바꾸면 `SPRING_DATASOURCE_URL`, `SPRING_FLYWAY_ENABLED=true`, `SPRING_JPA_HIBERNATE_DDL_AUTO=validate`를 주고 질문 시험을 PostgreSQL에서 돌린다.

## 단계와 자리

- 단계는 `QuestionEntity.statusAt(지금)` 하나로 정한다. 시각이 같으면 지난 것이다. 왜: `docs/adr/0002-state-from-timestamps.md`, `docs/adr/0005-one-reveal-time.md`
- 자리가 풀려도 `substitute_id`와 `claimed_at`은 남는다. 그 칸을 바로 보지 말고 `isWriting`, `isInRound`, `countsGuessOf`를 쓴다. 풀린 자리는 아무도 서지 않은 것과 같게 답한다.
- 24시간이 될 때 대타가 쓰는 중이면 그 10분이 끝난 뒤에 닫힌다.

## 동시에 부를 때

- 질문하기는 내 앞 질문과 지점을, 나머지 바꾸는 호출은 질문 한 줄을 잠근 다음 지금 시각을 읽고 단계를 정한다. 잠그기 전에 질문을 읽지 않는다.
- 순서는 질문, 지점(마지막 활동 적기)이다. 지점을 잠근 채 질문을 잠그지 않는다.
- 질문하기가 앞 질문도 잠그는 까닭: 24시간이 되는 순간 대타가 서는 중이면 앞 질문이 닫힌 것으로 잘못 보여 열린 질문이 둘이 된다.
- `LockWaitTest`가 잠금을 기다린 뒤의 시각과 값으로 정하는지 본다.
- 마지막 맞히기는 같은 트랜잭션에서 공개까지 한다.

## 정체가 새지 않게

- 대타에 관한 값은 응답의 `reveal`에만 있고, 공개되기 전에는 null이다. 쓰는 중이라는 표시와 마감 시각은 쓰는 대타에게만 준다.
- 답이 나온 뒤 대타의 응답은 후보에서 자기가 빠지는 것 말고 다른 구성원과 같다. 거절 코드도 같다. 단계마다의 거절은 `product/features/first-round-play/intent.md`의 표에 있다.
- 몇 명이 골랐는지는 싣지 않는다. 대타의 고르는 척은 세지 않으므로 숫자로 들킨다.
- `SubstituteSecrecyTest`가 한 판의 두 사람과, 대타만 다른 두 판의 같은 사람이 받은 응답 전체를 견준다. 뒤의 것이 모두에게 똑같이 새는 값과 순서를 잡는다.

## 점수

- 공개된 질문(`reveal_at <= 지금`) 전부에서 읽을 때마다 데이터베이스가 더한다(`JpaGuessRepository`). 목록에 보이는 50개와 상관없다. 왜: `docs/adr/0006-guess-table-and-summed-scores.md`
- 대타가 자리에 선 뒤 들어온 사람과 대타 자신이 고른 것은 뺀다. 같은 조건이 `QuestionEntity.countsGuessOf`에도 있으니 함께 바꾼다.
- 질문을 지우면 그 점수도 없어진다. 응답은 질문한 사람과 대타가 구성원 목록에 있다고 본다. 내보내기(T-006)와 삭제(T-009)를 만들 때 정한다.

## 로그

- info: `event=question_asked`, `event=question_answered`, `event=question_revealed`에 질문 id만. 대타 서기와 고르기의 성공은 적지 않는다. 구성원 id도 적지 않는다.
- 공개 시각이 되어 저절로 공개될 때는 서버가 하는 일이 없어 로그도 없다.
