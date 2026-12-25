# public-deploy 진행 기록

- 2026-12-26 task: T-010
- 2026-12-26 reviewers: default (by hyeonjun)
- 2026-12-26 risky: 비밀값, 데이터베이스, 공개 배포
- 2026-12-26 인터뷰 생략: 누가, 왜, 무엇이 성공인지 대화에서 정했다 ("버셀 배포까지 쭉", "바로 공개하자")
- 2026-12-26 시험: CPU 1개, 메모리 2GB에서 서버가 깨는 시간. 지금 이미지 16.9초, 가벼운 JVM 설정 9.5초, AOT 캐시 3.6~3.9초 (세 번)
- 2026-12-26 review: plan 2 reviewers, 21 findings, 겹치는 것 포함 (`cross-review.md`대로 고침, 세 가지는 사람에게)
- 2026-12-26 approved: intent and acceptance (4 items) by hyeonjun
- 2026-12-26 approval: 되돌리기 어려운 결정, 데이터베이스를 Neon 싱가포르에
- 2026-12-26 approval: Vercel의 Beta 기능(여러 서비스, 컨테이너)을 쓴다
- 2026-12-26 approval: 공개하면 바로 널리 알린다. 나쁜 글은 하루 한 번보다 자주 직접 살핀다
- 2026-12-26 approved: implementation plan by hyeonjun
- 2026-12-26 iteration 1: 시험 네 개가 실패하는 것을 보고 커밋한 뒤 구현. 화면 시험 229개, 서버 시험, `npm run check` 통과
- 2026-12-26 손 확인: 만든 이미지를 CPU 1개, 2GB로 띄워 암호화를 켠 새 PostgreSQL 18에 붙임. 표 세 개 적용, 연결 5개 모두 TLS 1.3, 80번에서 답함, API 문서 주소는 404. 깨는 시간 2.9~4.2초 (네 번)
- 2026-12-26 손 확인: 나쁜 글을 가리는 SQL을 돌리면 다음 사람 화면에 바로 "(지운 문장)"이 나온다
- 2026-12-26 review: code 2 reviewers, 13 findings, 9 accepted (`cross-review.md`)
- 2026-12-26 iteration 2: 검토에서 나온 것을 고침. 이미지를 다시 만들어 깨는 시간 2.3~3.0초 (네 번), `npm run check`와 서버 시험 통과
- 2026-12-26 self-correct: nothing due
- 2026-12-26 re-review: CLEAR (content:c3613c56bbf0)
