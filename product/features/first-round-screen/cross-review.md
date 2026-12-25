## Review (plan) 2026-12-25 16:23 first-round-screen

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
| 1. 들어올 때 만 14세 확인이 없다 (bugs-1) | 받아들임 | `join-from-any-link`에 체크 단계를 넣고 "닉네임만 정하면"이라는 설명을 뺐다 |
| 2. 남은 답 초안이 대타를 드러낸다 | 받아들임 | 답이 나왔거나 닫힌 질문을 읽으면 지운다. 답을 보낸 뒤 대타에게만 보이는 알림이 없는지도 기준에 넣었다 |
| 3. 공개 화면이 맞힌 사람 예시뿐이다 | 받아들임 | `myGuessCorrect`가 null인 사람(대타 본인, 고르지 않은 사람)과 `counted`가 false인 사람을 넣었다. 본인을 가리지는 않는다(decide 5) |
| 4. 답 쓰기의 거절, 1000자, LF, 개인정보 안내 | 받아들임 | `substitute-writes`, `ask-like-ai-chat`에 넣었다. 거절 뒤 다시 읽기는 `screens-stay-in-step`에 넣었다 |
| 5. JSON 읽기의 주소와 저장 금지 | 받아들임 | 주소는 `/b/{초대 코드}` 아래, `no-store`를 기준에 넣었다 |
| 6. 장애 때 로그가 쏟아진다 | 받아들임 | 이어서 실패하면 10초, 20초, 40초로 늦추고 API는 8초까지 기다린다 |
| 7. 파일 여러 개를 준 verify는 일부가 없어도 통과한다 | 받아들임 | 실패하는 시험 커밋에 모든 파일을 넣고 파일마다 실패하는지 본다 |
| 8. 비동기 Server Component의 시험 | 받아들임 | 무엇을 보일지 정하는 동기 컴포넌트(`BranchEntrance`, `QuestionEntrance`, `JoinEntrance`)를 시험한다 |
| 9. 디자인 페이지가 계획에 없다 | 받아들임 | 결정 절의 첫 줄에 넣었다 |
| 사람 1. 네 사람 한 판의 자동 확인 | decide 7 | (나) 빌드한 서버를 보는 검사를 저장소에 넣고, 네 사람 한 판은 이번에 손으로 |
| 사람 2. 메신저 안 브라우저 | (가) 안내 문구만 | T-002에서 정했다. 바꿀 조건(10곳 중 2곳)을 범위 밖에 적었다 |
| 대안: 지난 질문 목록을 뒤로 미루기 | 지금대로 | 링크를 놓친 사람이 돌아올 길이 없어진다. 검토자도 권하지 않았다 |
| decide 1~8 (user, tech, risk) | 1~6과 8은 (가), 7은 (나) | 세 관점이 같다. 아래 표에 버린 선택지를 적는다 |
| decide 조건: 거절된 읽기는 멈춘다, 쿠키 속성은 처음과 같게, 저장소가 막혀도 돈다 | 받아들임 | 기준과 결정 절에 넣었다 |
| decide 조건: "어디에도 없음"은 틀린 합격 기준 | 받아들임 | 표는 `Set-Cookie`에만, 로그에는 네 가지 모두 없음, 구성원이 아닌 사람의 응답에는 닉네임과 글이 없음으로 나눴다 |
| decide 2의 걱정: 늦게 온 읽기가 새 표를 덮는다 | 남김 | 옛 표로 읽기에 성공한 직후 그 표가 못 쓰게 되고 새 표를 받아야 생긴다. 지금은 표를 못 쓰게 만드는 기능이 없다. 내보내기(T-006)에서 다시 본다 |

#### decide에 물은 것

| 질문 | 고른 것 | 버린 것 |
|---|---|---|
| 1. 5초마다 읽는 방법 | 같은 주소 아래의 JSON | `router.refresh()`: 실패하면 페이지를 통째로 옮겨 쓰던 글을 잃는다 |
| 2. 쿠키를 늘리는 곳 | 5초 읽기가 성공한 응답 | proxy: 못 쓰게 된 표가 새 표를 덮는다. Server Action만: 구경만 한 사람은 30일 뒤 자리를 잃는다 |
| 3. 쓰던 글 | 그 탭의 sessionStorage | 저장 안 함: 메신저가 페이지를 다시 열면 없어진다 |
| 4. 확인 단계 | 맞히기와 먼저 공개만 한 번 더 | 대타 서기도 묻기: 묻는 사이에 자리를 뺏긴다. 모두 한 번에: 되돌릴 수 없다 |
| 5. 공개 뒤 대타 본인 | 가리지 않고 모두에게 같은 문장 | `getBranch`를 더 부르기, API에 필드 더하기: 본인은 자기 닉네임으로 안다 |
| 6. 모양 | 색이 거의 없는 채팅, 밝은 화면 하나 | 어두운 화면도 지금: 지인 시험 뒤에 정한다 |
| 7. 매번 보는 검사 | 빌드한 서버와 가짜 API | 손으로만: 뒤 작업이 새게 해도 모른다. Playwright: 새 라이브러리와 PostgreSQL이 CI에 필요하다(T-010) |
| 8. `features/health` | 첫 화면에서만 뺀다 | 지우기: 시험 삭제는 사람이 정한다 |

