# first-round-open 진행 기록

- 2026-12-25 task: T-003
- 2026-12-25 reviewers: 1 (by 자율 작업, 시작 화면에서 승인)
- 2026-12-25 인터뷰 생략: 누가, 왜, 성공 기준이 `product/features/first-round/intent.md`에 있다
- 2026-12-25 review: plan 1 reviewers, 9 findings (7 fixed, 1 일부만, 1 T-009로)
- 2026-12-25 decision: 개인정보 거절이 글자 수보다 먼저 — 전화번호는 닉네임 10자를 넘어서, 아니면 진짜 이유를 말해 줄 수 없다 (by 자율 작업)
- 2026-12-25 decision: `tools.jackson.module:jackson-module-kotlin` 추가 — Spring Boot 4는 Jackson 3으로 JSON을 읽는데 Jackson 2용 Kotlin 모듈만 있다 (by 자율 작업)
- 2026-12-25 decision: 닉네임은 NFKC, 공백과 보이지 않는 글자 빼기, 소문자로 비교 — 다른 사람인 척하기를 막는다 (by 자율 작업)
- 2026-12-25 decision: 초대 코드는 영문과 숫자 22자 — 메신저가 링크 끝 기호를 떼지 않는다 (by 자율 작업)
- 2026-12-25 decision: 거절 순서는 입력, 없는 지점, 다 참, 같은 닉네임 — 다 찬 지점에서 닉네임을 바꾸게 하지 않는다 (by 자율 작업)
- 2026-12-25 decision: 구분 기호 없는 지역 번호와 대표 번호는 막지 않는다 — 평범한 숫자와 가릴 수 없고 T-004의 질문과 답에도 쓴다 (by 자율 작업)
- 2026-12-25 decision: 예상 못 한 오류는 종류, SQL 상태, 코드 위치만 로그에 남긴다 — 오류 문장에 닉네임과 초대 코드가 들어간다 (by 자율 작업)
- 2026-12-25 approved: intent and acceptance (6 items) by 자율 작업
- 2026-12-25 approved: implementation plan by 자율 작업 (`product/features/first-round/implementation.md`를 그대로 쓴다)
- 2026-12-25 decision: `tools.jackson.module:jackson-module-kotlin`을 넣지 않는다(위 결정을 바꿈) — 모듈 없이도 빠진 값, null, 틀린 자료형이 모두 약속대로 거절된다. 앞의 이유가 틀렸다 (by 자율 작업)
- 2026-12-25 시험이 실패할 수 있는지 확인: 잠금을 빼면 동시에 들어오기 두 시험이, 오류 문장을 남기면 로그 시험이 실패한다. 로그 시험은 H2가 한글을 코드 값으로 바꿔 적어 처음에는 새는 것을 못 봤고, 영문 닉네임으로 고쳤다
- 2026-12-25 PostgreSQL 18(쓰고 버리는 컨테이너)에 서버를 띄워 확인: 표 모양 검사 통과, 유일 조건 셋 있음, 19명에 다섯 명이 동시에 들어와 한 명만 성공, 같은 닉네임 동시 다섯 명 가운데 한 명만 성공, 데이터베이스 오류를 내도 로그에 닉네임·초대 코드·표 없음
