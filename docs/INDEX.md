# 문서 색인

<!-- pmaster:docs-index -->

`npm run docs:index`가 문서마다 제목과 description을 모아 만든다. 손으로 고치지 않는다.

## 주제 문서 (지금 어떻게 동작하나)

| 문서 | 언제 읽나 |
|---|---|
| [지점과 구성원](topics/branch-members.md) | Read when changing how a branch is opened or joined, how members are recognized, what text is refused, or what is logged. |
| [배포](topics/deployment.md) | Read when changing how the service is deployed to Vercel, how the API server reaches its database there, how long a sleeping server takes to wake, or how the operator hides bad text and rolls back. |
| [질문부터 정체 공개까지](topics/question-round.md) | Read when changing how a question is asked, claimed, answered, guessed or revealed, how scores are counted, or what members see before the reveal. |
| [이어 쓰는 소설](topics/relay-novel.md) | Read when changing how a turn in a relay novel is taken, skipped or written, how a novel ends, what is hidden until then, how a sentence is reported and covered, how writers are recognized, or the screens of the novel. |
| [한 판의 화면](topics/round-screens.md) | Read when changing the screens of a round, how they stay in step, where the member token and drafts are kept, or what the screen server sends and logs. |

## 결정 기록 (왜 그렇게 골랐나)

| 문서 | 언제 읽나 |
|---|---|
| [0001 구성원은 지점마다 따로 받은 표로 알아본다](adr/0001-branch-member-token.md) | Read when you wonder why each branch has its own member token instead of accounts, or want to change how members are recognized. |
| [0002 질문의 단계와 점수는 저장한 시각에서 계산한다](adr/0002-state-from-timestamps.md) | Read when you wonder why question states and scores are computed from timestamps instead of scheduled jobs or counters, or want to change it. |
| [0003 지점과 구성원은 두 표에 두고, 들어올 때 지점 한 줄을 잠근다](adr/0003-branch-tables-and-row-lock.md) | Read when you wonder why branches and members are separate tables and why joining locks the branch row, or want to change either. |
| [0004 라이브러리의 로그 문장과 오류 문장은 나가는 한 곳에서 뺀다](adr/0004-omit-log-messages-at-one-output.md) | Read when you wonder why library log messages and exception texts are missing from the server log, or want to add a log output or change what is logged. |
| [0005 정체를 공개하는 시각은 질문에 하나만 적고, 먼저 공개하면 당긴다](adr/0005-one-reveal-time.md) | Read when you wonder why a question stores one reveal time that moves earlier, or why asked_at is separate from created_at, or want to change either. |
| [0006 고른 것은 따로 표에 두고, 점수는 읽을 때 데이터베이스가 더한다](adr/0006-guess-table-and-summed-scores.md) | Read when you wonder why guesses have their own table and why scores are summed by the database on every read, or want to change either. |
| [0007 화면은 첫 모습만 서버가 그리고, 그 뒤에는 JSON을 5초마다 읽는다](adr/0007-screens-read-json-every-five-seconds.md) | Read when you wonder why the screens read JSON every five seconds instead of refreshing the page or holding a connection open, or want to change how they follow what others do. |
| [0008 이어 쓰는 소설은 표 네 개에 두고, 빈 소설은 SKIP LOCKED로 고른다](adr/0008-relay-novel-tables-and-skip-locked.md) | Read when you wonder why a relay novel has writer, novel, turn and sentence tables and picks a novel with SKIP LOCKED, or want to change either. |
| [0009 소설을 쓴 사람은 계정 없이 쿠키로만 알아본다](adr/0009-writer-cookie-without-account.md) | Read when you wonder why a writer of a relay novel is only a cookie with no account or way back, or want to add sign-in or recovery. |
| [0010 화면과 서버는 Vercel 한 프로젝트에, 데이터베이스는 Neon 싱가포르에 둔다](adr/0010-vercel-services-and-neon.md) | Read when you wonder why the screens and the API server run in one Vercel project with a Neon database in Singapore, or want to move either. |
| [0011 신고는 문장의 상태로만 남기고, 운영자는 SQL로 처리한다](adr/0011-report-as-a-state-of-the-sentence.md) | Read when you wonder why a report is only a state of the sentence with no table of reports, or why the operator works with SQL and what is removed is really gone, or want to change either. |
