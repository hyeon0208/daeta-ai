# 첫 판 구현 계획

`intent.md`의 약속을 T-003, T-004, T-005가 나눠 만든다. API의 자세한 모양은 `api-contract.json`이 기준이고 여기에 다시 적지 않는다.

## 그림

```mermaid
stateDiagram-v2
  [*] --> WAITING: 질문 올림 (4명 이상)
  WAITING --> ANSWERING: 먼저 누른 한 명이 대타
  ANSWERING --> WAITING: 10분 지남
  ANSWERING --> GUESSING: 대타가 답을 냄
  WAITING --> CLOSED: 24시간 동안 답이 없음
  GUESSING --> REVEALED: 모두 고름 / 질문한 사람이 공개 / 공개 시각
```

브라우저 → Next.js 서버(쿠키에서 구성원 표를 꺼냄) → Spring API → PostgreSQL. 브라우저는 Spring을 직접 부르지 않는다.

## 데이터

| 표 | 값 | 지키는 것 |
|---|---|---|
| branch | id, invite_code, name, last_activity_at | invite_code 유일 |
| branch_member | id, branch_id, nickname, nickname_key, owner, token_hash, age_confirmed_at, joined_at | (branch_id, nickname_key) 유일, token_hash 유일 |
| question | id, branch_id, asker_id, text, department, reveal_delay, asked_at, substitute_id, claimed_at, answer_text, answered_at, reveal_at | 답과 대타는 질문의 한 줄에 함께 |
| guess | id, question_id, guesser_id, picked_id | (question_id, guesser_id) 유일 |

- 밖으로 나가는 id는 UUID다. 초대 코드와 구성원 표는 안전한 난수 128비트 이상으로 만든다.
- nickname_key는 유니코드를 한 모양으로 맞추고(NFKC) 공백을 없애고 소문자로 바꾼 값이다.
- last_activity_at은 들어오기, 질문, 답, 맞히기 때 바뀐다. 30일 뒤 삭제 작업이 쓴다.
- 이름, 질문, 답, 구성원 표, 초대 코드는 로그에 남기지 않는다. 주소에 초대 코드가 있으므로 요청 주소를 그대로 적는 접근 로그도 켜지 않는다.

## 단계를 계산하는 법

저장한 시각과 `Clock`의 지금 시각으로 위에서부터 처음 맞는 것을 고른다. 시각이 같으면 지난 것으로 본다. 자리가 풀리는 시각은 claimed_at + 10분, 공개 시각 reveal_at은 답이 나올 때 answered_at + reveal_delay로 적고, 먼저 공개하면 그때로 당긴다(`docs/adr/0005-one-reveal-time.md`).

1. reveal_at이 지났다 → REVEALED
2. answered_at이 있다 → GUESSING
3. substitute_id가 있고 자리가 풀리는 시각이 안 지났다 → ANSWERING
4. asked_at에서 24시간이 지났다 → CLOSED
5. 나머지 → WAITING

- 대타 서기, 답 내기, 맞히기, 공개는 질문 한 줄을 잠그고(`PESSIMISTIC_WRITE`) 단계를 계산한 다음 바꾼다. 동시에 눌러도 한 명만 되고, 공개 시각과 겹친 맞히기는 공개가 먼저면 거절된다.
- 거절은 단계를 먼저 보고 정한다. GUESSING부터는 누가 부르든 대타 서기와 답 내기가 STATUS_CHANGED다. 대타가 다시 불러 "그대로 성공"하는 것은 ANSWERING일 때뿐이다. 그래야 거절 코드로도 대타가 드러나지 않는다.
- 들어오기는 지점 한 줄을 잠그고 인원을 센다. 20명을 넘지 않는다. 질문하기도 내 앞 질문과 지점 한 줄을 차례로 잠가 한 사람에게 열린 질문이 두 개 생기지 않게 한다.
- 모두 골랐다: joined_at이 claimed_at보다 늦지 않은 구성원(counted)에서 대타를 뺀 모두에게 guess가 있다. 마지막 맞히기와 같은 트랜잭션에서 reveal_at을 지금으로 당긴다. 질문 한 줄을 잠그므로 마지막 두 명이 동시에 골라도 뒤에 선 쪽이 공개한다.
- 공개된 시각(`revealedAt`)은 reveal_at이다. 맞히는 중에만 당기므로 공개된 뒤에는 바뀌지 않는다.
- 점수는 REVEALED인 질문의 counted인 사람만 센다. 대타가 아닌 사람의 맞힌 guess는 1점, 대타는 자기가 아닌 사람의 틀린 guess 수만큼이다. 대타 자신의 guess는 어디에도 넣지 않는다.

