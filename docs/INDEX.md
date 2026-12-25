# 문서 색인

<!-- pmaster:docs-index -->

`npm run docs:index`가 문서마다 제목과 description을 모아 만든다. 손으로 고치지 않는다.

## 주제 문서 (지금 어떻게 동작하나)

| 문서 | 언제 읽나 |
|---|---|
| [지점과 구성원](topics/branch-members.md) | Read when changing how a branch is opened or joined, how members are recognized, what text is refused, or what is logged. |

## 결정 기록 (왜 그렇게 골랐나)

| 문서 | 언제 읽나 |
|---|---|
| [0001 구성원은 지점마다 따로 받은 표로 알아본다](adr/0001-branch-member-token.md) | Read when you wonder why each branch has its own member token instead of accounts, or want to change how members are recognized. |
| [0002 질문의 단계와 점수는 저장한 시각에서 계산한다](adr/0002-state-from-timestamps.md) | Read when you wonder why question states and scores are computed from timestamps instead of scheduled jobs or counters, or want to change it. |
| [0003 지점과 구성원은 두 표에 두고, 들어올 때 지점 한 줄을 잠근다](adr/0003-branch-tables-and-row-lock.md) | Read when you wonder why branches and members are separate tables and why joining locks the branch row, or want to change either. |
| [0004 라이브러리의 로그 문장과 오류 문장은 나가는 한 곳에서 뺀다](adr/0004-omit-log-messages-at-one-output.md) | Read when you wonder why library log messages and exception texts are missing from the server log, or want to add a log output or change what is logged. |
