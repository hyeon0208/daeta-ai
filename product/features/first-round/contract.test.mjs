// 첫 판의 API 약속과 다음 작업의 확인 기준을 지키는 시험. 기대값은 product/PRODUCT.md와 intent.md에서 손으로 옮겼다.
import assert from "node:assert/strict";
import { existsSync, readFileSync } from "node:fs";
import path from "node:path";
import { describe, it } from "node:test";

const here = import.meta.dirname;
const read = (file) => {
  assert.ok(existsSync(path.join(here, file)), `${file}이 아직 없다`);
  return JSON.parse(readFileSync(path.join(here, file), "utf8"));
};
const contract = () => read("api-contract.json");
const calls = (doc) => Object.values(doc.paths).flatMap((item) => Object.values(item));
const call = (doc, id) => calls(doc).find((c) => c.operationId === id);
const resolve = (doc, schema) => (schema.$ref ? doc.components.schemas[schema.$ref.split("/").at(-1)] : schema);
const checker = async () => {
  assert.ok(existsSync(path.join(here, "contract-check.mjs")), "contract-check.mjs가 아직 없다");
  return import("./contract-check.mjs");
};

// 값이 스키마와 맞지 않는 곳. 약속이 쓰는 만큼만 안다.
function problems(doc, schema, value, at) {
  if (schema.anyOf) return schema.anyOf.some((s) => problems(doc, s, value, at).length === 0) ? [] : [`${at}: 맞는 모양이 없다`];
  const s = resolve(doc, schema);
  const type = value === null ? "null" : Array.isArray(value) ? "array" : Number.isInteger(value) ? "integer" : typeof value;
  if (![s.type].flat().includes(type)) return [`${at}: ${type}`];
  if (s.enum && !s.enum.includes(value)) return [`${at}: ${value}`];
  if (type === "array") return value.flatMap((v, i) => problems(doc, s.items, v, `${at}[${i}]`));
  if (type !== "object") return [];
  return [
    ...Object.keys(s.properties).filter((k) => !(k in value)).map((k) => `${at}.${k}: 없다`),
    ...Object.entries(value).flatMap(([k, v]) => (s.properties[k] ? problems(doc, s.properties[k], v, `${at}.${k}`) : [`${at}.${k}: 약속에 없다`])),
  ];
}

describe("contract-covers-flow", () => {
  it("지점 열기부터 정체 공개까지 단계마다 부를 것이 있다", () => {
    const steps = Map.groupBy(calls(contract()), (c) => c["x-flow-step"]);
    assert.deepEqual(Object.fromEntries([...steps].map(([step, list]) => [step, list.map((c) => c.operationId).sort()])), {
      "지점 열기": ["openBranch"],
      들어오기: ["getBranch", "getInvitation", "joinBranch"],
      질문하기: ["askQuestion"],
      "대타 서기": ["claimSubstitute", "submitAnswer"],
      맞히기: ["getQuestion", "submitGuess"],
      "정체 공개": ["revealSubstitute"],
    });
  });

  it("지점을 열거나 초대받은 사람의 호출 말고는 구성원 표가 필요하다", () => {
    const open = calls(contract()).filter((c) => c.security.length === 0).map((c) => c.operationId);
    assert.deepEqual(open.sort(), ["getInvitation", "joinBranch", "openBranch"]);
  });

  it("초대받은 사람에게는 지점 이름과 인원만 보인다", () => {
    assert.deepEqual(Object.keys(contract().components.schemas.InvitationResponse.properties), ["branchName", "memberCount", "full"]);
  });
});

