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

