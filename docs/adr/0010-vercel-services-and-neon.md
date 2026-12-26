---
description: Read when you wonder why the screens and the API server run in one Vercel project with a Neon database in Singapore, or want to move either.
---
# 0010 화면과 서버는 Vercel 한 프로젝트에, 데이터베이스는 Neon 싱가포르에 둔다

- 날짜: 2026-12-26
- Status: accepted by hyeonjun

## 배경

모르는 사람끼리 쓰는 서비스라 공개 주소가 필요하다. 돈을 들이지 않고 시작하고, 이미 만든 Next.js와 Spring 서버를 그대로 쓰려 한다.

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| Vercel 한 프로젝트 + Neon | 무료. 서버를 밖에서 숨기고, 비밀값을 Vercel이 넣어 준다 | 여러 서비스와 컨테이너 기능이 Beta다. 서울에 데이터베이스가 없다 |
| 화면만 Vercel, 서버는 다른 컨테이너 호스팅 | 서버 쪽 기능이 오래 쓰여 검증됐다 | 서버 주소가 밖에 열려 따로 인증이 필요하다 |
| 서버를 Next.js에 합치기 | 잠든 서버를 깨우는 시간이 없다 | 서버와 시험을 다시 짜야 한다 |

## 고른 것

첫 번째. 한 번 누를 때 데이터베이스를 여러 번 부르므로 서버도 데이터베이스가 있는 싱가포르에 둔다. Flyway의 잠금이 풀리지 않게, 접속을 모아 쓰는 주소가 아니라 직접 붙는다.

## 감수하는 것

- Beta 기능이 바뀌거나 멈출 수 있다. 그때는 화면을 두고 서버 이미지만 옮긴다.
- Neon의 위치는 만든 뒤 바꿀 수 없다. 옮기려면 자료를 내보내고 잠시 멈춰야 한다.
- 조용한 뒤 처음 온 사람은 몇 초 기다린다.
