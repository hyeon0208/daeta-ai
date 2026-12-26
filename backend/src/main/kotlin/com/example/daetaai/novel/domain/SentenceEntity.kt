package com.example.daetaai.novel.domain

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
import jakarta.persistence.UniqueConstraint
import java.time.Instant
import java.util.UUID
import org.hibernate.annotations.ColumnDefault

/** 소설에 들어간 한 문장. 준비한 첫 문장은 [position]이 0이고 자리와 쓴 사람이 없다. */
@Entity
@Table(
    name = "sentence",
    indexes = [Index(name = "ix_sentence_writer", columnList = "writer_id")],
    uniqueConstraints = [
        UniqueConstraint(name = "uk_sentence_position", columnNames = ["novel_id", "position"]),
        UniqueConstraint(name = "uk_sentence_turn", columnNames = ["turn_id"]),
    ],
)
class SentenceEntity(
    novelId: UUID,
    position: Int,
    text: String,
    turnId: UUID? = null,
    writerId: UUID? = null,
) : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    @Column(name = "novel_id", nullable = false, updatable = false)
    val novelId: UUID = novelId

    @Column(nullable = false, updatable = false)
    val position: Int = position

    // 80자까지다. H2는 이모지를 두 칸으로 센다.
    @Column(nullable = false, updatable = false, length = 160)
    val text: String = text.trim()

    @Column(name = "turn_id", updatable = false)
    val turnId: UUID? = turnId

    @Column(name = "writer_id")
    var writerId: UUID? = writerId
        protected set

    // 신고와 운영자의 명령이 데이터베이스에서 바로 바꾼다.
    @Enumerated(EnumType.STRING)
    @ColumnDefault("'NONE'")
    @Column(name = "review_state", nullable = false, length = 10)
    var reviewState: ReviewState = ReviewState.NONE
        protected set

    @Column(name = "reported_at")
    var reportedAt: Instant? = null
        protected set

    val isPrepared: Boolean
        get() = position == 0
}
