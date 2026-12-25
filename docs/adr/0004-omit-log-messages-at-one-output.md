---
description: Read when you wonder why library log messages and exception texts are missing from the server log, or want to add a log output or change what is logged.
---
# 0004 라이브러리의 로그 문장과 오류 문장은 나가는 한 곳에서 뺀다

- 날짜: 2026-12-25
- Status: accepted by 자율 작업 (not reviewed by a person)

## 배경

로그에는 닉네임, 지점 이름, 구성원 표, 초대 코드가 남으면 안 된다. 초대 코드는 주소에 있고, 데이터베이스는 저장하려던 값을 오류 문장에 적는다. 처음에는 그런 문장을 쓰는 로거를 하나씩 껐다. Hibernate, Spring, Tomcat의 셋을 끈 뒤에도 Spring의 다른 로거가 주소를 적었다.

## 선택지

| 선택지 | 좋은 점 | 나쁜 점 |
|---|---|---|
| 나가는 한 곳에서 라이브러리의 문장과 오류 문장을 모두 뺀다 | 모르는 로거도 막는다. 라이브러리를 올려도 그대로다 | 문장으로 원인을 볼 수 없다 |
| 로거를 하나씩 끈다 | 나머지 문장은 남는다 | 빠진 로거가 있으면 샌다. 두 번 그랬다 |
| 나가는 한 곳에서 초대 코드와 표 모양만 가린다 | 문장이 거의 남는다 | 닉네임과 질문은 모양이 없어 못 가린다 |

## 고른 것

모든 로그가 `MessageOmittingAppender`를 지나 나간다(`logback-spring.xml`). 라이브러리의 문장은 `(message omitted)`가 되고, 오류는 누가 남겼든 종류, 코드 위치, SQL 상태 코드만 남는다. 우리 코드(`com.example.daetaai`)의 문장은 그대로라서, 우리 코드는 받은 값을 문장에 넣지 않는다.

그대로 두는 것은 둘이다.

- 서버를 띄우는 `main` 스레드의 로그: 요청이 이 스레드에서 돌지 않고, 뜨지 못한 까닭은 문장이 있어야 안다.
- DEBUG와 TRACE: 개발할 때 SQL을 보려고 일부러 켠다. 실제 운영에서는 켜지 않는다.

## 감수하는 것

운영 중에 난 문제는 로거 이름, 오류의 종류, 코드 위치, SQL 상태 코드, `traceId`로 찾는다. 데이터베이스 연결이 모자란다는 경고처럼 문장에만 뜻이 있는 로그는 로거 이름과 수준만 보인다. 이런 상태는 지표로 본다(T-010).
