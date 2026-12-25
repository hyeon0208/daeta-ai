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

## Review (code) 2026-12-26 03:09 public-deploy

Reviewers: 2 (size normal, range default, risky: 비밀값, 데이터베이스, 공개 배포)

### Lineup

| Seat | Perspectives | Persona | By | Note |
|---|---|---|---|---|
| bugs-1 | bugs, goal, security, screen | senior developer (backend or frontend, by the files changed) | Claude sub-agent |  |
| fresh-2 | fresh, structure, tests | chief architect | Claude sub-agent | replaced Codex subscription: codex exit 1: Error: thread/start: thread/start failed: error creating thread: failed to load AGENTS.md instructions for environment `local`: fs sandbox helper failed with status exit status: 71: sand |

### Opinions

No outside model answered here; the Claude sub-agents report to the leader.

### Leader decision

<!-- The leader checks every point itself and writes accepted or rejected with the reason. No majority vote. -->

| Point (seat) | Decision | Reason |
|---|---|---|
| 깨우기 캐시가 쓰이는지 검사하지 않는다 (tests) | 받음 | 빌드가 캐시를 켜 보고 못 쓰면 실패한다. JVM 설정은 한곳에 뒀다. GC, 메모리 설정, 다른 jar, 깨진 파일 네 가지로 실패를 확인 |
| 값이 빠졌을 때 로그 설명과 시험 이름이 사실과 다르다 (bugs, tests) | 받음 | 문서에 실제로 보이는 줄을 적고 시험 이름을 고침 |
| 공개 전 확인 두 가지가 남았다 (bugs, structure) | 받음 | PR 맨 위에 병합 전 할 일로 적음. 답은 사람이 정한다 |
| 빗금 처리가 한 곳에만 있다 (fresh) | 받음 | `baseUrl()`로 옮김 |
| 디자인 문구, PRODUCT의 "지운다", 작업 목록 파일 (screen, structure) | 받음 | 맞춤 |
| 개발 실행 때 AOT 오류 줄 (bugs) | 받음 | 주제 문서에 적음 |
| 와일드카드 때문에 서버 시험을 모두 돌린다 (structure) | 거절 | 승인된 명령이고 20초 더 걸릴 뿐이다 |
| 25초 시험이 두 벌이고 상수만 본다 (tests) | 거절 | 기다리는 것은 브라우저 표준 기능이 한다. 있던 시험은 지우지 않는다 |
| 한 번 눌러 최대 75초 (bugs) | 거절 | 첫 호출이 서버를 깨우면 다음 호출은 바로 답한다. 공개 뒤 실제 시간을 재고 정한다 |

### Fresh start decision

<!-- The fresh-start seat gives alternatives, not fixes. For each, pick one: keep (go on as planned), change now, or next task (write it in TASKS.md), and the reason. -->

| Alternative | Choice | Reason |
|---|---|---|
| 지금 구조 그대로 | 그대로 | 다시 시작해도 같게 만든다는 의견 |

