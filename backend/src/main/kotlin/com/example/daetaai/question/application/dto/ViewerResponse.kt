package com.example.daetaai.question.application.dto

import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.question.domain.QuestionEntity
import com.example.daetaai.question.domain.QuestionStatus
import java.time.Instant
import java.util.UUID

/** 부른 사람에 대한 것만. 답이 나온 뒤에는 대타에게도 다른 구성원과 같은 값을 준다. */
data class ViewerResponse(
    val asker: Boolean,
    val canClaim: Boolean,
    val writing: Boolean,
    val canGuess: Boolean,
    val guessedMemberId: UUID?,
    val counted: Boolean,
    val canReveal: Boolean,
) {
    companion object {
        fun of(question: QuestionEntity, viewer: BranchMemberEntity, guessedMemberId: UUID?, now: Instant): ViewerResponse {
            val status = question.statusAt(now)
            val asker = viewer.id == question.askerId

            return ViewerResponse(
                asker = asker,
                canClaim = status == QuestionStatus.WAITING && !asker,
                writing = question.isWriting(viewer, now),
                canGuess = status == QuestionStatus.GUESSING && guessedMemberId == null,
                guessedMemberId = guessedMemberId,
                counted = question.isInRound(viewer, now),
                canReveal = status == QuestionStatus.GUESSING && asker,
            )
        }
    }
}
