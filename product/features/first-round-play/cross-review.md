## Review (plan) 2026-12-25 13:04 first-round-play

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
| 1. `implementation.md`, 0002와 `reveal_at`, `asked_at`이 다르다 (bugs-1) | 받아들임 | 이 작업에서 `implementation.md`를 고치고 `docs/adr/0005`를 쓴다 |
| 2. 공개된 뒤 공개 시각이 움직일 수 있다 | 받아들임 | GUESSING일 때만 당긴다. `reveal-three-ways`에 다시 불러도 같다는 단계를 넣었다 |
| 3. CLOSED와 WAITING의 거절이 기준에 없다 | 받아들임 | `seat-and-answer`, `guess-once`, `reveal-three-ways`에 넣었다 |
| 4. 이모지, 글자 수 세는 때 | 받아들임 | 보낸 그대로 저장한다고 기준에 넣었다. 글자 수는 닉네임과 같이 보낸 그대로 센다 |
| 5. 한 응답에 시각이 둘 | 받아들임 | 요청마다 한 번 읽는다고 결정에 적었다 |
| 6. 인덱스 | 받아들임 | 지점과 질문 시각 인덱스를 둔다 |
| 7. 비밀 기준의 문구 | 받아들임 | 아직 고르지 않은 사람끼리, 후보와 myMemberId만 다르다고 고쳤다 |
| 8. 마지막 맞히기와 먼저 공개가 겹칠 때 | 받아들임 | `reveal-three-ways`에 넣었다 |
| 사람 1. 30일 삭제의 단위 | T-009로 | 이 작업을 막지 않는다. 추천(지점 전체)을 intent의 "사람이 확인할 것"에 적었다 |
| decide 1~4 (user, tech, risk) | 모두 (가) | 세 관점이 같다. 공개 시각 하나, 닫힌 질문의 답은 SEAT_LOST, 여러 질문의 대타 허용, 점수는 데이터베이스에서 전부 |
| decide 3의 근거 | 고침 | 거절은 본인만 보므로 정체가 샌다는 이유는 약하다. 정책에 제한이 없고 답할 사람이 모자란다는 이유로 바꿨다 |
| 대안: 공개 시간을 24시간 하나로 | 지금대로 | `PRODUCT.md`가 세 가지를 정했다. 검토자도 권하지 않았다 |

