package com.example.daetaai.novel.application

import com.example.daetaai.novel.application.dto.NovelPageResponse
import com.example.daetaai.novel.application.dto.NovelResponse
import com.example.daetaai.novel.application.dto.NovelSummaryResponse
import com.example.daetaai.novel.application.dto.ShelfResponse
import com.example.daetaai.novel.application.dto.TurnResponse
import com.example.daetaai.novel.application.dto.WritingNovelResponse
import com.example.daetaai.novel.domain.NovelEntity
import com.example.daetaai.novel.domain.WriterEntity
import com.example.daetaai.novel.domain.WriterToken
import com.example.daetaai.novel.infrastructure.JpaNovelRepository
import com.example.daetaai.novel.infrastructure.JpaSentenceRepository
import com.example.daetaai.novel.infrastructure.JpaTurnRepository
import com.example.daetaai.novel.infrastructure.JpaWriterRepository
import com.example.daetaai.novel.infrastructure.getPrevious
import com.example.daetaai.support.error.BusinessException
import com.example.daetaai.support.error.ErrorCode
import java.time.Clock
import java.time.Instant
import java.util.UUID
import org.springframework.data.domain.Limit
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NovelReadService(
    private val writerRepository: JpaWriterRepository,
    private val novelRepository: JpaNovelRepository,
    private val turnRepository: JpaTurnRepository,
    private val sentenceRepository: JpaSentenceRepository,
    private val clock: Clock,
) {
    @Transactional(readOnly = true)
    fun getCurrentTurn(authorization: String?): TurnResponse {
        val writer = getWriter(authorization)
        val turn = turnRepository
            .findFirstByWriterIdAndWrittenAtIsNullAndReleasedAtIsNullAndEndsAtAfter(writer.id, Instant.now(clock))
            ?: throw BusinessException(ErrorCode.TURN_NOT_FOUND)

        return TurnResponse.of(
            turn = turn,
            novel = novelRepository.getReferenceById(turn.novelId),
            previous = sentenceRepository.getPrevious(turn.novelId),
        )
    }

    /** [before]보다 먼저 완성된 소설부터. 새 소설이 완성돼도 다음 쪽이 밀리지 않는다. */
    @Transactional(readOnly = true)
    fun getFinishedNovels(before: UUID?): NovelPageResponse {
        val limit = Limit.of(PAGE_SIZE + 1)
        val novels = if (before == null) {
            novelRepository.findFinished(limit)
        } else {
            val last = novelRepository.findById(before).orElse(null)
            val finishedAt = last?.finishedAt ?: throw BusinessException(ErrorCode.NOVEL_NOT_FOUND)
            novelRepository.findFinishedBefore(finishedAt, last.id, limit)
        }

        return NovelPageResponse(novels = getSummaries(novels.take(PAGE_SIZE)), hasNext = novels.size > PAGE_SIZE)
    }

    @Transactional(readOnly = true)
    fun getNovel(novelId: UUID, authorization: String?): NovelResponse {
        val novel = novelRepository.findById(novelId).orElseThrow { BusinessException(ErrorCode.NOVEL_NOT_FOUND) }
        if (novel.finishedAt == null) throw BusinessException(ErrorCode.NOVEL_NOT_FINISHED)

        return NovelResponse.of(
            novel = novel,
            sentences = sentenceRepository.findAllByNovelIdOrderByPosition(novel.id),
            readerId = findWriter(authorization)?.id,
        )
    }

    /** 완성을 기다리며 책장만 보러 오는 것도 방문이다. 그래서 읽기지만 마지막 방문을 적는다. */
    @Transactional
    fun getShelf(authorization: String?): ShelfResponse {
        val writer = getWriter(authorization)
        writer.visit(Instant.now(clock))
        val mine = sentenceRepository.findAllByWriterIdOrderByCreatedAtDesc(writer.id).groupBy { it.novelId }
        val novels = novelRepository.findAllById(mine.keys).associateBy { it.id }
        val (finished, writing) = mine.keys.map { novels.getValue(it) }.partition { it.finishedAt != null }

        return ShelfResponse(
            finished = getSummaries(finished.sortedByDescending { it.finishedAt }),
            writing = writing.map { WritingNovelResponse.of(it, mine.getValue(it.id)) },
        )
    }

    private fun getSummaries(novels: List<NovelEntity>): List<NovelSummaryResponse> {
        val firsts = sentenceRepository.findAllByNovelIdInAndPosition(novels.map { it.id }, 0).associateBy { it.novelId }

        return novels.map { NovelSummaryResponse.of(it, firsts.getValue(it.id)) }
    }

    private fun getWriter(authorization: String?): WriterEntity =
        findWriter(authorization) ?: throw BusinessException(ErrorCode.WRITER_REQUIRED)

    private fun findWriter(authorization: String?): WriterEntity? =
        WriterToken.fromHeader(authorization)?.let { writerRepository.findByTokenHash(it.hash) }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
