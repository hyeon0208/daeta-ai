package com.example.daetaai.question.domain

import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.support.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** 질문 하나와 그 대타, 답. 단계는 저장하지 않고 시각에서 계산한다(docs/adr/0002). */
@Entity
@Table(name = "question", indexes = [Index(name = "ix_question_branch_asked_at", columnList = "branch_id, asked_at")])
class QuestionEntity(
    branchId: UUID,
    askerId: UUID,
    text: String,
    department: Department,
    revealDelay: RevealDelay,
    askedAt: Instant,
) : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    @Column(name = "branch_id", nullable = false, updatable = false)
    val branchId: UUID = branchId

    @Column(name = "asker_id", nullable = false, updatable = false)
    val askerId: UUID = askerId

    @Column(nullable = false, updatable = false, length = 300)
    val text: String = text.trim()

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    val department: Department = department

    @Enumerated(EnumType.STRING)
    @Column(name = "reveal_delay", nullable = false, updatable = false, length = 20)
    val revealDelay: RevealDelay = revealDelay

    @Column(name = "asked_at", nullable = false, updatable = false)
    val askedAt: Instant = askedAt

    /** 자리가 풀려도 지우지 않는다. 지금 대타인지는 [isWriting]으로 본다. */
    @Column(name = "substitute_id")
    var substituteId: UUID? = null
        protected set

    @Column(name = "claimed_at")
    var claimedAt: Instant? = null
        protected set

    @Column(name = "answer_text", length = 1000)
    var answerText: String? = null
        protected set

    @Column(name = "answered_at")
    var answeredAt: Instant? = null
        protected set

    /** 정체가 공개되는 시각. 답이 나올 때 정해지고 먼저 공개하면 당겨진다(docs/adr/0005). */
    @Column(name = "reveal_at")
    var revealAt: Instant? = null
        protected set

    fun statusAt(now: Instant): QuestionStatus =
        when {
            revealAt.hasPassed(now) -> QuestionStatus.REVEALED
            answeredAt != null -> QuestionStatus.GUESSING
            claimedAt != null && !answerDueAt.hasPassed(now) -> QuestionStatus.ANSWERING
            (askedAt + UNANSWERED_CLOSE).hasPassed(now) -> QuestionStatus.CLOSED
            else -> QuestionStatus.WAITING
        }

    val answerDueAt: Instant?
        get() = claimedAt?.plus(ANSWER_LIMIT)

    fun isWriting(member: BranchMemberEntity, now: Instant): Boolean =
        statusAt(now) == QuestionStatus.ANSWERING && member.id == substituteId

    /** 대타가 자리에 설 때 이미 있던 구성원인가. 선 사람이 없으면(자리가 풀렸으면) 모두 그렇다. */
    fun isInRound(member: BranchMemberEntity, now: Instant): Boolean =
        when (statusAt(now)) {
            QuestionStatus.WAITING, QuestionStatus.CLOSED -> true
            else -> member.joinedAt <= claimedAt
        }

    /** 이 사람이 고른 것이 점수와 "모두 골랐다"에 들어가나. 점수를 더하는 조회(JpaGuessRepository)도 같은 조건을 쓴다. */
    fun countsGuessOf(member: BranchMemberEntity, now: Instant): Boolean =
        member.id != substituteId && isInRound(member, now)

    /** [viewer]가 대타로 고를 수 있는 사람. */
    fun candidatesFor(viewer: BranchMemberEntity, members: List<BranchMemberEntity>, now: Instant): List<BranchMemberEntity> =
        if (statusAt(now) == QuestionStatus.GUESSING) {
            members.filter { it.id != askerId && it.id != viewer.id && isInRound(it, now) }
        } else {
            emptyList()
        }

    fun claim(member: BranchMemberEntity, now: Instant) {
        check(statusAt(now) == QuestionStatus.WAITING) { "The seat is not open." }
        substituteId = member.id
        claimedAt = now
    }

    fun answer(text: String, now: Instant) {
        check(statusAt(now) == QuestionStatus.ANSWERING) { "Nobody is in the seat." }
        answerText = text.trim()
        answeredAt = now
        revealAt = now + revealDelay.duration
    }

    fun reveal(now: Instant) {
        check(statusAt(now) == QuestionStatus.GUESSING) { "There is nothing to reveal." }
        revealAt = now
    }

    companion object {
        private val ANSWER_LIMIT = Duration.ofMinutes(10)
        private val UNANSWERED_CLOSE = Duration.ofHours(24)

        /** 시각이 같으면 지난 것으로 본다. */
        private fun Instant?.hasPassed(now: Instant): Boolean =
            this != null && this <= now
    }
}
