---
description: Read when you wonder why guesses have their own table and why scores are summed by the database on every read, or want to change either.
---
# 0006 고른 것은 따로 표에 두고, 점수는 읽을 때 데이터베이스가 더한다

- 날짜: 2026-12-25
- Status: accepted by 자율 작업 (not reviewed by a person)

## 배경

한 사람은 한 판에 한 번만 고르고, 대타의 고르는 척은 점수와 "모두 골랐다"에 들지 않는다(`product/PRODUCT.md`). 화면은 5초마다 지점을 다시 읽어 점수를 보여 준다.

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| 고른 것은 `guess` 표에, 점수는 읽을 때 데이터베이스가 더하기 | 한 사람에 하나를 유일 조건으로 지킨다. 점수가 두 번 더해질 수 없다 | 점수에 드는 조건이 조회와 `QuestionEntity`에 하나씩 있다 |
| 고르는 순간 점수에 드는지와 맞혔는지를 `guess` 줄에 함께 적기 (고른 뒤 검토에서 나온 방법) | 조건이 `countsGuessOf` 한 곳에만 있고 조회가 세기만 한다 | 규칙이 바뀌면 쌓인 값을 고쳐야 한다. T-006에서 질문과 점수의 관계를 정할 때 다시 본다 |
| 고른 것을 질문 줄 안의 JSON으로 | 한 줄만 읽는다 | 유일 조건을 못 걸고 점수를 더하는 조회가 어렵다 |
| 질문과 고른 것을 모두 읽어 와 서버 코드에서 세기 | 조건이 한 곳에 있다 | 5초마다 사람마다 질문과 답을 모두 읽는다 |
| 목록에 보이는 50개만 세기 | 읽는 양이 정해져 있다 | 질문이 51개가 되면 점수가 줄어든다 |

## 고른 것

`guess` 표와 데이터베이스의 합계. (질문, 고른 사람)이 유일하다. 합계는 공개된 질문만 보고, 대타가 자리에 선 뒤 들어온 사람과 대타 자신이 고른 것은 뺀다.

## 감수하는 것

점수에 드는 조건을 바꾸면 `JpaGuessRepository`와 `QuestionEntity.countsGuessOf`를 함께 바꾼다. `BranchScoreTest`가 둘을 함께 본다. 질문을 지우면 그 점수도 없어진다. 삭제를 만들 때(T-006, T-009) 정한다.
