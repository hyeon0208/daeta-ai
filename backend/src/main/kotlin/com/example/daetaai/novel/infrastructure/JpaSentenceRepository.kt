package com.example.daetaai.novel.infrastructure

import com.example.daetaai.novel.domain.ReviewState
import com.example.daetaai.novel.domain.SentenceEntity
import java.time.Instant
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface JpaSentenceRepository : JpaRepository<SentenceEntity, UUID> {
    fun findFirstByNovelIdAndReviewStateNotOrderByPositionDesc(novelId: UUID, reviewState: ReviewState): SentenceEntity?

    fun findByNovelIdAndPosition(novelId: UUID, position: Int): SentenceEntity?

    fun findAllByNovelIdOrderByPosition(novelId: UUID): List<SentenceEntity>

    fun findAllByNovelIdInAndPosition(novelIds: Collection<UUID>, position: Int): List<SentenceEntity>

    fun findAllByWriterIdOrderByCreatedAtDesc(writerId: UUID): List<SentenceEntity>

    /** 아무도 처리하지 않은 문장만 가린다. 한 번의 UPDATE라 운영자의 처리와 겹쳐도 덮어쓰지 않는다. 준비한 첫 문장은 빼고, 가렸으면 1이다. */
    @Modifying
    @Query(
        """
        update SentenceEntity s set s.reviewState = REPORTED, s.reportedAt = :now
        where s.novelId = :novelId and s.position = :position and s.position > 0 and s.reviewState = NONE
        """,
    )
    fun report(novelId: UUID, position: Int, now: Instant): Int
}
