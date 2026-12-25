# first-round-screen 진행 기록

- 2026-12-25 task: T-005
- 2026-12-25 reviewers: 1 (by 자율 작업, 시작 화면에서 승인)
- 2026-12-25 인터뷰 생략: 누가, 왜, 성공 기준이 `product/features/first-round/intent.md`에 있다
- 2026-12-25 review: plan 1 reviewers, 9 findings (9 fixed)
- 2026-12-25 decision: 화면은 첫 화면을 서버가 그리고 그 뒤에는 같은 주소 아래의 JSON을 5초마다 읽는다 — `router.refresh()`는 실패하면 페이지를 옮겨 쓰던 글을 잃는다 (by 자율 작업)
- 2026-12-25 decision: 구성원 표 쿠키는 5초 읽기가 성공한 응답에서 30일로 늘린다 — 서버가 받아 준 표만 늘어나고 구경만 한 사람도 자리를 지킨다 (by 자율 작업)
- 2026-12-25 decision: 쓰던 질문과 답은 그 탭에 남기고, 답이 나왔거나 닫힌 질문이면 답 초안을 지운다 — 메신저 안 브라우저가 페이지를 다시 열어도 잃지 않고, 남은 초안이 대타를 드러내지 않는다 (by 자율 작업)
- 2026-12-25 decision: 맞히기와 먼저 공개하기만 한 번 더 묻고 대타 서기는 한 번에 선다 — 앞의 둘은 되돌릴 수 없고, 대타는 먼저 누른 사람이 된다 (by 자율 작업)
- 2026-12-25 decision: 공개 뒤에는 모두에게 같은 문장을 보이고 대타 본인을 따로 가리지 않는다 — 응답으로는 고르지 않은 사람과 구별되지 않는다 (by 자율 작업)
- 2026-12-25 decision: 색이 거의 없는 AI 채팅에 밝은 화면 하나, 공개되는 순간에만 이름표가 뒤집히며 색이 나온다 — 핵심 흐름의 한 문장을 모양으로 옮겼다 (by 자율 작업)
- 2026-12-25 decision: 빌드한 화면 서버를 가짜 API에 붙여 보는 검사를 `npm run check`에 넣고, 네 사람 한 판은 이번에 손으로 확인한다 — 새는 것은 되돌릴 수 없고, 브라우저 시험은 새 라이브러리와 PostgreSQL이 필요해 T-010에서 정한다 (by 자율 작업)
- 2026-12-25 decision: 첫 화면에서 "API 상태"를 빼고 `features/health` 코드와 시험은 남긴다 — 시험 삭제는 사람이 정한다 (by 자율 작업)
- 2026-12-25 approved: intent and acceptance (9 items) by 자율 작업
- 2026-12-25 approval: design first-round-screen by 자율 작업 (`frontend/design/first-round-screen/index.html`, 상태 26개)
