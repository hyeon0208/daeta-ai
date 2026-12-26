---
description: Read when changing how the service is deployed to Vercel, how the API server reaches its database there, how long a sleeping server takes to wake, or how the operator hides bad text and rolls back.
paths:
  - vercel.json
  - backend/Dockerfile
  - backend/src/main/resources/application-vercel.yml
---
# 배포

```mermaid
flowchart LR
  U[누구나] --> F["frontend: Next.js"]
  F -- "API_BASE_URL (밖에서 안 보임)" --> A["backend: Dockerfile, 80번"]
  A -- "직접 붙는 주소, 암호화" --> N[("Neon PostgreSQL, 싱가포르")]
```

- 사람이 `main`에 병합하면 Vercel이 배포한다. 다른 브랜치는 배포하지 않는다. AI는 배포 명령을 돌리지 않는다.
- `vercel.json`의 `rewrites`에 없는 서비스는 밖에서 부를 수 없다. `backend`를 거기에 적지 않는다. 닉네임을 받는 예전 API가 남아 있고(T-012), 요청을 세어 막는 장치가 없다(T-008).
- 예전 놀이의 주소 `/b/...`는 첫 화면으로 돌린다.
- 이 컴퓨터와 compose는 그대로 `local`과 `prod` 설정, 8080번을 쓴다.

## Vercel에 넣는 값

| 이름 | 넣는 곳 |
|---|---|
| `SPRING_PROFILES_ACTIVE=vercel` | 사람이 프로젝트 환경 변수에 (Production) |
| `PGHOST_UNPOOLED`, `PGDATABASE`, `PGUSER`, `PGPASSWORD` | Neon을 연결하면 Vercel이 넣는다. Production에만 연결하고 이름 앞에 아무것도 붙이지 않는다 |
| `API_BASE_URL` | `vercel.json`의 `bindings`가 넣는다 |

값이 빠지면 서버가 뜨지 않는다. 로그에는 이렇게 보인다.

- `SPRING_PROFILES_ACTIVE`가 없으면 `localhost:5432`에 붙지 못했다고 나온다.
- `PGPASSWORD`나 `PGUSER`가 없으면 `password authentication failed`로 나온다. 빠진 이름은 나오지 않는다.

## 잠든 서버

아무도 오지 않으면 서버와 데이터베이스가 5분 뒤 잠든다. 이미지를 만들 때 서버를 한 번 띄워 배운 것을 `app.aot`에 담아, CPU 1개와 2GB에서 깨는 시간이 17초에서 3~4초로 줄었다(2026-12-26, 이 컴퓨터). JVM이 이 파일을 쓸 수 없으면 이미지를 만들 때 실패한다. `scripts/dev-up`으로 띄우면 디버거 때문에 이 파일을 쓰지 않는다는 `[error][aot]` 줄이 나오지만 서버는 정상으로 뜬다. 화면 서버는 25초까지 기다린다.

## 나쁜 글 가리기

신고 기능(T-006)이 생길 때까지 운영자가 하루 한 번보다 자주 읽고 Neon의 SQL 화면에서 가린다. 문장을 지우면 순서가 비므로 글만 바꾼다.

```sql
-- 최근 문장 읽기
SELECT id, text, created_at FROM sentence WHERE writer_id IS NOT NULL ORDER BY created_at DESC LIMIT 100;
-- 가리기
UPDATE sentence SET text = '(지운 문장)' WHERE id = '문장의 id';
```

## 되돌리기

- Vercel에서 앞 배포로 되돌린다. 데이터베이스의 표는 되돌아가지 않으므로, 표 변경은 바로 앞 버전도 그대로 돌아가게 만든다.
- 서버 API가 밖에서 불리면 사람이 Vercel에서 배포를 내린다.

## 무료 한도와 기록

- Neon은 한 달 100 CU-시간과 1GB, Vercel은 활성 CPU 4시간. 넘으면 멈춘다.
- 로그는 Vercel에서 보고 1시간만 남는다. 무엇을 적지 않는지는 [이어 쓰는 소설](relay-novel.md)과 `docs/adr/0004-omit-log-messages-at-one-output.md`에 있다. 알림은 없다(T-014).
