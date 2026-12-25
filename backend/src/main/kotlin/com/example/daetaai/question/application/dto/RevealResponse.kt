package com.example.daetaai.question.application.dto

import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.question.domain.GuessEntity
import com.example.daetaai.question.domain.QuestionEntity
import com.example.daetaai.question.domain.QuestionStatus
import java.time.Instant
import java.util.UUID

data class RevealResponse(
    val substituteMemberId: UUID,
    val substituteNickname: String,
    val correctNicknames: List<String>,
    val fooledCount: Int,
    val myGuessCorrect: Boolean?,
    val revealedAt: Instant,
) {
    companion object {
        /** 공개되기 전에는 null이다. */
        fun of(
            question: QuestionEntity,
            viewer: BranchMemberEntity,
            members: List<BranchMemberEntity>,
            guesses: List<GuessEntity>,
            now: Instant,
        ): RevealResponse? {
            if (question.statusAt(now) != QuestionStatus.REVEALED) return null

            val substitute = members.single { it.id == question.substituteId }
            val pickedBy = guesses.associate { it.guesserId to it.pickedId }
            val (correct, fooled) = members
                .filter { it.id in pickedBy && question.countsGuessOf(it, now) }
                .partition { pickedBy[it.id] == substitute.id }

            return RevealResponse(
                substituteMemberId = substitute.id,
                substituteNickname = substitute.nickname,
                correctNicknames = correct.map { it.nickname },
                fooledCount = fooled.size,
                myGuessCorrect = pickedBy[viewer.id]?.takeIf { viewer.id != substitute.id }?.let { it == substitute.id },
                revealedAt = checkNotNull(question.revealAt),
            )
        }
    }
}
