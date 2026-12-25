## Review (plan) 2026-12-25 11:25 first-round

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
| 1. T-004에 구성원 확인 기준이 없다 (bugs-1) | 받아들임 | `question-members-only`를 넣고, 호출마다 있는지 시험한다 |
| 2. 답변의 개인정보 거절 기준이 없다 | 받아들임 | `seat-and-answer`에 전화번호·이메일·주민등록번호를 넣고, 호출마다 있는지 시험한다 |
| 3. 비교기가 자료형·필수·글자 수·인증을 안 본다 | 받아들임 | 네 가지를 비교하고, 약속 사본을 망가뜨려 찾는지 시험한다 |
| 4. 결정 기록과 뒤 작업 줄이 없다 | 받아들임 | `docs/adr/0001`, `0002`는 승인 뒤 커밋에 쓰고, `TASKS.md`에 T-003~T-012를 적었다 |
| 5. 들어온 사람이 안내를 못 본다 | 받아들임 | T-005 `join-from-any-link`에 넣었다 |
| 6. `answerDueAt`이 모두에게 간다 | 받아들임 | 쓰는 중인 대타에게만 준다 |
| 7. 쿠키 수명이 없다 | 받아들임 | 30일, 활동할 때마다 연장 |
| 8. 동시성을 H2로만 확인한다 | 일부 받아들임 | 동시에 질문 두 개, 마지막 두 명의 동시 맞히기를 기준에 넣었다. PostgreSQL 필수는 Docker가 없는 곳에서 작업을 멈추게 해서 T-010(지인 시험 전)으로 적었다 |
| 9. 로그 수준·알림·지표가 없다 | 받아들임 | `implementation.md`의 운영 절. 알림은 호스팅이 정해져야 해서 T-010 |
| 10. 정책 시험이 느슨하다 | 받아들임 | 부서 이름까지 비교한다. 만 14세 거절은 T-003 기준이 본다 |
| 사람 1. 쿠키를 잃은 사람 | (가) 이번에는 두고 시험에서 본다 | `pmx-auto decide` 세 관점이 모두 (가). 이어 하기 링크가 새면 대타의 정체가 샌다 |
| 사람 2. 늦게 들어온 사람의 점수 | (나) 점수 제외, 기준은 대타가 자리에 선 때 | 세 관점이 모두 같다. 답이 공개된 때면 답을 쓰는 10분에 들어올 수 있다 |
| 대안: 약속 파일 대신 서버가 만든 OpenAPI로 얇은 한 판 | 지금대로 | 시작 화면에서 작업이 기획, 서버 둘, 화면으로 나뉘어 승인됐다. 약속이 먼저 있어야 T-005의 디자인도 앞서 볼 수 있다 |
| 대안: 단톡방에서 손으로 한 판 해 보기 | 사람에게 권함 | 코드 없이 "답이 오는가"를 본다. 자율 작업이 할 수 없는 일이다 |

