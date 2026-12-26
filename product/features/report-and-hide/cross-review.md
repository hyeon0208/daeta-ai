## Review (plan) 2026-12-26 13:25 report-and-hide

Reviewers: 2 (size normal, range default, risky: backend/src/main/resources/db/migration/V4__report_sentence.sql)

### Lineup

| Seat | Perspectives | Persona | By | Note |
|---|---|---|---|---|
| bugs-1 | bugs, goal, security | senior developer (backend or frontend, by the files changed) | Claude sub-agent | replaced Codex subscription: codex exit 1: Error: failed to initialize in-process app-server client: Failed to synchronize managed preferences |
| fresh-2 | fresh, structure, tests | chief architect | Claude sub-agent |  |

### Opinions

No outside model answered here; the Claude sub-agents report to the leader.

### Leader decision

<!-- The leader checks every point itself (no majority vote). Fix in the plan what the plan can answer; put what needs the person's decision, with a recommended answer, into the grilling questions (pmx-grill). -->

| Point (seat) | Decision | Reason |
|---|---|---|
| 완성작 신고에 제한이 없다 (둘 다) | 사람에게 묻는다 | T-008과의 순서는 사람이 정한다 |
| 신고 기록을 칸으로 둘지 표로 둘지 (fresh-2) | 사람에게 묻는다 | 되돌리기 어렵다. 추천은 상태 칸 |
| 알림이 없어 멈춘 소설을 모른다 (bugs-1) | 일부 받음 | 하루 한 번보다 자주 본다는 결정이 있다. 신고 목록 보기를 문서에 넣고 알림은 T-014 |
| 한꺼번에 되살리면 나쁜 글이 면제된다 (둘 다) | 받음 | `NONE`으로 되돌린다 |
| 소설 삭제와 쓰기가 겹친다 (둘 다) | 받음 | 소설을 먼저 잠그고 `TURN_ENDED`로 답한다 |
| 앞 버전으로 되돌리면 가린 글이 보인다 (둘 다) | 받음 | 되돌리기 전 명령을 문서와 기준에 넣음 |
| 신고 직후 배정되는 틈 (fresh-2) | 받음 | `held_until`을 신고 시각에서 5분 뒤로 다시 적는다 |
| 자기 문장 뒤 이어 쓰기 (bugs-1) | 받음 | 지우는 명령이 `last_writer_id`도 바꾼다 |
| 가린 글을 보는 응답이 빠졌다 (둘 다) | 받음 | 기준에 더함 |
| 쓰는 화면의 되살린 문장, 첫 문장 (bugs-1) | 받음 | 다른 소설만 준다 |
| 손으로 지운 글 (둘 다) | 받음 | V4에서 `REMOVED`로 옮긴다 |
| V4를 매번 확인하지 않는다 (둘 다) | 일부 받음 | PostgreSQL 18에서 직접 돌려 기록하고, 매번은 T-014 |
| 복원 이력, 응답을 못 받은 신고, PRODUCT.md (bugs-1) | 받음 | 문구와 결정에 넣음. PRODUCT.md는 승인 뒤 고친다 |

### Fresh start decision

<!-- The fresh-start seat gives alternatives, not fixes. For each, pick one: keep (go on as planned), change now, or next task (write it in TASKS.md), and the reason. -->

| Alternative | Choice | Reason |
|---|---|---|
| 완성작 신고와 운영자 명령만 먼저 | keep | 쓰는 화면 신고는 사람이 정했다 |

## Review (code) 2026-12-26 14:12 report-and-hide

Reviewers: 3 (size large, range default, risky: backend/src/main/resources/db/migration/V4__report_sentence.sql)

### Lineup

| Seat | Perspectives | Persona | By | Note |
|---|---|---|---|---|
| bugs-1 | bugs, structure, screen | senior developer (backend or frontend, by the files changed) | Claude sub-agent |  |
| fresh-2 | fresh, security | chief architect | Claude sub-agent | replaced Codex subscription: codex exit 1: Error: failed to initialize in-process app-server client: Failed to synchronize managed preferences |
| goal-3 | goal, tests | senior product manager (PM) | Claude sub-agent |  |

