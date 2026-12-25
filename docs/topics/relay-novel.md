---
description: Read when changing how a turn in a relay novel is taken, skipped or written, how a novel ends, what is hidden until then, how writers are recognized, or the screens of the novel.
paths:
  - backend/src/main/kotlin/**/novel/**
  - backend/src/main/resources/db/migration/V3__create_novel.sql
  - frontend/src/features/novel/**
  - frontend/src/proxy.ts
  - frontend/src/platform/writerCookie.ts
  - frontend/src/platform/writerSession.ts
  - frontend/src/shared/ui/BookScreen.tsx
  - frontend/src/shared/ui/book.module.css
---
# 이어 쓰는 소설

정책은 `product/PRODUCT.md`, 모양과 문구는 `frontend/design/relay-novel/`이 기준이다. 예전 지점과 질문의 코드는 옆에 그대로 있고 첫 화면에서만 연결이 끊겼다.

```mermaid
sequenceDiagram
  participant B as 브라우저
  participant S as 화면 서버
  participant A as API
  B->>S: 이어 쓰기 누름
  S->>A: 처음이면 POST /writers
  S->>A: POST /turns
  A-->>S: 앞 문장 하나, 끝나는 시각
  S-->>B: /write (표는 쿠키에만)
  B->>S: 문장 보태기
  S->>A: POST /turns/{id}/sentence
  A-->>B: 찬 길이, 완성됐으면 소설 id
```

## 자리

- 자리(`turn`)는 한 소설에 다음 문장을 쓸 수 있는 5분이다. 끝나는 시각이 되면 저절로 비고, 예약 작업은 없다.
- 받는 소설은 완성되지 않았고, 비어 있고, 내가 마지막으로 쓰지 않은 것 가운데 가장 많이 찬 것이다. 없으면 준비한 첫 문장으로 새로 만든다.
- 내놓았거나 쓰지 않고 시간을 넘긴 소설은 1시간 동안 그 사람에게 주지 않는다. "다른 소설 받기"는 1시간에 5번까지다.
- 잡은 자리가 있으면 다시 받아도 같은 자리다. 주소를 여는 것만으로는 자리를 받지 않는다.

## 겹치지 않게

- 잠그는 순서는 늘 사람, 소설이다. 시각은 잠근 뒤에 읽는다.
- 소설은 `FOR UPDATE SKIP LOCKED`로 하나 고른다. 시험용 H2는 잠긴 줄을 건너뛰기 전에 한 줄로 줄여, 있던 소설을 나눠 주는지는 PostgreSQL에서만 볼 수 있다. 왜: `docs/adr/0008-relay-novel-tables-and-skip-locked.md`
- 이미 쓴 자리에 같은 글이 다시 오면 처음과 같은 성공이다. 답을 못 받은 화면이 다시 보내도 된다. 다른 글이면 `TURN_ENDED`다.

## 길이와 완성

- 글자는 앞뒤 공백을 뺀 유니코드 코드 포인트로 센다. 서버(`SentenceLength`)와 화면(`sentence.ts`)이 같은 식을 쓴다.
- 한 문장은 5~80자다. 320자부터 마지막 차례이고, 그 전에는 마지막 문장이 쓸 30자를 남긴다. 그래서 한도는 `min(80, 370 - 찬 길이)`, 마지막 차례에는 `min(80, 400 - 찬 길이)`다.
- 완성되면 지은이 수를 `novel`에 적는다.

## 완성 전에 숨기는 것

- 자리 응답에는 바로 앞 문장과 찬 길이만 있고 소설 id도 없다. 쓰는 중인 소설의 id로 읽으면 `NOVEL_NOT_FINISHED`만 준다.
- 남의 자리 번호는 있는지 알리지 않고 `TURN_ENDED`다.
- 로그에는 소설 id와 일어난 일만 적는다. 글, 표, 사람 id, 자리 번호는 적지 않는다.

## 쓴 사람의 표

- 표는 `novel_writer` 쿠키에만 있다. HttpOnly, SameSite=Lax, 경로 `/`, 30일, 배포 빌드에서는 Secure다. 서버는 해시만 저장한다. 왜: `docs/adr/0009-writer-cookie-without-account.md`
- 자리를 받을 때와 내 책장을 볼 때(`proxy.ts`) 30일로 늘린다. 문장을 보낼 때는 늘리지 않는다. Server Action이 쿠키를 쓰면 Next.js가 화면을 다시 그려 "한 문장 보탰어요"가 바로 사라진다.
- 모르는 표면 새 표를 받아 한 번만 다시 받는다.

## 화면

- `/` 표지, `/write` 쓰기, `/novels` 목록, `/novels/{id}` 읽기, `/shelf` 내 책장.
- 쓰던 글은 자리가 아니라 그 탭에 하나만 남는다(`useDraft`). 늦은 문장을 다음 소설에 이어 쓸 수 있다.
- 보내기, 다른 소설 받기, 새 문장 받기는 실패를 따로 기억한다. 답을 못 받은 문장은 시간이 지나도 같은 글로 다시 보낼 수 있고, 글을 고치면 들어갔을 수 있다고 알린다.
- 휴대폰은 자판이 버튼을 가리므로 자판의 "전송" 키로도 보낸다. 마우스를 쓰는 기기에서는 습관처럼 누른 Enter로 글이 공개되지 않게 버튼으로만 보낸다.
- 한글 명조가 없는 기기(휴대폰 대부분)에는 나눔명조를 화면 서버가 직접 보낸다(`next/font`). 애플 명조가 있는 기기는 내려받지 않는다. 빌드할 때 Google에서 글꼴을 받으므로 빌드하는 곳은 인터넷이 돼야 한다.
- 쪽은 문장 사이에서 비슷한 길이로 나눈다(`pages.ts`). 폭 1000px부터 두 쪽을 펼친다. 이 값은 `book.module.css`와 `useWideScreen.ts`에 함께 있다.
