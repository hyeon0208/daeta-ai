---
description: Read when you wonder why each branch has its own member token instead of accounts, or want to change how members are recognized.
---
# 0001 구성원은 지점마다 따로 받은 표로 알아본다

- 날짜: 2026-12-25
- Status: accepted by 자율 작업 (not reviewed by a person)

## 배경

회원가입이 없고 접속 구분용 쿠키만 쓴다(`product/PRODUCT.md`). 그래도 대타와 질문한 사람을 가리고, 지점 내용을 구성원에게만 보여 줘야 한다.

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| 지점마다 다른 표 | 새도 한 지점에 그친다. 지점끼리 같은 사람인지 이어지지 않는다 | 여러 지점을 한 화면에 모으기 어렵다 |
| 서비스 전체 표 하나 | 여러 지점을 모으기 쉽다 | 새면 모든 지점이 열린다 |
| 닉네임과 비밀번호 | 다른 휴대폰에서 이어 할 수 있다 | 링크를 누른 친구가 바로 들어오지 못한다 |

## 고른 것

지점마다 다른 표. 안전한 난수 128비트 이상이고 서버는 해시만 저장한다. 화면 서버(Next.js)가 HttpOnly 쿠키(그 지점 주소에만, SameSite=Lax, 배포에서는 Secure, 활동할 때마다 30일)에 넣고, API에는 `Authorization: Bearer`로 보낸다.

## 감수하는 것

쿠키를 잃거나 다른 브라우저로 열면 같은 사람으로 돌아올 수 없다. 본인용 이어 하기 링크는 단톡방에 잘못 붙이면 대타의 정체가 새므로 이번에는 넣지 않았다. 지인 시험에서 10곳 중 2곳 이상이 겪으면 다시 정한다.
