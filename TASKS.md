# Tasks

승인된 `product/PRODUCT.md`와 `PLAN.md`를 작업으로 나눈다. 스킬은 `SKILLS.md`에서 고른다. 절 제목과 `-> verify:` 같은 필드 이름은 `scripts/verify`가 읽으므로 영어로 둔다. In Progress에는 한 번에 하나만 두고, 있으면 Stop hook이 세션 종료 전에 `scripts/verify`를 돌린다. `files:`에는 작업이 바꿀 폴더와 파일을 쉼표로 나눠 적는다. `scripts/pmx-session plan`이 `depends:`와 함께 보고 병렬로 해도 되는 작업을 찾는다.

```md
- [ ] T-010 [backend] 주문 API 추가 -> depends: T-002 -> files: backend/orders/ -> verify: `scripts/verify` -> feature: orders -> skill: pmx-run -> commit: feat(be): 주문 API
```

## Planned

- [ ] T-006 [backend] 지인 시험 전: 신고하면 가리기, 지점장의 글 삭제와 내보내기 (질문을 지우면 점수도 없어지고, 응답은 질문한 사람과 대타가 구성원 목록에 있다고 본다. `docs/topics/question-round.md`. 구성원을 지우려면 question의 asker_id·substitute_id와 guess의 guesser_id·picked_id에 인덱스를 더한다. branch와 question 패키지가 서로 부르므로 지점 쪽에서 질문 서비스를 부르기 전에 방향을 정리한다. 점수에 드는지를 guess에 적을지 `docs/adr/0006-guess-table-and-summed-scores.md`. 내보낸 사람이 다시 들어올 수 있게 하면, 늦게 도착한 읽기가 새 쿠키를 옛 표로 덮지 않는지 본다) -> depends: T-005 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat: 신고와 내보내기
- [ ] T-007 [backend] 지인 시험 전: 위기 표현이 보이면 상담 창구 안내 -> depends: T-005 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat: 상담 창구 안내
- [ ] T-008 [backend] 지인 시험 전: 자동 프로그램의 반복 요청 막기 -> depends: T-005 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat(be): 반복 요청 제한
- [ ] T-009 [backend] 지인 시험 전: 마지막 활동 30일 뒤 질문과 답변 지우기 (닉네임과 지점 이름도 지울지 정하기, 추천: 지점 전체. 질문을 하나씩 지우면 점수가 줄어든다. 구성원을 가리키는 네 칸의 인덱스가 T-006에서 안 생겼으면 여기서 더한다) -> depends: T-004 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat(be): 30일 뒤 삭제
- [ ] T-010 [infra] 지인 시험 전: 호스팅, 로그 모으는 곳과 알림 정하기, 동시에 누르는 시험을 PostgreSQL에서 돌리기, 시험이 없는 두 규칙(시계를 마이크로초로 읽기, getBranch가 질문을 구성원보다 먼저 읽기)도 거기서 보기, 문장이 빠진 로그(`docs/adr/0004-omit-log-messages-at-one-output.md`)로 알 수 없는 상태(데이터베이스 연결 부족 등)를 볼 지표 정하기, 운영에서 API 문서 화면(springdoc)을 끌지 정하기, 화면 서버는 HTTPS여야 쿠키가 남고 앞단이 `x-forwarded-host`를 바꾸면 보내기가 거절되는 것 확인, 네 사람 한 판을 브라우저로 매번 돌릴지, 쓰지 않는 `frontend/src/features/health`와 그 시험을 지울지 정하기 -> depends: T-005 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat: 배포와 운영 준비
- [ ] T-011 [backend] 외부 공개 전: 운영자의 신고 처리와 지점 닫기 -> depends: T-006 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat: 운영자 도구
- [ ] T-012 [frontend] 외부 공개 전: 닉네임을 숨긴 결과 카드 저장과 공유 -> depends: T-005 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat(fe): 결과 카드

## In Progress


## Completed

- [x] T-005 [frontend] 화면: 지점 열기부터 정체 공개까지 AI 채팅 모양 화면 (폼으로 보낸 줄바꿈은 CRLF 두 글자로 세어 화면의 300자가 거절되므로 보내기 전에 LF로 바꾼다. getQuestion의 INVALID_REQUEST와 BAD_REQUEST는 없는 질문처럼 보여 준다) -> depends: T-004 -> files: frontend/, product/features/first-round-screen/, docs/topics/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `product/features/first-round/criteria/T-005.json` 초안을 옮긴 `acceptance.json` (계획: `product/features/first-round/implementation.md`) -> feature: first-round-screen -> skill: pmx-run -> commit: feat(fe): 첫 판 화면
- [x] T-004 [backend] 서버: 질문, 대타 서기, 답변, 맞히기, 정체 공개 -> depends: T-003 -> files: backend/, frontend/src/shared/api/schema.d.ts, product/features/first-round/implementation.md, product/features/first-round-play/, docs/topics/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `product/features/first-round/criteria/T-004.json` 초안을 옮긴 `acceptance.json` (계획: `product/features/first-round/implementation.md`) -> feature: first-round-play -> skill: pmx-run -> commit: feat(be): 질문부터 정체 공개까지
- [x] T-003 [backend] 서버: 지점 열기와 링크로 들어오기 -> depends: T-002 -> files: backend/, product/features/first-round/implementation.md, frontend/src/shared/api/schema.d.ts, product/features/first-round-open/, docs/topics/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `product/features/first-round/criteria/T-003.json` 초안을 고쳐 옮긴 `acceptance.json` (계획: `product/features/first-round/implementation.md`) -> feature: first-round-open -> skill: pmx-run -> commit: feat(be): 지점 열기와 들어오기
- [x] T-002 [docs] 첫 기능 기획(`pmx-plan`) -> depends: T-001 -> files: product/features/first-round/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `scripts/verify` -> feature: first-round -> skill: pmx-plan -> commit: feat: 첫 기능 기획과 API 약속
- [x] T-001 [docs] 제품 정책과 사용자 흐름 확정 -> verify: 사람이 `product/PRODUCT.md` 승인, 이어서 `pmx-fit`으로 전문가 가이드를 서비스에 맞춤 -> commit: feat: 제품 정책
