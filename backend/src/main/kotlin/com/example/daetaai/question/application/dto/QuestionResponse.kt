package com.example.daetaai.question.application.dto

import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.question.domain.Department
import com.example.daetaai.question.domain.GuessEntity
import com.example.daetaai.question.domain.QuestionEntity
import com.example.daetaai.question.domain.QuestionStatus
import com.example.daetaai.question.domain.RevealDelay
import java.time.Instant
import java.util.UUID

/** 대타에 관한 것은 [reveal] 안에만 둔다. 고른 인원도 싣지 않는다: 대타가 골랐다고 말했는데 숫자가 그대로면 들킨다. */
data class QuestionResponse(
    val questionId: UUID,
    val text: String,
    val department: Department,
    val status: QuestionStatus,
    val revealDelay: RevealDelay,
    val askerNickname: String,
    val createdAt: Instant,
    val answerDueAt: Instant?,
    val answerText: String?,
    val revealDueAt: Instant?,
    val candidates: List<CandidateResponse>,
    val viewer: ViewerResponse,
    val reveal: RevealResponse?,
) {
    companion object {
        fun of(
            question: QuestionEntity,
            viewer: BranchMemberEntity,
            members: List<BranchMemberEntity>,
            guesses: List<GuessEntity>,
            now: Instant,
        ): QuestionResponse {
            val status = question.statusAt(now)

            return QuestionResponse(
                questionId = question.id,
                text = question.text,
                department = question.department,
                status = status,
                revealDelay = question.revealDelay,
                askerNickname = members.single { it.id == question.askerId }.nickname,
                createdAt = question.askedAt,
                answerDueAt = question.answerDueAt.takeIf { question.isWriting(viewer, now) },
                answerText = question.answerText,
                revealDueAt = question.revealAt.takeIf { status == QuestionStatus.GUESSING },
                candidates = question.candidatesFor(viewer, members, now).map(CandidateResponse::from),
                viewer = ViewerResponse.of(question, viewer, guesses.find { it.guesserId == viewer.id }?.pickedId, now),
                reveal = RevealResponse.of(question, viewer, members, guesses, now),
            )
        }
    }
}
