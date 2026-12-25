package com.example.daetaai.support.error

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val status: HttpStatus,
    val message: String,
) {
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "보낸 내용을 다시 확인해 주세요."),
    PERSONAL_INFO_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "전화번호, 이메일, 주민등록번호는 쓸 수 없어요."),
    MEMBER_REQUIRED(HttpStatus.UNAUTHORIZED, "이 지점에 먼저 들어와 주세요."),
    BRANCH_NOT_FOUND(HttpStatus.NOT_FOUND, "그런 지점이 없어요. 초대 링크를 확인해 주세요."),
    NICKNAME_TAKEN(HttpStatus.CONFLICT, "이 지점에 같은 닉네임이 있어요."),
    BRANCH_FULL(HttpStatus.CONFLICT, "이 지점은 자리가 다 찼어요."),
}
