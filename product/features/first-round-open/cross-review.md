## Review (plan) 2026-12-25 11:42 first-round-open

Reviewers: 1 (size normal, range 1 from the autonomous run's start screen)

### Lineup

| Seat | Perspectives | Persona | By | Note |
|---|---|---|---|---|
| bugs-1 | bugs, fresh, goal, structure, security, tests | senior developer (backend or frontend, by the files changed) | Claude sub-agent |  |

### Opinions

No outside model answered here; the Claude sub-agents report to the leader.

### Leader decision

<!-- The leader checks every point itself (no majority vote). Fix in the plan what the plan can answer; put what needs the person's decision, with a recommended answer, into the grilling questions (pmx-grill). -->

| Point (seat) | Decision | Reason |
|---|---|---|
| 1. 로그 기준이 테스트 설정(바인딩 TRACE)과 부딪힌다 (bugs-1) | 받아들임 | 운영과 같은 로그 수준에서 전체를 모은다고 기준에 적었다 |
| 2. 예상 못 한 오류의 로그 기준이 없다 | 받아들임 | 데이터베이스 오류를 일으키는 단계를 넣고, 오류 문장은 남기지 않기로 했다 |
| 3. 표를 만드는 SQL을 확인하지 않는다 | 받아들임 | 쓰고 버리는 PostgreSQL에서 한 번 확인하고 기록한다. 매번 도는 시험은 T-010 |
| 4. 정했지만 기준에 없는 것 | 받아들임 | 보이지 않는 글자, 거절 순서, 404·405, getBranch의 BRANCH_NOT_FOUND를 단계로 넣었다 |
| 5. 개인정보 검사가 맞춘 뒤의 글을 보는지 | 받아들임 | NFKC와 보이지 않는 글자 제거 뒤에 본다 |
| 6. 앞뒤 공백을 뺀 뒤 글자 수를 세기 | 일부 | 약속의 maxLength가 보낸 값 기준이다. 화면이 먼저 공백을 뺀다고 적었다. 세는 단위도 적었다 |
| 7. 동시에 같은 닉네임 | 받아들임 | 기준에 넣었다 |
| 사람 1. 닉네임과 지점 이름의 보관 기간 | T-009로 | 이 작업을 막지 않는다. 추천(지점 전체 30일)과 함께 사람이 확인할 것에 적었다 |
| 사람 2. Jackson 3용 Kotlin 모듈 | 넣지 않음 | `pmx-auto decide` 세 관점은 모두 추가였다. 만들어 보니 모듈 없이도 모든 기준이 통과해, 사람 승인이 필요한 라이브러리를 늘리지 않았다 |
| decide: 들어오기가 이미 들어온 사람의 표를 먼저 확인하기 (세 관점 모두) | 화면에서 | 약속에서 joinBranch는 표를 받지 않는다. T-005가 쿠키를 보고 지점으로 보낸다 |
| decide: 구분 기호 없는 지역 번호는 막지 않기, 050과 외국인등록번호 넣기 | 받아들임 | 질문과 답에도 쓰므로 평범한 숫자를 덜 막는다 |
| 대안: T-003과 T-004를 묶기 | 지금대로 | 검토자도 나누는 쪽을 권했다 |

