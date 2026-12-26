import { UNREACHABLE } from './apiResult'

// The API also sends a message, but not in Korean for every code and not with what to do next on this screen.
const TEXTS: Record<string, string> = {
  PERSONAL_INFO_NOT_ALLOWED: '전화번호, 이메일, 주민등록번호는 쓸 수 없어요. 빼고 다시 보내 주세요.',
  MEMBER_REQUIRED: '이 지점에 다시 들어와 주세요.',
  BRANCH_NOT_FOUND: '그런 지점이 없어요. 초대 링크를 다시 확인해 주세요.',
  NICKNAME_TAKEN: '같은 닉네임이 있어요. 다른 닉네임으로 들어와 주세요.',
  BRANCH_FULL: '자리가 다 찼어요. 친구들과 새 지점을 열어 보세요.',
  NOT_ENOUGH_MEMBERS: '네 명이 모이면 질문할 수 있어요.',
  OPEN_QUESTION_EXISTS: '먼저 올린 질문이 끝나면 다시 물어볼 수 있어요.',
  SEAT_TAKEN: '대타가 먼저 정해졌어요. 답이 올라오면 누구인지 맞혀 보세요.',
  SEAT_LOST: '자리가 풀려서 보내지 못했어요. 쓰던 글은 그대로 있어요.',
  ALREADY_GUESSED: '이미 골랐어요. 한 번만 고를 수 있어요.',
  STATUS_CHANGED: '그사이 다음 단계로 넘어갔어요.',
  SKIP_LIMIT: '다른 소설은 한 시간에 5번까지 받을 수 있어요. 이 문장을 이어 쓰거나 나중에 다시 와 주세요.',
  REPORT_LIMIT: '신고는 한 시간에 5번까지 할 수 있어요. 나중에 다시 와 주세요.',
  WRITER_REQUIRED: '자리를 받지 못했어요. 이 브라우저가 쿠키를 막고 있지 않은지 확인하고 다시 눌러 주세요.',
  [UNREACHABLE]: '연결이 끊겨 보내지 못했을 수 있어요. 다시 눌러 주세요.',
}

/** Why something was not done and what to do next. `typed`: the person wrote something that is still there. */
export function refusalText(code: string, typed = false): string {
  if (typed && code === UNREACHABLE) {
    return '연결이 끊겨 보내지 못했을 수 있어요. 쓰던 글은 그대로 있으니 다시 보내 주세요.'
  }
  return TEXTS[code] ?? '보낸 내용을 받을 수 없어요. 다시 확인해 주세요.'
}
