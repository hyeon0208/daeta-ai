package com.example.daetaai.support.error

import com.example.daetaai.support.logging.TraceIdFilter
import com.example.daetaai.support.validation.NoPersonalInfo
import java.sql.SQLException
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {
    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(BusinessException::class)
    fun handleBusiness(exception: BusinessException): ResponseEntity<ErrorResponse> =
        refusal(exception.errorCode, exception.message)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleInvalidFields(exception: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> =
        refusal(
            if (exception.fieldErrors.any { it.code == NoPersonalInfo::class.simpleName }) {
                ErrorCode.PERSONAL_INFO_NOT_ALLOWED
            } else {
                ErrorCode.INVALID_REQUEST
            },
        )

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadableBody(): ResponseEntity<ErrorResponse> =
        refusal(ErrorCode.INVALID_REQUEST)

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleInvalidRequest(exception: IllegalArgumentException): ResponseEntity<ErrorResponse> =
        response(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", exception.message ?: "The request is invalid.")

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(exception: Exception): ResponseEntity<ErrorResponse> {
        // 없는 주소, 틀린 방식처럼 Spring이 상태를 정해 둔 잘못된 요청은 오류가 아니다.
        val clientError = (exception as? org.springframework.web.ErrorResponse)?.takeIf { it.statusCode.is4xxClientError }
        if (clientError != null) {
            val status = HttpStatus.valueOf(clientError.statusCode.value())
            return response(status, status.name, status.reasonPhrase, clientError.headers)
        }

        logger.error("An unexpected system error occurred. {}", withoutMessages(exception))

        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "A temporary error occurred. Try again later.")
    }

    /** 오류의 종류와 위치. 오류 문장에는 저장하려던 값이나 요청 주소가 들어 있을 수 있어 뺀다. */
    private fun withoutMessages(exception: Throwable): String =
        generateSequence(exception) { it.cause }.take(MAX_CAUSES).joinToString("\nCaused by: ") { cause ->
            val sqlState = (cause as? SQLException)?.let { " SQLState=${it.sqlState}" }.orEmpty()
            cause.javaClass.name + sqlState + cause.stackTrace.joinToString("") { "\n\tat $it" }
        }

    private fun refusal(errorCode: ErrorCode, message: String = errorCode.message): ResponseEntity<ErrorResponse> {
        logger.info("event=refused code={}", errorCode.name)

        return response(errorCode.status, errorCode.name, message)
    }

    private fun response(
        status: HttpStatus,
        code: String,
        message: String,
        headers: HttpHeaders = HttpHeaders.EMPTY,
    ): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(status)
            .headers(headers)
            // 정하지 않으면 JSON을 받지 않는 요청에서 답을 쓰지 못하고, Spring과 Tomcat이 원래 오류의 문장을 로그에 적는다.
            .contentType(MediaType.APPLICATION_JSON)
            .body(ErrorResponse(code = code, message = message, traceId = MDC.get(TraceIdFilter.TRACE_ID_MDC_KEY) ?: ""))

    private companion object {
        const val MAX_CAUSES = 10
    }
}
