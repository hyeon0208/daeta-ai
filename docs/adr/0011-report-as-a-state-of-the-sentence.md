---
description: Read when you wonder why a report is only a state of the sentence with no table of reports, or why the operator works with SQL and what is removed is really gone, or want to change either.
---
# 0011 신고는 문장의 상태로만 남기고, 운영자는 SQL로 처리한다

- 날짜: 2026-12-26
- Status: accepted by hyeonjun

## 배경

가입 없이 모르는 사람이 쓴 글이 바로 공개된다. 운영자가 보기 전에도 나쁜 글이 사라져야 한다. 신고 한 번이면 가리기로 했다.

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| 문장에 상태 칸 | 운영자 명령이 한 줄이고, 누가 신고했는지 남지 않는다 | 몇 번, 어디서 신고했는지 모른다 |
| 신고 표를 따로 | 횟수와 경로로 장난 신고를 가려낼 수 있다 | 한 번이면 가리므로 셀 일이 없다. 신고한 사람의 정보가 남는다 |

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| Neon의 SQL 화면 | 만들 화면과 지킬 비밀 값이 없다 | 휴대폰에서 불편하고 잘못 붙여 넣을 수 있다 |
| 운영자 화면 | 버튼으로 처리한다 | 로그인이 필요하다 |

## 고른 것

`sentence.review_state`에 `NONE`, `REPORTED`, `KEPT`, `REMOVED`를 둔다. 운영자는 `docs/topics/deployment.md`의 명령을 붙여 넣는다. 지울 때는 글을 정말 바꾸고 소설은 줄을 정말 지운다. 개인정보가 든 글을 남겨 두지 않기 위해서다.

## 감수하는 것

- 신고 횟수와 경로는 나중에 되살릴 수 없다.
- 잘못 지운 글은 되돌릴 수 없다.
- 이 상태를 모르는 앞 버전은 가린 글을 다시 보여 준다. 그 버전으로 되돌리기 전에 신고된 글을 지운다.
- 완성작 신고는 표 없이 하므로 T-008까지는 한 사람이 여러 문장을 가릴 수 있다. 한꺼번에 되돌리는 명령으로 푼다.
