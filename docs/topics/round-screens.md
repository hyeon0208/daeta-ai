---
description: Read when changing the screens of a round, how they stay in step, where the member token and drafts are kept, or what the screen server sends and logs.
paths:
  - frontend/next.config.ts
  - frontend/built-server.check.ts
  - frontend/src/app/**
  - frontend/src/features/branch/**
  - frontend/src/features/question/**
  - frontend/src/platform/**
  - frontend/src/shared/api/**
---
# 한 판의 화면

정책은 `product/PRODUCT.md`, 모양과 문구는 `frontend/design/first-round-screen/`, 서버의 규칙은 `docs/topics/branch-members.md`와 `docs/topics/question-round.md`가 기준이다.

```mermaid
flowchart LR
  B[브라우저] -- 첫 화면 --> S[화면 서버 Next.js]
  B -- 5초마다 .../latest --> S
  B -- 바꾸는 일 Server Action --> S
  S -- 쿠키의 표를 Authorization으로 --> A[API 서버]
  S -- 구성원이 아니면 --> J[같은 주소의 들어오기 화면]
```

## 주소

- 첫 화면 `/`은 이제 소설이다(`docs/topics/relay-novel.md`). 새 지점을 여는 화면은 없고 열린 지점만 쓴다. `/b/{초대 코드}` 지점, `/b/{초대 코드}/q/{질문}` 질문. 뒤의 두 주소에 `/latest`를 붙이면 같은 내용의 JSON이다.
- 구성원이 아니면 같은 주소에서 들어오기 화면이 나온다. 들어오면 쿠키가 생기고 Next.js가 그 주소를 다시 그려 준다. 다른 주소로 옮기는 코드는 없다.
- 초대 코드와 질문 id는 모양을 보고(`addressShapes.ts`) API 주소에 넣는다.

## 구성원 표

- 표는 `daeta_member` 쿠키에만 있다. HttpOnly, SameSite=Lax, 경로 `/b/{초대 코드}`, 30일, 배포 빌드에서는 Secure다. 브라우저 코드, Server Action의 반환값, JSON에 넣지 않는다.
- `/latest`가 성공할 때마다 30일로 늘어난다. 실패한 읽기는 쿠키를 건드리지 않는다.

## 화면 맞추기

- `useLatest`가 보이는 동안 5초마다 읽는다. 왜: `docs/adr/0007-screens-read-json-every-five-seconds.md`
- 내가 한 일의 결과(`show`)보다 먼저 떠난 읽기는 버린다. 거절되거나 연결이 끊기면 바로 다시 읽는다(`readNow`).
- 401과 404에서만 페이지를 다시 그린다. 나머지 실패에서는 마지막 내용을 둔다.
- 남은 시간은 읽을 때 함께 온 화면 서버의 시각에 맞춘다(`useServerNow`).

## 보내기와 쓰던 글

- `useSend`는 비동기 transition을 쓰지 않는다. React가 끝날 때까지 다른 transition을 모두 붙잡아, 멈춘 요청 하나가 페이지의 링크까지 막는다.
- 화면이 살아나기 전에 쓴 글도 남는다. 이름 칸은 값을 React가 쥐지 않고(`useFilledForm`), 질문과 답은 `useDraft`가 화면에 있던 글을 이어받는다.
- 질문과 답의 초안은 그 탭의 `sessionStorage`에 있다. 답이 나왔거나 닫힌 질문을 열면 답 초안을 지운다. 남으면 대타였다는 표시가 된다.
- 다른 모양의 줄바꿈은 LF 하나로 바꿔 보낸다. 서버는 보낸 그대로 글자를 센다.

## 대타 숨기기

- 공개 전 화면은 서버가 준 것만으로 그리고, 대타라서 다른 문구나 표시를 두지 않는다.
- 공개 뒤에도 대타와 고르지 않은 사람은 응답이 같다. 어느 쪽인지 짐작해 말하지 않는다.

## 로그와 매번 보는 검사

- API가 실패하면 `event=api_failed` 한 줄에 상태와 `traceId`만 적는다. 거절은 API 서버가 남긴다. 주소, 표, 닉네임, 글은 적지 않는다.
- API를 부르는 `catch`의 첫 줄은 `unstable_rethrow`다. Next.js는 화면을 미리 그리다 시작한 호출을 스스로 멈추는데, 이것을 실패로 적으면 정상인 화면마다 가짜 오류가 쌓인다.
- `npm run check:server`는 빌드한 화면 서버를 가짜 API에 붙여 쿠키, 머리말, HTML, JSON, 로그를 본다. `npm run check`에 들어 있다. 화면이나 주소를 더하면 여기에도 더한다.
- 모든 응답에 `Referrer-Policy: no-referrer`가 붙는다. 풀 수 없는 주소를 Next.js가 직접 거절하는 "Internal Server Error" 한 줄만 예외다. 링크가 없는 글이라 주소가 나가지 않는다.
