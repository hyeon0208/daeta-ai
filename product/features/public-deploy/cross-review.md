## Review (plan) 2026-12-26 02:47 public-deploy

Reviewers: 2 (size normal, range default, risky: 비밀값, 데이터베이스, 공개 배포)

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
| 배포 브랜치 규칙이 샘, prod를 켜는 방법, 암호화, 사라진 HTTPS 확인 (bugs) | 받음 | 계획과 기준을 고침 |
| 첫 방문자 오류 없음은 보장할 수 없다 (bugs) | 받음 | 10초 안이라는 잴 수 있는 목표로 바꿈 |
| 이미지를 보는 기준이 없다 (bugs, tests) | 일부 받음 | 매번 돌리기에는 무거워 캐시가 없으면 빌드가 실패하게 하고, 손으로 띄워 기록 |
| 나쁜 글을 지우는 절차, 되돌리기, 무료 한도 (bugs, structure) | 받음 | 결정에 적음 |
| prod를 바꾸면 compose가 깨진다 (structure) | 받음 | `vercel` 설정을 따로 둠 |
| 예전 화면 /b가 남는다 (structure) | 받음 | 첫 화면으로 돌림 |
| 공개 전 확인, Beta 감수, 알리는 범위 (모두) | 사람에게 | 승인 때 함께 묻는다 |
| autoMerge가 켜져 있다 (structure) | 거절 | 자율 작업(pmx-auto)에만 쓰인다. 이 작업은 사람이 병합한다 |

### Fresh start decision

<!-- The fresh-start seat gives alternatives, not fixes. For each, pick one: keep (go on as planned), change now, or next task (write it in TASKS.md), and the reason. -->

| Alternative | Choice | Reason |
|---|---|---|
| 서버를 Next.js에 합치기 | 그대로 | 다시 짜야 하고 지금 서버는 시험을 다 갖췄다 |
| 예전 놀이를 먼저 지우기 | 다음 작업 | 사람이 바로 공개하기로 함. T-012 |

