package com.example.daetaai.question.api

import com.example.daetaai.question.application.QuestionReadService
import com.example.daetaai.question.application.QuestionWriteService
import com.example.daetaai.question.application.dto.AskQuestionRequest
import com.example.daetaai.question.application.dto.AskQuestionResponse
import com.example.daetaai.question.application.dto.GuessRequest
import com.example.daetaai.question.application.dto.QuestionResponse
import com.example.daetaai.question.application.dto.SubmitAnswerRequest
import jakarta.validation.Valid
import java.util.UUID
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/branches/{inviteCode}/questions", produces = [MediaType.APPLICATION_JSON_VALUE])
class QuestionController(
    private val questionReadService: QuestionReadService,
    private val questionWriteService: QuestionWriteService,
) : QuestionApi {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    override fun askQuestion(
        @PathVariable inviteCode: String,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
        @Valid @RequestBody request: AskQuestionRequest,
    ): AskQuestionResponse =
        questionWriteService.askQuestion(inviteCode, authorization, request)

    @GetMapping("/{questionId}")
    override fun getQuestion(
        @PathVariable inviteCode: String,
        @PathVariable questionId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
    ): QuestionResponse =
        questionReadService.getQuestion(inviteCode, authorization, questionId)

    @PostMapping("/{questionId}/substitute")
    override fun claimSubstitute(
        @PathVariable inviteCode: String,
        @PathVariable questionId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
    ): QuestionResponse =
        questionWriteService.claimSubstitute(inviteCode, authorization, questionId)

    @PostMapping("/{questionId}/answer")
    override fun submitAnswer(
        @PathVariable inviteCode: String,
        @PathVariable questionId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
        @Valid @RequestBody request: SubmitAnswerRequest,
    ): QuestionResponse =
        questionWriteService.submitAnswer(inviteCode, authorization, questionId, request)

    @PostMapping("/{questionId}/guess")
    override fun submitGuess(
        @PathVariable inviteCode: String,
        @PathVariable questionId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
        @RequestBody request: GuessRequest,
    ): QuestionResponse =
        questionWriteService.submitGuess(inviteCode, authorization, questionId, request)

    @PostMapping("/{questionId}/reveal")
    override fun revealSubstitute(
        @PathVariable inviteCode: String,
        @PathVariable questionId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
    ): QuestionResponse =
        questionWriteService.revealSubstitute(inviteCode, authorization, questionId)
}
