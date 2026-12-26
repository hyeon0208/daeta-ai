package com.example.daetaai.novel.infrastructure

import com.example.daetaai.novel.domain.TurnEntity
import java.time.Instant
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface JpaTurnRepository : JpaRepository<TurnEntity, UUID> {
    /** 소설을 잠그기 전에 읽는 것. 자리 자체는 잠근 뒤에 읽어야 그사이 끝난 것을 안다. */
    @Query("select t.novelId from TurnEntity t where t.id = :id and t.writerId = :writerId")
    fun findNovelId(id: UUID, writerId: UUID): UUID?

    fun findByIdAndWriterId(id: UUID, writerId: UUID): TurnEntity?

    fun findFirstByWriterIdAndWrittenAtIsNullAndReleasedAtIsNullAndEndsAtAfter(writerId: UUID, now: Instant): TurnEntity?

    fun countByWriterIdAndReleasedAtAfterAndReportedAtIsNull(writerId: UUID, after: Instant): Long

    fun countByWriterIdAndReportedAtAfter(writerId: UUID, after: Instant): Long
}
