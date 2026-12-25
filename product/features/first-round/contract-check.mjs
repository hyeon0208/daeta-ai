// 서버가 만든 OpenAPI 문서가 첫 판 API 약속과 다른 곳을 찾는다. 서버는 여러 작업에 나눠 만들어지므로 아직 없는 호출은
// complete일 때만 다르다고 본다. 약속에 없는 호출은 다른 기능의 것이라 보지 않는다.
// 쓰는 법: node product/features/first-round/contract-check.mjs [--complete]
import { readFileSync } from "node:fs";
import path from "node:path";

const METHODS = ["get", "post", "put", "patch", "delete"];

// 한 스키마의 필드마다 비교할 것: { "viewer.asker": { type: "boolean", required: true }, ... }. null을 받는지는 필수가
// 아닌 것으로 본다.
function fields(doc, schema, at = "", out = {}, seen = []) {
  if (!schema) return out;
  if (schema.$ref) {
    if (seen.includes(schema.$ref)) return out;
    const target = schema.$ref.replace(/^#\//, "").split("/").reduce((o, k) => o?.[k], doc);
    if (!target) throw new Error(`없는 스키마를 가리킨다: ${schema.$ref}`);
    return fields(doc, target, at, out, [...seen, schema.$ref]);
  }
  for (const part of [...(schema.anyOf ?? []), ...(schema.oneOf ?? []), ...(schema.allOf ?? [])]) fields(doc, part, at, out, seen);
  const type = [schema.type].flat().find((t) => t && t !== "null");
  const facts = { type, maxLength: schema.maxLength, enum: schema.enum?.filter((v) => v !== null).sort() };
  out[at] = { ...out[at], ...Object.fromEntries(Object.entries(facts).filter(([, v]) => v !== undefined)) };
  if (schema.items) fields(doc, schema.items, `${at}[]`, out, seen);
  for (const [name, value] of Object.entries(schema.properties ?? {})) {
    const full = at ? `${at}.${name}` : name;
    out[full] = { ...out[full], required: (schema.required ?? []).includes(name) };
    fields(doc, value, full, out, seen);
  }
  return out;
}

const bodyOf = (part) => Object.values(part?.content ?? {})[0]?.schema;

export function operations(doc) {
  const out = {};
  for (const [url, item] of Object.entries(doc.paths ?? {})) {
    for (const method of METHODS.filter((m) => item[m])) {
      const [status, success] = Object.entries(item[method].responses ?? {}).find(([s]) => s.startsWith("2")) ?? [];
      out[`${method.toUpperCase()} ${url.replace(/\{[^}]+\}/g, "{}")}`] = {
        status,
        member: (item[method].security ?? doc.security ?? []).length > 0,
        request: fields(doc, bodyOf(item[method].requestBody)),
        response: fields(doc, bodyOf(success)),
      };
    }
  }
  return out;
}

export function differences(contract, server, { complete = false } = {}) {
  const promised = operations(contract);
  const built = operations(server);
  const out = [];
  for (const [call, want] of Object.entries(promised)) {
    const now = built[call];
    if (!now) {
      if (complete) out.push(`${call}: 서버에 아직 없다`);
      continue;
    }
    if (now.status !== want.status) out.push(`${call}: 성공 상태가 ${want.status}인데 서버는 ${now.status}`);
    if (now.member !== want.member) out.push(`${call}: 구성원 표가 ${want.member ? "필요한데 서버는 묻지 않는다" : "필요 없는데 서버가 묻는다"}`);
    for (const side of ["request", "response"]) {
      for (const name of new Set([...Object.keys(want[side]), ...Object.keys(now[side])])) {
        if (!(name in now[side])) out.push(`${call} ${side}: 서버에 ${name}이 없다`);
        else if (!(name in want[side])) out.push(`${call} ${side}: 약속에 없는 ${name}`);
        else {
          for (const fact of ["type", "required", "maxLength", "enum"]) {
            const [promise, real] = [want[side][name][fact], now[side][name][fact]].map((v) => JSON.stringify(v));
            if (promise !== real) out.push(`${call} ${side}: ${name || "본문"}의 ${fact}이 ${promise}인데 서버는 ${real}`);
          }
        }
      }
    }
  }
  return out;
}

if (import.meta.main) {
  const read = (file) => JSON.parse(readFileSync(path.join(import.meta.dirname, file), "utf8"));
  const found = differences(read("api-contract.json"), read("../../../backend/openapi.json"), { complete: process.argv.includes("--complete") });
  if (found.length) {
    console.error(found.join("\n"));
    process.exitCode = 1;
  } else console.log("서버가 첫 판 API 약속과 같다");
}
