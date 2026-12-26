# Tasks

승인된 `product/PRODUCT.md`와 `PLAN.md`를 작업으로 나눈다. 스킬은 `SKILLS.md`에서 고른다. 절 제목과 `-> verify:` 같은 필드 이름은 `scripts/verify`가 읽으므로 영어로 둔다. In Progress에는 한 번에 하나만 두고, 있으면 Stop hook이 세션 종료 전에 `scripts/verify`를 돌린다. `files:`에는 작업이 바꿀 폴더와 파일을 쉼표로 나눠 적는다. `scripts/pmx-session plan`이 `depends:`와 함께 보고 병렬로 해도 되는 작업을 찾는다.

```md
- [ ] T-010 [backend] 주문 API 추가 -> depends: T-002 -> files: backend/orders/ -> verify: `scripts/verify` -> feature: orders -> skill: pmx-run -> commit: feat(be): 주문 API
```

## Planned

- [ ] T-007 [backend] 공개 직후: 위기 표현이 보이면 상담 창구 안내 -> depends: T-013 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat: 상담 창구 안내
- [ ] T-008 [backend] 공개 직후: 자동 프로그램의 반복 요청 막기 (쿠키를 지우면 새 사람이 되어 혼자 이어 쓰거나 넘기기 제한을 피하는 것도 줄인다. 거절 안내를 만들 때, 쓰는 화면에서 신고가 끝나거나 `REPORT_LIMIT`로 거절된 뒤 키보드 초점이 사라지는 것도 고친다) -> depends: T-013 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat(be): 반복 요청 제한
- [ ] T-009 [backend] 공개 뒤 30일 안에: 마지막 방문 30일 뒤 누가 썼는지 잇는 정보 지우기 (`sentence`, `turn`, `novel.last_writer_id` 세 곳을 함께 지운다. `turn.writer_id`는 지금 비울 수 없다. 쓰는 중인 소설에서 지우면 완성할 때 세는 지은이 수가 틀리므로 어떻게 셀지 정한다. `docs/adr/0008-relay-novel-tables-and-skip-locked.md`) -> depends: T-013 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat(be): 30일 뒤 삭제
- [ ] T-014 [infra] 공개 뒤: 동시에 누르는 시험을 PostgreSQL에서 매번 돌리기(있던 소설을 나눠 주는지, 시계를 마이크로초로 읽기), 표 변경(V4부터)과 `docs/topics/deployment.md`의 운영자 명령도 PostgreSQL에서 매번 돌리기, 로그 오래 모으는 곳과 알림, 문장이 빠진 로그(`docs/adr/0004-omit-log-messages-at-one-output.md`)로 알 수 없는 상태를 볼 지표, 두 사람이 한 편을 완성하는 것을 브라우저로 매번 돌릴지, 쓰지 않는 `frontend/src/features/health`와 그 시험을 지울지 정하기 -> depends: T-010 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat: 운영 준비
- [ ] T-011 [backend] 이용자가 첫 문장 쓰기, 완성작에 "웃겨요" -> depends: T-013 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: feat: 첫 문장 쓰기와 웃겨요
- [ ] T-012 [backend] 공개 직후: 예전 놀이(지점, 질문, 대타, 맞히기)의 코드, 시험, 표, 화면, 주제 문서 걷어 내기 (승인된 기준과 시험을 지우므로 사람 승인이 필요하다. 그때까지 닉네임을 받는 API는 밖에서 부를 수 없게 서버를 화면 서버 뒤에만 둔다) -> depends: T-013 -> verify: 기획 때 `acceptance.json` -> skill: pmx-run -> commit: refactor: 예전 놀이 걷어 내기

## In Progress

## Completed

- [x] T-006 [backend] 공개 직후: 완성작과 문장 신고, 신고되면 가리기, 운영자의 소설 삭제 -> depends: T-013 -> files: backend/src/main/resources/db/migration/V4__report_sentence.sql, backend/src/main/kotlin/com/example/daetaai/novel/, backend/src/test/kotlin/com/example/daetaai/novel/, backend/openapi.json, frontend/src/features/novel/, frontend/src/shared/api/, frontend/design/, docs/, product/ -> verify: `product/features/report-and-hide/acceptance.json` -> feature: report-and-hide -> skill: pmx-run -> commit: feat: 신고와 가리기
- [x] T-010 [infra] 공개 배포: Vercel 한 프로젝트에 화면과 숨긴 서버, Neon 데이터베이스 -> depends: T-013 -> files: vercel.json, backend/Dockerfile, backend/src/main/resources/application-vercel.yml, backend/src/test/, frontend/vercel.test.ts, frontend/src/shared/api/, .env.example, PLAN.md, product/PRODUCT.md, docs/, product/features/, TASKS.md -> verify: `product/features/public-deploy/acceptance.json` -> feature: public-deploy -> skill: pmx-run -> commit: feat: Vercel 공개 배포
- [x] T-013 [backend] 다음 문장의 첫 기능: 앞 문장만 보고 이어 쓰고 완성작을 소설책처럼 읽기 -> files: backend/, frontend/, product/, docs/topics/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `product/features/relay-novel/acceptance.json` -> feature: relay-novel -> skill: pmx-run -> commit: feat: 앞 문장만 보고 이어 쓰는 소설
- [x] T-005 [frontend] 화면: 지점 열기부터 정체 공개까지 AI 채팅 모양 화면 (폼으로 보낸 줄바꿈은 CRLF 두 글자로 세어 화면의 300자가 거절되므로 보내기 전에 LF로 바꾼다. getQuestion의 INVALID_REQUEST와 BAD_REQUEST는 없는 질문처럼 보여 준다) -> depends: T-004 -> files: frontend/, product/features/first-round-screen/, docs/topics/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `product/features/first-round/criteria/T-005.json` 초안을 옮긴 `acceptance.json` (계획: `product/features/first-round/implementation.md`) -> feature: first-round-screen -> skill: pmx-run -> commit: feat(fe): 첫 판 화면
- [x] T-004 [backend] 서버: 질문, 대타 서기, 답변, 맞히기, 정체 공개 -> depends: T-003 -> files: backend/, frontend/src/shared/api/schema.d.ts, product/features/first-round/implementation.md, product/features/first-round-play/, docs/topics/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `product/features/first-round/criteria/T-004.json` 초안을 옮긴 `acceptance.json` (계획: `product/features/first-round/implementation.md`) -> feature: first-round-play -> skill: pmx-run -> commit: feat(be): 질문부터 정체 공개까지
- [x] T-003 [backend] 서버: 지점 열기와 링크로 들어오기 -> depends: T-002 -> files: backend/, product/features/first-round/implementation.md, frontend/src/shared/api/schema.d.ts, product/features/first-round-open/, docs/topics/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `product/features/first-round/criteria/T-003.json` 초안을 고쳐 옮긴 `acceptance.json` (계획: `product/features/first-round/implementation.md`) -> feature: first-round-open -> skill: pmx-run -> commit: feat(be): 지점 열기와 들어오기
- [x] T-002 [docs] 첫 기능 기획(`pmx-plan`) -> depends: T-001 -> files: product/features/first-round/, docs/adr/, docs/INDEX.md, TASKS.md -> verify: `scripts/verify` -> feature: first-round -> skill: pmx-plan -> commit: feat: 첫 기능 기획과 API 약속
- [x] T-001 [docs] 제품 정책과 사용자 흐름 확정 -> verify: 사람이 `product/PRODUCT.md` 승인, 이어서 `pmx-fit`으로 전문가 가이드를 서비스에 맞춤 -> commit: feat: 제품 정책
