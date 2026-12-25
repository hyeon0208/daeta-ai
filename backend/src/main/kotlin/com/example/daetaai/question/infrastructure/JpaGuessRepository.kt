package com.example.daetaai.question.infrastructure

import com.example.daetaai.question.domain.GuessEntity
import java.time.Instant
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface JpaGuessRepository : JpaRepository<GuessEntity, UUID> {
    fun findAllByQuestionId(questionId: UUID): List<GuessEntity>

    /** 공개된 질문에서 대타를 맞힌 수. */
    @Query(
        """
        SELECT g.guesserId AS memberId, COUNT(g) AS points
        FROM GuessEntity g
        JOIN QuestionEntity q ON q.id = g.questionId
        JOIN BranchMemberEntity m ON m.id = g.guesserId
        WHERE q.branchId = :branchId AND q.revealAt <= :now
          AND m.joinedAt <= q.claimedAt
          AND g.pickedId = q.substituteId
        GROUP BY g.guesserId
        """,
    )
    fun countCorrectByGuesser(branchId: UUID, now: Instant): List<MemberPoints>

    /** 공개된 질문에서 대타가 속인 사람 수. 대타 자신의 고르는 척은 빼고 센다. */
    @Query(
        """
        SELECT q.substituteId AS memberId, COUNT(g) AS points
        FROM GuessEntity g
        JOIN QuestionEntity q ON q.id = g.questionId
        JOIN BranchMemberEntity m ON m.id = g.guesserId
        WHERE q.branchId = :branchId AND q.revealAt <= :now
          AND m.joinedAt <= q.claimedAt
          AND g.pickedId <> q.substituteId AND g.guesserId <> q.substituteId
        GROUP BY q.substituteId
        """,
    )
    fun countFooledBySubstitute(branchId: UUID, now: Instant): List<MemberPoints>
}