describe("contract-hides-substitute", () => {
  it("공개 전에 나가는 질문 응답의 필드는 정한 것뿐이다", () => {
    const { schemas } = contract().components;
    assert.deepEqual(Object.keys(schemas.QuestionResponse.properties), [
      "questionId", "text", "department", "status", "revealDelay", "askerNickname", "createdAt",
      "answerDueAt", "answerText", "revealDueAt", "candidates", "viewer", "reveal",
    ]);
    assert.deepEqual(Object.keys(schemas.ViewerResponse.properties), ["asker", "canClaim", "writing", "canGuess", "guessedMemberId", "counted", "canReveal"]);
    assert.deepEqual(Object.keys(schemas.CandidateResponse.properties), ["memberId", "nickname"]);
    assert.deepEqual(Object.keys(schemas.QuestionSummaryResponse.properties), ["questionId", "text", "department", "status", "askerNickname", "createdAt"]);
    assert.deepEqual(Object.keys(schemas.MemberResponse.properties), ["memberId", "nickname", "owner", "score"]);
  });

  it("맞히는 중에 대타가 받는 응답은 후보 말고는 다른 구성원과 같다", () => {
    const { examples } = call(contract(), "getQuestion").responses[200].content["application/json"];
    const { candidates: his, ...substitute } = examples.guessingSubstitute.value;
    const { candidates: hers, ...other } = examples.guessingOther.value;
    assert.deepEqual(substitute, other);
    assert.equal(his.length, hers.length);
  });

  it("단계마다 응답 예시가 있고, 정체는 공개된 예시에만 있다", () => {
    const doc = contract();
    const { examples } = call(doc, "getQuestion").responses[200].content["application/json"];
    assert.deepEqual(Object.keys(examples), ["waiting", "answeringSubstitute", "answeringOther", "guessingAsker", "guessingSubstitute", "guessingOther", "revealed"]);
    for (const [name, { value }] of Object.entries(examples)) {
      assert.deepEqual(problems(doc, doc.components.schemas.QuestionResponse, value, name), []);
      assert.equal(value.reveal !== null, name === "revealed", name);
      assert.equal(value.viewer.writing, name === "answeringSubstitute", name);
      assert.equal(value.answerDueAt !== null, name === "answeringSubstitute", name);
    }
  });
});

describe("contract-keeps-policy", () => {
  it("인원, 시간, 부서, 공개 시간이 제품 정책과 같다", () => {
    const doc = contract();
    const { minMembersToAsk, maxMembers, answerMinutes } = doc["x-limits"];
    assert.deepEqual({ minMembersToAsk, maxMembers, answerMinutes }, { minMembersToAsk: 4, maxMembers: 20, answerMinutes: 10 });
    assert.deepEqual(doc.components.schemas.Department.enum, ["MOM_NAGGING", "BOSS", "DIALECT", "FORTUNE", "MEME"]);
    assert.equal(doc.components.schemas.Department.description, "엄마 잔소리, 사장님 말투, 사투리, 운세, 밈");
    assert.deepEqual(doc.components.schemas.RevealDelay.enum, ["TEN_MINUTES", "ONE_HOUR", "ONE_DAY"]);
    assert.equal(doc.components.schemas.RevealDelay.default, "ONE_DAY");
  });

  it("들어오는 두 길 모두 만 14세 이상 확인을 받는다", () => {
    const { schemas } = contract().components;
    for (const name of ["OpenBranchRequest", "JoinBranchRequest"]) assert.ok(schemas[name].required.includes("ageConfirmed"), name);
  });

  it("글을 받는 호출은 모두 개인정보 모양을 거절한다", () => {
    const writes = calls(contract()).filter((c) => c["x-error-codes"].includes("PERSONAL_INFO_NOT_ALLOWED")).map((c) => c.operationId);
    assert.deepEqual(writes.sort(), ["askQuestion", "joinBranch", "openBranch", "submitAnswer"]);
  });
});

describe("contract-names-refusals", () => {
  it("호출이 쓰는 거절 코드마다 상태와 뜻이 있고, 안 쓰는 코드는 없다", () => {
    const doc = contract();
    const table = doc["x-error-codes"];
    assert.deepEqual([...new Set(calls(doc).flatMap((c) => c["x-error-codes"]))].sort(), Object.keys(table).sort());
    for (const [code, { status, meaning }] of Object.entries(table)) assert.ok([400, 401, 403, 404, 409].includes(status) && meaning, code);
  });

  it("구성원 표가 필요한 호출은 표가 없을 때를 정해 두었다", () => {
    for (const c of calls(contract())) assert.equal(c["x-error-codes"].includes("MEMBER_REQUIRED"), c.security.length > 0, c.operationId);
  });
});

