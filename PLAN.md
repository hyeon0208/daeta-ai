# Plan

daeta-ai의 기술·플랫폼 결정을 적는다. 제품 정책은 `product/PRODUCT.md`에 있다.

## Stack

고른 것 하나에 한 줄. 이유는 결정 기록(`docs/adr/NNNN-….md`)에 쓰고 링크한다. 버전은 `docs/reference-code/`의 기준 버전을 따른다. 데이터 책임·인증·동시성은 여기 쓰지 않고 주제 문서(`docs/topics/`, 목록은 `docs/INDEX.md`)에 쓴다.

| 분야 | 고른 것 | 버전 | 결정 기록 |
|---|---|---|---|
| 백엔드 | Kotlin + Spring Boot (`backend/`, `com.example.daetaai`) | — | — |
| DB | PostgreSQL (`daeta_ai`) | — | — |
| 프론트엔드 | Next.js (experimental) (`frontend/`) | — | — |
| 디자인 | AI design page (`frontend/design/<feature>/`, `design-sync`) | — | — |
| 인프라 | Vercel 서비스 두 개(`vercel.json`), 데이터베이스는 Neon PostgreSQL 싱가포르 | 18 | [0010](docs/adr/0010-vercel-services-and-neon.md) |
| 호스팅 | Vercel (Hobby, `main` 병합 시 배포) | — | [0010](docs/adr/0010-vercel-services-and-neon.md) |
| Git 모드 | `custom (mergeInto main, needPR true, autoCommit true, autoPush true)` (`docs/configuration.md` 참고) | — | — |
| 문서 언어 | `ko` | — | — |