### Opinions

No outside model answered here; the Claude sub-agents report to the leader.

### Leader decision

<!-- The leader checks every point itself and writes accepted or rejected with the reason. No majority vote. -->

| Point (seat) | Decision | Reason |
|---|---|---|
| 앞 문장이 지워진 뒤 신고하면 보지 않은 문장이 가려진다 (bugs-1, goal-3) | 받음 | 문장을 지우는 명령이 열린 자리도 끝낸다. 서버는 소설을 잠근 뒤 자리를 읽는다. 시험으로 재현 |
| 자리를 잡은 사람이 자기 문장 뒤에 쓸 수 있다 (fresh-2, goal-3) | 받음 | 위와 같은 고침. 시험으로 재현 |
| 문장 지우기 명령의 잠금 순서가 서버와 반대다 (셋 다) | 받음 | 소설을 먼저 잠근다. PostgreSQL 18에서 두 세션으로 확인한다 |
| 되돌리기 전 명령이 마지막으로 쓴 사람을 고치지 않는다 (goal-3) | 받음 | 같은 트랜잭션에서 고친다. 시험으로 재현 |
| 되돌리는 사이 온 신고, 멀쩡한 글도 지워짐 (fresh-2) | 받음 | 먼저 목록을 보고, 배포를 바꾼 직후 한 번 더 돌리라고 적음 |
| V4가 마지막으로 쓴 사람을 고치지 않는다 (bugs-1) | 받음 | V4에 더함 |
| 앞선 신고의 오류가 다른 문장에 뜬다 (bugs-1) | 받음 | 고르거나 취소하면 지운다. 시험으로 재현 |
| 취소하거나 신고한 뒤 초점이 사라진다 (bugs-1) | 받음 | 고른 문장, 신고 버튼, 안내 문구로 옮긴다. 시험으로 재현 |
| 쓰는 화면의 "바로 가려지고"가 늘 맞지는 않다 (bugs-1, goal-3) | 받음 | 이미 확인한 것이 아니면 가려진다고 고치고 사람에게 알린다 |
| V4를 돌리는 시험이 없고 PostgreSQL 기록이 없다 (goal-3) | 받음 | PostgreSQL 18에서 돌려 기록하기 전에는 작업을 끝내지 않는다. 매번 돌리는 것은 T-014 |

### Fresh start decision

<!-- The fresh-start seat gives alternatives, not fixes. For each, pick one: keep (go on as planned), change now, or next task (write it in TASKS.md), and the reason. -->

| Alternative | Choice | Reason |
|---|---|---|
| 운영자 명령을 데이터베이스 함수로 | keep | H2로 시험할 수 없다. 매번 PostgreSQL로 시험하게 되면(T-014) 다시 본다 |
| 책장도 상태로 응답 | keep | 책장 응답의 모양을 바꾸지 않아도 뜻이 통한다 |

### Re-review 2026-12-26

같은 검토자 3명이 고친 코드를 다시 읽었다. 셋 다 CLEAR, 막을 문제는 없다. 작은 지적은 이렇게 정했다.

| Point (seat) | Decision | Reason |
|---|---|---|
| T-014에 V4와 운영자 명령을 매번 돌리는 일이 없다 (goal-3) | 받음 | `TASKS.md`에 더함 |
| 쓰는 화면에서 신고가 끝나거나 거절되면 초점이 사라진다 (bugs-1) | 다음 작업 | 글과 이유는 화면에 나온다. 거절 안내를 만드는 T-008에 적음 |
| 되돌리기 전 명령은 열린 자리를 끝내지 않는다 (fresh-2, goal-3) | keep | 배포를 바꾼 직후에만 생기고 가린 글은 새지 않는다 |
| 앞쪽 문장을 지워도 쓰던 자리가 끝난다 (bugs-1) | keep | 문서에 적은 동작이고 쓰던 글은 남는다 |
| 고치기 전 V4를 적용한 데이터베이스는 뜨지 않는다 (fresh-2) | keep | 그 V4는 어디에도 배포하지 않았다 |
