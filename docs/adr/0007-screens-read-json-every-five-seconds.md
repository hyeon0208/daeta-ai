---
description: Read when you wonder why the screens read JSON every five seconds instead of refreshing the page or holding a connection open, or want to change how they follow what others do.
---
# 0007 화면은 첫 모습만 서버가 그리고, 그 뒤에는 JSON을 5초마다 읽는다

- 날짜: 2026-12-25
- Status: accepted by 자율 작업 (not reviewed by a person)

## 배경

친구가 대타로 서거나 답을 보내면 다른 사람의 화면도 따라가야 한다. 그사이 쓰던 글을 잃으면 안 되고, 메신저 안 브라우저는 연결이 자주 끊긴다.

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| 같은 주소 아래의 JSON을 5초마다 읽기 | 실패해도 화면과 쓰던 글이 그대로다. 요청 하나로 끝나 다루기 쉽다 | 5초까지 늦게 보인다 |
| `router.refresh()`로 페이지 다시 그리기 | 코드가 가장 적다 | 연결이 끊긴 채 부르면 브라우저가 페이지를 옮겨 쓰던 글을 잃는다 |
| 서버가 알려 주기(SSE, 웹소켓) | 바로 보인다 | 공개는 시각이 지나면 저절로 되어(`0002`) 알릴 일이 서버에 없다. 끊긴 연결을 따로 다뤄야 한다 |

## 고른 것

JSON을 5초마다 읽는다(`useLatest`). 읽기는 GET Route Handler로 한다. Server Action은 한 번에 하나씩 나가 보내기가 밀린다. 더는 구성원이 아니거나 질문이 없어졌을 때만 페이지를 다시 그린다.

## 감수하는 것

한 사람이 1분에 12번 읽는다. 보이지 않는 동안에는 읽지 않고, 실패가 이어지면 40초까지 늦춘다. 사람이 많아져 읽기가 부담되면 다시 정한다.
