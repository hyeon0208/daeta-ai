# report-and-hide 진행 기록

- 2026-12-26 task: T-006
- 2026-12-26 reviewers: default (by hyeonjun)
- 2026-12-26 risky: 데이터베이스 변경, 남의 글을 가리는 권한
- 2026-12-26 인터뷰 생략: 누가, 왜, 무엇이 성공인지 정책과 사람의 답에서 정했다
- 2026-12-26 decision: 신고 한 번이면 가림, 쓰는 화면에서도 신고, 운영자 처리는 Neon에서 직접 (by hyeonjun)
- 2026-12-26 review: plan 2 reviewers, 18 findings, 겹치는 것 포함 (`cross-review.md`대로 고침, 두 가지는 사람에게)
- 2026-12-26 approved: intent and acceptance (6 items) by hyeonjun
- 2026-12-26 approval: 되돌리기 어려운 결정, 신고는 횟수를 세지 않고 문장의 상태 칸으로 남긴다
- 2026-12-26 approval: 되돌리기 어려운 결정, 지운 문장과 소설은 되살릴 수 없게 지운다
- 2026-12-26 approval: 신고 기능을 T-008보다 먼저 공개하고 T-008을 바로 잇는다
- 2026-12-26 approved: implementation plan by hyeonjun
- 2026-12-26 approval: design report-and-hide
- 2026-12-26 읽은 문서: relay-novel, deployment, branch-members, round-screens, question-round, PRODUCT, PLAN, GLOSSARY
- 2026-12-26 iteration 1: 시험 31개가 실패하는 것을 보고 커밋한 뒤 구현. 서버 전체 시험, 화면 시험 241개, `npm run check` 통과 (human interventions: 0)
- 2026-12-26 review: code 3 reviewers, 17 findings, 겹치는 것 포함 (모두 고침, `cross-review.md`)
- 2026-12-26 iteration 2: 검토에서 나온 문제를 시험 6개로 재현한 뒤 고침. 서버 전체 시험, 화면 시험 244개 통과. PostgreSQL 18과 실제 브라우저 확인은 아직 (human interventions: 0)