## 정한 것과 버린 것

| 항목 | 고른 것 | 버린 것과 이유 |
|---|---|---|
| 본인 확인 | 지점별 구성원 표, `Authorization: Bearer` (`docs/adr/0001-branch-member-token.md`) | 서비스 전체 표 하나: 지점끼리 이어진다. 닉네임과 비밀번호: 들어오는 문턱이 생긴다 |
| 공개와 제한 시간 | 시각으로 계산 (`docs/adr/0002-state-from-timestamps.md`) | 예약 작업: 늦거나 두 번 돌 수 있고 서버가 꺼지면 멈춘다 |
| 화면 맞추기 | 보이는 동안 5초마다, 다시 보일 때 바로 | SSE·웹소켓: 연결 관리가 늘고 휴대폰 메신저 안에서 자주 끊긴다. 쉽게 바꿀 수 있어 결정 기록은 두지 않는다 |
| 열린 질문 | 한 사람에 하나, 지점에는 여러 개 | 지점에 하나: 24시간 공개를 고르면 모두가 하루를 기다린다. 제한 없음: 한 사람이 목록을 채운다 |
| 늦게 들어온 사람 | 고르되 점수 제외. 기준은 대타가 자리에 선 때 | 점수도 센다: 대타가 다른 브라우저로 들어와 일부러 틀릴 수 있다. 답이 공개된 때를 기준으로 한다: 답을 쓰는 10분 사이에 들어올 수 있다. 못 고른다: 링크로 온 친구가 구경만 한다 |
| 쿠키를 잃은 사람 | 이번에는 돌아올 수 없다 | 본인용 이어 하기 링크: 실수로 단톡방에 붙이면 대타의 정체가 새는 로그인 권한이 된다. 지점장이 옛 자리 정리: 내보내기 작업(T-006)에서 다룬다 |
| 고른 인원 | 공개 전에는 보이지 않는다 | 숫자 보이기: 대타가 골랐다고 말해도 숫자가 그대로라 들킨다 |
| 지점 주소 | `/b/{초대 코드}`, 질문은 `/b/{초대 코드}/q/{질문}` | 질문마다 따로 만든 링크: 아직 안 들어온 친구가 들어올 길이 없다 |

## 나눠 만들기

순서는 T-003 → T-004 → T-005다. 앞의 것이 머지된 다음 시작한다. 각 작업은 자기 기능 폴더를 만들고, `criteria/`의 초안을 `acceptance.json`으로 옮기고, 실패하는 테스트와 함께 커밋한다. 초안이 약속과 어긋나는 것을 찾으면 옮기기 전에 고친다.

| 작업 | 기능 폴더 | 초안 | 호출 |
|---|---|---|---|
| T-003 서버: 지점 열기와 들어오기 | `first-round-open` | `criteria/T-003.json` | openBranch, getInvitation, joinBranch, getBranch |
| T-004 서버: 질문부터 정체 공개 | `first-round-play` | `criteria/T-004.json` | askQuestion, getQuestion, claimSubstitute, submitAnswer, submitGuess, revealSubstitute |
| T-005 화면 | `first-round-screen` | `criteria/T-005.json` | 모두 |

