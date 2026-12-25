---
description: Read when you wonder why question states and scores are computed from timestamps instead of scheduled jobs or counters, or want to change it.
---
# 0002 질문의 단계와 점수는 저장한 시각에서 계산한다

- 날짜: 2026-12-25
- Status: accepted by 자율 작업 (not reviewed by a person). "먼저 공개한 시각"만 Superseded by 0005

## 배경

대타 자리는 10분 뒤 풀리고, 정체는 정한 시각에 반드시 한 번 공개되고, 점수는 한 번만 더해져야 한다(`product/PRODUCT.md`).

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| 읽을 때 시각으로 계산 | 늦거나 두 번 일어날 수 없다. 서버가 꺼졌다 켜져도 맞다 | 읽을 때마다 계산한다 |
| 예약 작업이 단계와 점수를 바꿔 적음 | 읽기가 단순하다 | 늦게 돌거나 두 번 돌 수 있고, 서버가 여럿이면 잠금이 더 필요하다 |

## 고른 것

읽을 때 계산한다. 질문 한 줄에 대타가 선 시각, 답한 시각, 먼저 공개한 시각을 두고 주입한 `Clock`으로 단계를 정한다. 바꾸는 일은 그 한 줄을 잠그고 단계를 다시 계산한 다음 한다. 점수는 공개된 질문에서 계산하고 따로 쌓지 않는다. 답은 질문과 같은 줄에 둔다. 질문 하나에 답은 하나이기 때문이다.

## 감수하는 것

공개되는 순간 서버가 스스로 하는 일이 없어 알림을 보낼 수 없다. 푸시 알림은 범위 밖이다. 한 지점은 20명, 질문은 30일 뒤 지워지므로 계산할 양은 작다.
