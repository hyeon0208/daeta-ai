package com.example.daetaai.support.error

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val status: HttpStatus,
    val message: String,
) {
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "보낸 내용을 다시 확인해 주세요."),
    PERSONAL_INFO_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "전화번호, 이메일, 주민등록번호는 쓸 수 없어요."),
    MEMBER_REQUIRED(HttpStatus.UNAUTHORIZED, "이 지점에 먼저 들어와 주세요."),
    ASKER_ONLY(HttpStatus.FORBIDDEN, "질문한 사람만 먼저 공개할 수 있어요."),
    ASKER_CANNOT_SUBSTITUTE(HttpStatus.FORBIDDEN, "내가 올린 질문에는 대타로 설 수 없어요."),
    BRANCH_NOT_FOUND(HttpStatus.NOT_FOUND, "그런 지점이 없어요. 초대 링크를 확인해 주세요."),
    QUESTION_NOT_FOUND(HttpStatus.NOT_FOUND, "이 지점에 그런 질문이 없어요."),
    NICKNAME_TAKEN(HttpStatus.CONFLICT, "이 지점에 같은 닉네임이 있어요."),
    BRANCH_FULL(HttpStatus.CONFLICT, "이 지점은 자리가 다 찼어요."),
    NOT_ENOUGH_MEMBERS(HttpStatus.CONFLICT, "네 명이 모이면 질문할 수 있어요."),
    OPEN_QUESTION_EXISTS(HttpStatus.CONFLICT, "먼저 올린 질문이 끝나면 다시 질문할 수 있어요."),
    SEAT_TAKEN(HttpStatus.CONFLICT, "다른 사람이 먼저 대타가 됐어요."),
    SEAT_LOST(HttpStatus.CONFLICT, "지금은 내가 대타가 아니에요."),
    ALREADY_GUESSED(HttpStatus.CONFLICT, "이미 골랐어요. 한 번만 고를 수 있어요."),
    STATUS_CHANGED(HttpStatus.CONFLICT, "그사이 질문이 다음 단계로 넘어갔어요."),
    WRITER_REQUIRED(HttpStatus.UNAUTHORIZED, "이어 쓰기를 눌러 자리를 먼저 받아 주세요."),
    TURN_NOT_FOUND(HttpStatus.NOT_FOUND, "지금 잡고 있는 자리가 없어요."),
    TURN_ENDED(HttpStatus.CONFLICT, "이 자리는 끝났어요. 새 자리를 받아 주세요."),
    SKIP_LIMIT(HttpStatus.TOO_MANY_REQUESTS, "다른 소설은 한 시간에 5번까지 받을 수 있어요."),
    REPORT_LIMIT(HttpStatus.TOO_MANY_REQUESTS, "신고는 한 시간에 5번까지 할 수 있어요."),
    NOVEL_NOT_FOUND(HttpStatus.NOT_FOUND, "그런 소설이 없어요."),
    SENTENCE_NOT_FOUND(HttpStatus.NOT_FOUND, "그런 문장이 없어요."),
    NOVEL_NOT_FINISHED(HttpStatus.CONFLICT, "아직 쓰는 중인 소설이에요."),
}
