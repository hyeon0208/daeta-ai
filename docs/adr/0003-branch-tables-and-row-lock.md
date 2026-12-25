---
description: Read when you wonder why branches and members are separate tables and why joining locks the branch row, or want to change either.
---
# 0003 지점과 구성원은 두 표에 두고, 들어올 때 지점 한 줄을 잠근다

- 날짜: 2026-12-25
- Status: accepted by 자율 작업 (not reviewed by a person)

## 배경

한 지점은 20명까지이고 같은 닉네임은 한 명뿐이다(`product/PRODUCT.md`, `product/features/first-round/intent.md`). 링크가 단톡방에 올라가면 여러 명이 같은 순간에 들어온다.

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| 두 표, 지점 한 줄 잠금 | 인원과 닉네임을 한 번에 지킨다. 닉네임과 표 해시에 유일 조건을 건다 | 같은 지점에 들어오는 사람은 한 명씩 처리된다 |
| 두 표, 유일 조건만 | 잠금이 없다 | 닉네임은 지키지만 20명은 못 지킨다 |
| 구성원을 지점 줄 안의 JSON으로 | 한 줄만 읽는다 | 닉네임과 표 해시에 유일 조건을 못 건다 |

## 고른 것

두 표와 지점 한 줄 잠금(`PESSIMISTIC_WRITE`). 잠근 채 인원, 닉네임 순서로 확인한다. 유일 조건은 마지막 방어다.

## 감수하는 것

한 지점은 20명이라 줄이 길어지지 않는다. 다른 지점끼리는 서로 기다리지 않는다.
