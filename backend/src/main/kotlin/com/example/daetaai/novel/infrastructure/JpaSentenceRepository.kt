package com.example.daetaai.novel.infrastructure

import com.example.daetaai.novel.domain.SentenceEntity
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface JpaSentenceRepository : JpaRepository<SentenceEntity, UUID> {
    fun findFirstByNovelIdOrderByPositionDesc(novelId: UUID): SentenceEntity?

    fun findAllByNovelIdOrderByPosition(novelId: UUID): List<SentenceEntity>

    fun findAllByNovelIdInAndPosition(novelIds: Collection<UUID>, position: Int): List<SentenceEntity>

    fun findAllByWriterIdOrderByCreatedAtDesc(writerId: UUID): List<SentenceEntity>
}
