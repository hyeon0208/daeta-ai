---
description: Read when you wonder why a relay novel has writer, novel, turn and sentence tables and picks a novel with SKIP LOCKED, or want to change either.
---
# 0008 이어 쓰는 소설은 표 네 개에 두고, 빈 소설은 SKIP LOCKED로 고른다

- 날짜: 2026-12-26
- Status: accepted by hyeonjun

## 배경

모르는 사람들이 같은 순간에 "이어 쓰기"를 누른다. 한 소설에는 한 번에 한 명만 쓰고, 여러 명은 서로 다른 소설을 받아야 한다. 답을 못 받고 다시 보내도 문장은 하나만 들어가야 한다.

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| `writer`, `novel`, `turn`, `sentence` 네 표 | 자리마다 번호가 있어 다시 보낸 것을 알아본다. 넘긴 횟수와 넘긴 소설을 셀 수 있다 | 표가 많다 |
| 자리를 `novel`의 칸으로만 두기 | 표가 하나 적다 | 지난 자리를 몰라 다시 보내기와 넘기기 제한을 만들 수 없다 |
| 예전 지점과 질문 표를 고쳐 쓰기 | 새 표가 적다 | 뜻이 달라 이름과 규칙이 맞지 않는다 |

## 고른 것

네 표를 새로 만든다. `novel.held_until`에 자리가 끝나는 시각을 함께 두어 소설 한 줄만 잠가도 비었는지 안다. 빈 소설은 `FOR UPDATE SKIP LOCKED`로 골라 서로 기다리지 않는다.

## 감수하는 것

- 쓴 사람은 `sentence.writer_id`, `turn.writer_id`, `novel.last_writer_id`에 있다. 30일 뒤 잇는 정보를 지울 때(T-009) 셋을 함께 다뤄야 한다.
- H2 시험으로는 있던 소설을 나눠 주는지 볼 수 없다. 2026-12-26에 PostgreSQL 18에서 직접 돌려 10명이 있던 소설 10편을 하나씩 받는 것을 봤고, 매번 돌리는 시험은 T-010에서 만든다.
