---
description: Read when changing how a branch is opened or joined, how members are recognized, what text is refused, or what is logged.
paths:
  - backend/src/main/kotlin/**/branch/**
  - backend/src/main/kotlin/**/support/error/**
  - backend/src/main/kotlin/**/support/logging/**
  - backend/src/main/kotlin/**/support/text/**
  - backend/src/main/kotlin/**/support/validation/**
  - backend/src/main/resources/db/migration/V1__create_branch.sql
  - backend/src/main/resources/logback-spring.xml
---
# 지점과 구성원

정책은 `product/PRODUCT.md`, API의 모양은 `product/features/first-round/api-contract.json`이 기준이다. 여기에는 서버가 지금 어떻게 움직이는지만 적는다.

```mermaid
flowchart TD
  A[들어오기 요청] --> B{개인정보 모양?}
  B -- 예 --> R1[PERSONAL_INFO_NOT_ALLOWED]
  B -- 아니오 --> C{글자 수, 빈 이름, 나이 확인}
  C -- 어긋남 --> R2[INVALID_REQUEST]
  C -- 맞음 --> D[지점 한 줄 잠그기]
  D -- 없음 --> R3[BRANCH_NOT_FOUND]
  D --> E{20명?}
  E -- 예 --> R4[BRANCH_FULL]
  E -- 아니오 --> F{같은 닉네임?}
  F -- 예 --> R5[NICKNAME_TAKEN]
  F -- 아니오 --> G[구성원 저장, 표를 한 번 내줌]
```

## 데이터

- `branch`: 초대 코드(영문과 숫자 22자, 유일), 이름, 마지막 활동 시각. 마지막 활동은 30일 뒤 삭제(T-009)가 쓴다.
- `branch_member`: 지점, 닉네임, `nickname_key`, 지점장인지, 표의 해시(유일), 만 14세 확인 시각, 들어온 시각. 한 지점에서 `nickname_key`는 하나뿐이다.
- 표를 만드는 SQL은 `backend/src/main/resources/db/migration/`에 있다. 테스트는 H2가 엔티티로 표를 만들어서 이 SQL을 보지 않는다. 바꾸면 PostgreSQL에 띄워 확인한다.
- 왜 두 표이고 왜 잠그나: `docs/adr/0003-branch-tables-and-row-lock.md`

## 지점 화면(getBranch)

- 질문 목록, 점수, `canAsk`는 `QuestionReadService`가 준다. 지금 시각은 한 번만 읽어 셋이 같은 순간을 본다.
- 질문을 구성원보다 먼저 읽는다. 거꾸로 읽으면 그사이 들어와 질문한 사람을 찾지 못한다.

## 구성원 알아보기

- 열거나 들어올 때 구성원 표를 한 번만 내주고 SHA-256 해시만 저장한다(`MemberToken`). 왜: `docs/adr/0001-branch-member-token.md`
- 구성원만 보는 호출은 `BranchMemberReadService.getMember(초대 코드, Authorization)`로 부른 사람을 얻는다. 없는 지점은 `BRANCH_NOT_FOUND`, 그 지점의 표가 아니면 이유를 나누지 않고 `MEMBER_REQUIRED`다.

## 글 거르기

- 글을 받는 필드에는 `@NoPersonalInfo`를, 이름에는 `@OneLineName`, 질문과 답에는 `@MultiLineText`(줄바꿈과 탭은 되고 나머지는 이름과 같은 조건)도 붙인다. 셋 다 `VisibleText`로 모양을 맞추고 보이지 않는 글자(유니코드 Default_Ignorable_Code_Point와 빈 점자)를 뺀 다음 본다. 이름에는 글자, 숫자, 기호가 하나는 있어야 한다.
- 전화번호의 구분 기호에는 줄표나 세로줄 대신 쓰는 ㅡ, ー, 一, ㅣ, 丨도 넣는다. 아랍 숫자처럼 다른 나라 글자로 쓴 숫자는 0~9로 바꿔서 본다. 이 바꾸기는 검사에만 쓰고 저장하는 값과 `nickname_key`에는 쓰지 않는다.
- 만 14세 확인은 참과 거짓만 받는다. 1이나 "true"를 보내면 거절한다. 글자 필드에 온 숫자는 글자로 읽는다(닉네임 1234는 "1234").
- 부서처럼 정해진 값에 숫자를 보내면 순서로 읽지 않고 거절한다. 주소의 id가 UUID 모양이 아니면 `INVALID_REQUEST`다.
- 여러 조건을 함께 어기면 개인정보 거절이 먼저다. 전화번호는 닉네임 10자를 넘어서, 아니면 진짜 이유를 말해 줄 수 없다.
- `nickname_key`는 같은 방법으로 맞춘 뒤 공백을 빼고 소문자로 바꾼 값이다. 만드는 법을 바꾸면 저장된 값도 다시 계산해야 한다.

## 로그

- info: `event=branch_opened`, `event=branch_joined`, `event=refused code=…`. 질문의 로그는 `docs/topics/question-round.md`에 있다. 닉네임, 지점 이름, 초대 코드, 표는 적지 않는다.
- error: 예상 못 한 오류의 종류, SQL 상태 코드, 코드 위치.
- 모든 로그는 `MessageOmittingAppender` 하나를 지나 나간다(`logback-spring.xml`). 라이브러리의 문장과 모든 오류 문장이 여기서 빠진다(서버를 띄울 때의 로그와 DEBUG는 그대로). 로그를 내보내는 곳을 더하면 이 안에 넣는다. 우리 코드의 문장은 그대로 나가므로 받은 값을 문장에 넣지 않는다. 왜: `docs/adr/0004-omit-log-messages-at-one-output.md`
- 오류 응답은 `Accept`와 상관없이 늘 JSON이다. API는 `produces`로 JSON만 준다고 정해, 받지 않겠다는 요청은 아무것도 저장하기 전에 406으로 끝난다.
- `BranchLogTest`는 실제 포트로 부른다(`BaseServerTest`). 서버 자체의 로그는 MockMvc로 보이지 않는다. 문장을 빼는 출력 뒤에서 모으므로 실제로 나가는 로그를 본다.
- 없는 주소, 틀린 방식, 받지 않는 본문 형식 같은 잘못된 요청은 404, 405, 406, 415로 답하고 error로 남기지 않는다.
