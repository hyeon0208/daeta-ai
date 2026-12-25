## Review (plan) 2026-12-25 23:26 relay-novel

Reviewers: 2 (size normal, range default, risky: 새 데이터베이스 표와 동시에 쓰는 자리)

### Lineup

| Seat | Perspectives | Persona | By | Note |
|---|---|---|---|---|
| bugs-1 | bugs, goal, security | senior developer (backend or frontend, by the files changed) | Claude sub-agent | replaced Codex subscription: codex exit 1: Error: thread/start: thread/start failed: error creating thread: failed to load AGENTS.md instructions for environment `local`: fs sandbox helper failed with status exit status: 71: sand |
| fresh-2 | fresh, structure, tests | chief architect | Claude sub-agent |  |

### Opinions

No outside model answered here; the Claude sub-agents report to the leader.

### Leader decision

<!-- The leader checks every point itself (no majority vote). Fix in the plan what the plan can answer; put what needs the person's decision, with a recommended answer, into the grilling questions (pmx-grill). -->

| Point (seat) | Decision | Reason |
|---|---|---|
| 한 사람이 자리를 둘 잡는다 (bugs-1, fresh-2) | 받아들임 | 사람 줄을 먼저 잠그고 기준에 더했다 |
| 자리 번호와 다시 보내기 (bugs-1, fresh-2) | 받아들임 | 추측할 수 없는 번호를 두고, 다시 보내면 처음과 같이 답한다 |
| 30일 뒤 지은이 수 (bugs-1, fresh-2) | 받아들임 | 완성할 때 수를 적는다 |
| 경계값, 글자 단위, 개인정보 안내, 책장, 빠진 기준 (bugs-1, fresh-2) | 받아들임 | 기획과 기준을 고쳤다 |
| 여러 시험 파일 중 하나만 있어도 통과한다 (fresh-2) | 받아들임 | 명령을 나눴다 |
| PostgreSQL 시험을 verify에 넣기 (fresh-2) | T-010으로 | 새 도구가 필요하다. 이번에는 직접 돌려 기록한다 |
| 자리 없이 첫 화면, 넘기기, 공개 조건, 합계 지표, 링크 복사 (bugs-1) | 추천대로 초안에 넣고 사람에게 확인 | 정책과 범위가 바뀐다 |

### Fresh start decision

<!-- The fresh-start seat gives alternatives, not fixes. For each, pick one: keep (go on as planned), change now, or next task (write it in TASKS.md), and the reason. -->

| Alternative | Choice | Reason |
|---|---|---|
| 완성까지의 길이를 줄인다 | 지금 바꿈(확인 대기) | 400자. 사람이 정한 "총 길이 제한"은 지킨다 |
| 첫 문장 쓰기와 웃겨요를 미룬다 | 지금 바꿈(확인 대기) | 둘이 없어도 재미를 시험할 수 있다 |
| 예전 기능을 바로 지운다 | 다음 작업 | 검사가 막는다. 방법을 사람이 정해야 한다 |

## Review (code) 2026-12-26 01:03 relay-novel

Reviewers: 3 (size large, range default, risky: backend/src/main/kotlin/com/example/daetaai/novel/domain/WriterToken.kt)

### Lineup

| Seat | Perspectives | Persona | By | Note |
|---|---|---|---|---|
| bugs-1 | bugs, structure, screen | senior developer (backend or frontend, by the files changed) | Claude sub-agent |  |
| fresh-2 | fresh, security | chief architect | Claude sub-agent | replaced Codex subscription: codex exit 1: Error: thread/start: thread/start failed: error creating thread: failed to load AGENTS.md instructions for environment `local`: fs sandbox helper failed with status exit status: 71: sand |
| goal-3 | goal, tests | senior product manager (PM) | Claude sub-agent |  |

### Opinions

No outside model answered here; the Claude sub-agents report to the leader.

### Leader decision

<!-- The leader checks every point itself and writes accepted or rejected with the reason. No majority vote. -->

| Point (seat) | Decision | Reason |
|---|---|---|
| 다른 소설 받기나 새 문장 받기의 답이 끊기면 할 수 있는 일이 없다 (bugs, goal) | 받음 | 세 가지 보내기의 실패를 따로 기억하게 고치고 시험을 더함 |
| 자리가 끝난 이유를 늘 5분이라고 한다 (bugs) | 받음 | 이유를 나누고, 답을 못 받은 문장은 들어갔을 수 있다고 알림 |
| 보조 키를 누른 화살표에도 쪽이 넘어간다 (bugs) | 받음 | 고치고 시험을 더함 |
| 예전 초대 화면의 "새 지점 열기"가 소설 첫 화면으로 간다 (bugs) | 다음 작업 | 배포한 적이 없어 그 화면에 갈 사람이 없다. T-012에서 화면째 걷어 낸다 |
| 쓰지 않고 시간을 넘긴 소설을 같은 사람이 다시 받아 붙잡을 수 있다 (security) | 받음 | 1시간 동안 주지 않게 고치고 시험을 더함 |
| 책장만 보는 것은 방문이 아니어서 30일 뒤 책장을 잃는다 (security, goal) | 받음 | 책장을 보면 서버의 마지막 방문과 쿠키를 함께 늘림. 양쪽에 시험을 더함 |
| sentence의 쓴 사람만 비워서는 연결이 끊기지 않고, 완성 전에 지우면 지은이 수가 틀린다 (security) | 다음 작업 | 지우는 기능이 아직 없다. 지울 세 곳과 셈 문제를 T-009와 결정 기록 0008에 적음 |
| 예전 기능이 새 정책과 달리 닉네임을 받는다 (security) | 다음 작업 | 배포 전에 T-012로 걷어 내고, 배포(T-010)가 T-012를 기다리게 함 |
| 동시에 자리 받기 시험이 있던 소설을 나눠 주는지 보지 않는다 (tests) | 일부 받음 | H2로는 볼 수 없어 한계를 시험에 적고, 매번 도는 PostgreSQL 시험은 T-010에 둠. 이번에는 직접 돌려 확인 |
| 구현 계획의 쿠키 설명이 다르다 (goal) | 받음 | 계획을 고침 |

### Fresh start decision

<!-- The fresh-start seat gives alternatives, not fixes. For each, pick one: keep (go on as planned), change now, or next task (write it in TASKS.md), and the reason. -->

| Alternative | Choice | Reason |
|---|---|---|
| 사람 연결은 turn에만 두고 sentence에는 지은이 번호를 둔다 | 다음 작업 | 승인된 표를 바꾸는 일이다. 연결을 지우는 T-009에서 함께 정한다 |
| 예전 놀이를 먼저 걷어 낸다 | 다음 작업 | 승인된 시험을 지우는 일이라 사람 승인이 필요하다. T-012 |
| 배포를 막는 작업을 소설 기준으로 고친다 | 지금 바꿈 | TASKS.md의 T-006~T-012를 새 정책에 맞춤 |