describe("server-follows-contract", () => {
  const doc = (fields, status = "200") => ({
    paths: { "/a/{id}": { get: { responses: { [status]: { content: { "*/*": { schema: { $ref: "#/components/schemas/A" } } } } } } } },
    components: { schemas: { A: { properties: fields } } },
  });

  it("서버에 있는 호출은 약속한 모양이다", async () => {
    const { differences } = await checker();
    assert.deepEqual(differences(contract(), read("../../../backend/openapi.json")), []);
  });

  it("빠진 필드, 더 있는 필드, 다른 값 목록, 다른 상태를 찾는다", async () => {
    const { differences } = await checker();
    const promised = doc({ name: { type: "string" }, kind: { enum: ["X", "Y"] } });
    assert.deepEqual(differences(promised, promised), []);
    assert.equal(differences(promised, doc({ kind: { enum: ["Y", "X"] } })).length, 1);
    assert.equal(differences(promised, doc({ name: { type: "string" }, kind: { enum: ["X", "Y"] }, substitute: {} })).length, 1);
    assert.equal(differences(promised, doc({ name: { type: "string" }, kind: { enum: ["X"] } })).length, 1);
    assert.equal(differences(promised, doc({ name: { type: "string" }, kind: { enum: ["X", "Y"] } }, "201")).length, 1);
  });

  it("다른 자료형, 필수 여부, 글자 수, 구성원 확인을 찾는다", async () => {
    const { differences } = await checker();
    const promised = contract();
    const broken = (change) => {
      const server = contract();
      change(server.components.schemas, server);
      return differences(promised, server);
    };
    assert.deepEqual(broken(() => {}), []);
    assert.equal(broken((s) => (s.InvitationResponse.properties.memberCount.type = "string")).length, 1);
    assert.equal(broken((s) => (s.InvitationResponse.required = ["branchName", "memberCount"])).length, 1);
    assert.equal(broken((s) => (s.SubmitAnswerRequest.properties.text.maxLength = 9)).length, 1);
    assert.equal(broken((_, server) => (call(server, "getBranch").security = [])).length, 1);
  });

  it("아직 없는 호출은 다 만들었다고 할 때만 다르다고 본다", async () => {
    const { differences } = await checker();
    assert.deepEqual(differences(doc({ name: {} }), { paths: {} }), []);
    assert.equal(differences(doc({ name: {} }), { paths: {} }, { complete: true }).length, 1);
  });
});

describe("next-tasks-have-criteria", () => {
  const drafts = { "T-003": "first-round-open", "T-004": "first-round-play", "T-005": "first-round-screen" };

  it("세 작업의 초안이 acceptance.json으로 옮길 수 있는 모양이다", async () => {
    const { validate } = await import("../../../scripts/lib/verify/acceptance.mjs");
    for (const [task, feature] of Object.entries(drafts)) assert.deepEqual(validate(read(`criteria/${task}.json`), feature, task), []);
  });

  it("약속의 모든 호출과 거절 코드를 확인하는 기준이 있다", () => {
    const doc = contract();
    const steps = (tasks) => tasks.flatMap((t) => read(`criteria/${t}.json`).items.flatMap((i) => i.steps)).join("\n");
    const missing = (names, text) => names.filter((n) => !text.includes(n));
    const names = calls(doc).map((c) => c.operationId);
    assert.deepEqual(missing([...names, ...Object.keys(doc["x-error-codes"])], steps(["T-003", "T-004"])), []);
    assert.deepEqual(missing(names, steps(["T-005"])), []);
  });

  it("구성원 확인과 개인정보 거절은 호출마다 확인하는 기준이 있다", () => {
    const steps = ["T-003", "T-004"].flatMap((t) => read(`criteria/${t}.json`).items.flatMap((i) => i.steps));
    for (const c of calls(contract())) {
      for (const code of ["MEMBER_REQUIRED", "PERSONAL_INFO_NOT_ALLOWED"].filter((k) => c["x-error-codes"].includes(k))) {
        assert.ok(steps.some((s) => s.includes(c.operationId) && s.includes(code)), `${c.operationId} ${code}`);
      }
    }
  });
});