- T-003은 branch, branch_member 표와 구성원 표 확인을 만든다. `getBranch`의 questions는 빈 목록, score는 0, canAsk는 인원만 보고 답한다. T-004가 채운다.
- T-004는 question, guess 표를 만들고 `node product/features/first-round/contract-check.mjs --complete`가 통과해야 끝난다.
- T-004가 꼭 지킬 서버 규칙(`docs/topics/branch-members.md`):
  - 구성원이 부르는 호출은 `BranchMemberReadService.getMember`로 부른 사람을 얻고, 글을 받는 필드에는 `@NoPersonalInfo`를 붙인다(`docs/topics/branch-members.md`)
  - 이 서버의 JSON 읽기에는 Kotlin 모듈이 없어 생성자 기본값이 쓰이지 않는다. 안 보내도 되는 값은 null을 받게 하고 서버에서 기본값을 정한다
  - Controller 매핑에 `produces = application/json`을 둔다. 없으면 답을 줄 수 없는 요청도 저장된다
  - 우리 코드가 남기는 로그 문장에는 질문, 답, 닉네임, 초대 코드를 넣지 않는다. 라이브러리의 문장과 오류 문장은 나가는 한 곳에서 빠지지만 우리 문장은 그대로 나간다
  - 주소의 질문 id가 UUID가 아니면 Spring이 `MethodArgumentTypeMismatchException`을 낸다. 지금 처리기로는 500이 되므로 400 INVALID_REQUEST로 답하게 한다
- T-005는 디자인 페이지부터 만든다. 이미 이 지점의 쿠키가 있으면 들어오기 화면 대신 지점으로 보낸다(`joinBranch`는 표를 받지 않아 다 찬 지점에서 BRANCH_FULL이 된다). 구성원 표는 지점 주소에만 가는 쿠키(`Path=/b/{초대 코드}`, HttpOnly, SameSite=Lax, 배포에서는 Secure, 30일)에 넣고 활동할 때마다 다시 30일로 늘린다. Server Component는 쿠키를 쓸 수 없으니 Server Action이나 proxy에서 늘린다. 바꾸는 일은 Server Action으로 한다. 초대 코드가 밖으로 새지 않게 `Referrer-Policy: no-referrer`를 준다.
- 서버가 이 약속과 달라지면 `contract.test.mjs`가 실패한다. 약속이나 비교기가 틀렸으면 `api-contract.json`이나 `contract-check.mjs`를 고친다. `acceptance.json`은 고치지 않는다.
- 서버 문서(springdoc)가 약속과 같게 나오게 하는 표시. 임시 호출 세 개로 확인했다.
  - 구성원 표가 필요한 호출: `@SecurityRequirement(name = "memberToken")`
  - 201: `@ResponseStatus(HttpStatus.CREATED)`
  - 글자 수: `@field:Size(max = …)`
  - 기본값이 있는 `revealDelay`: `@field:Schema(requiredMode = NOT_REQUIRED)`. 없으면 필수로 나온다

## 운영

- 로그: 지점 열림, 들어옴, 질문, 답, 공개는 info에 일 이름과 질문 id만. 거절은 info에 코드만. 예상 못 한 오류만 error. 대타가 누구인지는 로그에도 적지 않는다.
- 지표: 답을 받은 질문의 비율은 question의 asked_at과 answered_at으로, 다음 날 다시 질문한 지점의 비율은 asked_at으로 잰다. 따로 모으지 않는다.
- 알림과 로그를 모으는 곳은 호스팅이 정해져야 고를 수 있다. 지인 시험 전 작업(T-010)으로 적었다.

## 남는 위험

- 쿠키가 없어지면 같은 닉네임으로 돌아올 수 없고, 옛 자리가 남아 "모두 골랐다"가 채워지지 않는다. 그 판은 질문한 사람이 공개하거나 공개 시각에 열린다. 메신저 안 브라우저와 휴대폰 기본 브라우저도 서로 다른 사람이 된다. 지인 시험에서 얼마나 생기는지 본다.
- 들어오기 응답을 못 받고 끊기면 그 닉네임은 이미 쓰인 것이 된다. 다른 닉네임으로 들어와야 한다.
- H2로 도는 서비스 테스트는 PostgreSQL의 잠금과 다를 수 있다. T-003, T-004는 동시에 누르는 시험을 PostgreSQL에서도 한 번 돌려 보고, 못 했으면 못 했다고 적는다. 필수로 하지 않은 까닭: Docker가 없는 곳에서는 작업 전체가 멈춘다. 지인 시험 전에는 반드시 돌린다(T-010).
