package com.example.daetaai.novel.domain

import com.example.daetaai.support.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** 소설 한 편. 자리가 언제 끝나는지도 여기 있어, 이 한 줄을 잠그면 자리와 길이가 함께 지켜진다. */
@Entity
@Table(name = "novel", indexes = [Index(name = "ix_novel_finished_at", columnList = "finished_at, id")])
class NovelEntity(
    firstSentence: String,
) : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    @Column(name = "filled_length", nullable = false)
    var filledLength: Int = SentenceLength.of(firstSentence)
        protected set

    @Column(name = "held_until")
    var heldUntil: Instant? = null
        protected set

    @Column(name = "last_writer_id")
    var lastWriterId: UUID? = null
        protected set

    @Column(name = "finished_at")
    var finishedAt: Instant? = null
        protected set

    @Column(name = "writer_count")
    var writerCount: Int? = null
        protected set

    val isLastTurn: Boolean
        get() = filledLength >= LAST_TURN_FROM

    /** 마지막 문장에 [ROOM_FOR_ENDING]자가 남도록, 끝이 가까우면 80자보다 짧아진다. */
    val longestSentence: Int
        get() = minOf(SentenceLength.LONGEST, (if (isLastTurn) FULL else FULL - ROOM_FOR_ENDING) - filledLength)

    fun hold(now: Instant): Instant =
        (now + TURN_LIMIT).also { heldUntil = it }

    fun release() {
        heldUntil = null
    }

    /** 문장이 들어간 만큼 찬다. 마지막 차례였으면 true이고, 부른 쪽이 [finish]한다. */
    fun fill(text: String, writerId: UUID): Boolean {
        val length = SentenceLength.of(text)
        check(finishedAt == null && length <= longestSentence) { "The sentence does not fit." }
        val ending = isLastTurn
        filledLength += length
        lastWriterId = writerId
        heldUntil = null
        return ending
    }

    fun finish(writerCount: Int, now: Instant) {
        this.writerCount = writerCount
        finishedAt = now
    }

    companion object {
        const val FULL = 400
        const val LAST_TURN_FROM = 320
        const val ROOM_FOR_ENDING = 30
        private val TURN_LIMIT = Duration.ofMinutes(5)
    }
}
