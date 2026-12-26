package com.example.daetaai.novel.infrastructure

import com.example.daetaai.novel.domain.TurnEntity
import java.time.Instant
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface JpaTurnRepository : JpaRepository<TurnEntity, UUID> {
    fun findByIdAndWriterId(id: UUID, writerId: UUID): TurnEntity?

    fun findFirstByWriterIdAndWrittenAtIsNullAndReleasedAtIsNullAndEndsAtAfter(writerId: UUID, now: Instant): TurnEntity?

    fun countByWriterIdAndReleasedAtAfterAndReportedAtIsNull(writerId: UUID, after: Instant): Long

    fun countByWriterIdAndReportedAtAfter(writerId: UUID, after: Instant): Long
}
