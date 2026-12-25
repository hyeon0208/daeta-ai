# public-deploy 구현 계획

무엇을 만드는지는 `intent.md`, 기준은 `acceptance.json`이다. 표와 API는 바뀌지 않는다. 상태: 승인 (2026-12-26, hyeonjun).

```mermaid
flowchart LR
  U[누구나] --> F[frontend: Next.js]
  F -- API_BASE_URL, 밖에서 안 보임 --> A[backend: Dockerfile]
  A -- 암호화 --> N[(Neon PostgreSQL 싱가포르)]
```

1. 시험 네 개를 먼저 쓰고 실패를 확인한다.
2. `vercel.json`, 서버 `vercel` 설정, Dockerfile의 AOT 캐시, 기다리는 시간, 안내 문구.
3. 이미지를 CPU 1개, 2GB로 띄워 PostgreSQL 18에 붙이고 깨는 시간을 잰다. 예전 compose 실행도 그대로 되는지 본다.
4. 검토, 문서(주제 문서, 결정 기록, PLAN), PR.
5. 사람이 Vercel에 저장소를 가져오고 Neon을 만들고 병합한다. AI가 공개 주소에서 손 확인을 한다.
