package com.example.daetaai.novel.infrastructure

import com.example.daetaai.novel.domain.NovelEntity
import jakarta.persistence.LockModeType
import jakarta.persistence.QueryHint
import java.time.Instant
import java.util.UUID
import org.springframework.data.domain.Limit
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints

interface JpaNovelRepository : JpaRepository<NovelEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findForUpdateById(id: UUID): NovelEntity?

    /**
     * 이 사람이 쓸 수 있는 소설 가운데 가장 많이 찬 것을 잠근다. 남이 잠근 소설은 기다리지 않고 건너뛴다.
     * [passedAfter] 뒤에 내놓았거나 쓰지 않고 시간을 넘긴 소설은 뺀다. 빼지 않으면 한 사람이 한 소설을 계속 붙잡을 수 있다.
     * 잠그는 사이 바뀐 소설은 데이터베이스가 소설 한 줄의 조건만 다시 걸러 준다. 신고된 문장은 다른 표에 있어 거르지 못하므로,
     * 신고할 때 heldUntil을 뒤로 미룬다.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(QueryHint(name = "jakarta.persistence.lock.timeout", value = SKIP_LOCKED))
    @Query(
        """
        select n from NovelEntity n
        where n.finishedAt is null
          and (n.heldUntil is null or n.heldUntil <= :now)
          and (n.lastWriterId is null or n.lastWriterId <> :writerId)
          and n.id not in (
            select t.novelId from TurnEntity t
            where t.writerId = :writerId
              and t.writtenAt is null
              and coalesce(t.releasedAt, t.endsAt) > :passedAfter
          )
          and not exists (
            select s.id from SentenceEntity s
            where s.novelId = n.id and s.reviewState = REPORTED
          )
        order by n.filledLength desc, n.id
        """,
    )
    fun findWritableForUpdate(writerId: UUID, now: Instant, passedAfter: Instant, limit: Limit): List<NovelEntity>

    @Query("select n from NovelEntity n where n.finishedAt is not null order by n.finishedAt desc, n.id desc")
    fun findFinished(limit: Limit): List<NovelEntity>

    @Query(
        """
        select n from NovelEntity n
        where n.finishedAt < :finishedAt or (n.finishedAt = :finishedAt and n.id < :id)
        order by n.finishedAt desc, n.id desc
        """,
    )
    fun findFinishedBefore(finishedAt: Instant, id: UUID, limit: Limit): List<NovelEntity>

    private companion object {
        const val SKIP_LOCKED = "-2"
    }
}
