package com.example.daetaai.question.api

import com.example.daetaai.question.application.dto.AskQuestionRequest
import com.example.daetaai.question.application.dto.AskQuestionResponse
import com.example.daetaai.question.application.dto.GuessRequest
import com.example.daetaai.question.application.dto.QuestionResponse
import com.example.daetaai.question.application.dto.SubmitAnswerRequest
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import java.util.UUID

@Tag(name = "Question")
@SecurityRequirement(name = "memberToken")
interface QuestionApi {
    @Operation(summary = "질문을 올린다")
    fun askQuestion(
        inviteCode: String,
        @Parameter(hidden = true) authorization: String?,
        request: AskQuestionRequest,
    ): AskQuestionResponse

    @Operation(summary = "질문 하나를 지금 단계대로 본다")
    fun getQuestion(inviteCode: String, questionId: UUID, @Parameter(hidden = true) authorization: String?): QuestionResponse

    @Operation(summary = "대타 자리에 선다", description = "이미 내가 서 있으면 그대로 성공한다.")
    fun claimSubstitute(inviteCode: String, questionId: UUID, @Parameter(hidden = true) authorization: String?): QuestionResponse

    @Operation(summary = "대타가 답을 낸다")
    fun submitAnswer(
        inviteCode: String,
        questionId: UUID,
        @Parameter(hidden = true) authorization: String?,
        request: SubmitAnswerRequest,
    ): QuestionResponse

    @Operation(
        summary = "대타가 누구였는지 한 번 고른다",
        description = "대타가 불러도 똑같이 성공하고, 점수와 '모두 골랐다'에는 넣지 않는다. 모두 고르면 응답이 바로 REVEALED다.",
    )
    fun submitGuess(
        inviteCode: String,
        questionId: UUID,
        @Parameter(hidden = true) authorization: String?,
        request: GuessRequest,
    ): QuestionResponse

    @Operation(summary = "질문한 사람이 먼저 공개한다", description = "이미 공개됐으면 그대로 성공한다.")
    fun revealSubstitute(inviteCode: String, questionId: UUID, @Parameter(hidden = true) authorization: String?): QuestionResponse
}
