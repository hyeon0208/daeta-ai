package com.example.daetaai.novel.domain

import com.example.daetaai.support.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/** 한 소설에 다음 문장을 쓸 수 있는 5분. 번호는 추측할 수 없고, 소설이 무엇인지는 쓰는 사람에게도 알리지 않는다. */
@Entity
@Table(name = "turn", indexes = [Index(name = "ix_turn_writer_ends_at", columnList = "writer_id, ends_at")])
class TurnEntity(
    novelId: UUID,
    writerId: UUID,
    endsAt: Instant,
) : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    @Column(name = "novel_id", nullable = false, updatable = false)
    val novelId: UUID = novelId

    @Column(name = "writer_id", nullable = false, updatable = false)
    val writerId: UUID = writerId

    @Column(name = "ends_at", nullable = false, updatable = false)
    val endsAt: Instant = endsAt

    @Column(name = "written_at")
    var writtenAt: Instant? = null
        protected set

    @Column(name = "released_at")
    var releasedAt: Instant? = null
        protected set

    /** 앞 문장을 신고하고 내놓은 자리. 다른 소설 받기와 따로 센다. */
    @Column(name = "reported_at")
    var reportedAt: Instant? = null
        protected set

    /** 시각이 같으면 끝난 것으로 본다. */
    fun isOpen(now: Instant): Boolean =
        writtenAt == null && releasedAt == null && now < endsAt

    fun write(now: Instant) {
        check(isOpen(now)) { "The turn has ended." }
        writtenAt = now
    }

    fun release(now: Instant) {
        check(isOpen(now)) { "The turn has ended." }
        releasedAt = now
    }

    fun report(now: Instant) {
        release(now)
        reportedAt = now
    }
}
