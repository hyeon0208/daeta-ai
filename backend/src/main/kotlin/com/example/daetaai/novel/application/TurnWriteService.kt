package com.example.daetaai.novel.application

import com.example.daetaai.novel.application.dto.AddSentenceRequest
import com.example.daetaai.novel.application.dto.AddSentenceResponse
import com.example.daetaai.novel.application.dto.TurnResponse
import com.example.daetaai.novel.application.dto.WriterResponse
import com.example.daetaai.novel.domain.NovelEntity
import com.example.daetaai.novel.domain.PreparedSentences
import com.example.daetaai.novel.domain.SentenceEntity
import com.example.daetaai.novel.domain.SentenceLength
import com.example.daetaai.novel.domain.TurnEntity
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
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Limit
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** 잠그는 순서는 늘 사람, 소설이다. 사람을 잠가 두 탭의 요청이 차례로 처리되고, 자리와 시각은 잠근 뒤에 읽는다. */
@Service
@Transactional
class TurnWriteService(
    private val writerRepository: JpaWriterRepository,
    private val novelRepository: JpaNovelRepository,
    private val turnRepository: JpaTurnRepository,
    private val sentenceRepository: JpaSentenceRepository,
    private val clock: Clock,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun addWriter(): WriterResponse {
        val token = WriterToken.issue()
        writerRepository.save(WriterEntity(token = token, visitedAt = Instant.now(clock)))

        return WriterResponse.from(token)
    }

    fun takeTurn(authorization: String?): TurnResponse {
        val writer = lockWriter(authorization)
        val now = Instant.now(clock)
        writer.visit(now)

        return takeOpenOrNewTurn(writer, now)
    }

    fun skipTurn(authorization: String?, turnId: UUID): TurnResponse {
        val writer = lockWriter(authorization)
        val novel = lockNovelOf(turnId, writer)
        val turn = turnRepository.findByIdAndWriterId(turnId, writer.id) ?: throw BusinessException(ErrorCode.TURN_ENDED)
        val now = Instant.now(clock)
        writer.visit(now)
        if (!turn.isOpen(now)) throw BusinessException(ErrorCode.TURN_ENDED)
        if (turnRepository.countByWriterIdAndReleasedAtAfterAndReportedAtIsNull(writer.id, now - SKIP_WINDOW) >= SKIPS_PER_WINDOW) {
            throw BusinessException(ErrorCode.SKIP_LIMIT)
        }

        turn.release(now)
        novel.release()

        return takeNewTurn(writer, now)
    }

    fun reportPrevious(authorization: String?, turnId: UUID): TurnResponse {
        val writer = lockWriter(authorization)
        val novel = lockNovelOf(turnId, writer)
        val turn = turnRepository.findByIdAndWriterId(turnId, writer.id) ?: throw BusinessException(ErrorCode.TURN_ENDED)
        val now = Instant.now(clock)
        writer.visit(now)
        // 응답을 못 받고 다시 보낸 것이면 그때 받은 자리를 다시 준다.
        if (turn.reportedAt != null) return takeOpenOrNewTurn(writer, now)
        if (!turn.isOpen(now)) throw BusinessException(ErrorCode.TURN_ENDED)
        if (turnRepository.countByWriterIdAndReportedAtAfter(writer.id, now - REPORT_WINDOW) >= REPORTS_PER_WINDOW) {
            throw BusinessException(ErrorCode.REPORT_LIMIT)
        }

        turn.report(now)
        if (sentenceRepository.report(novel.id, sentenceRepository.getPrevious(novel.id).position, now) > 0) {
            // 신고 직전을 읽은 요청이 이 소설을 받지 못하게 자리를 비우지 않는다.
            novel.hold(now)
            logger.info("event=sentence_reported novelId={}", novel.id)
        } else {
            novel.release()
        }

        return takeNewTurn(writer, now)
    }

    fun addSentence(authorization: String?, turnId: UUID, request: AddSentenceRequest): AddSentenceResponse {
        val writer = lockWriter(authorization)
        val novel = lockNovelOf(turnId, writer)
        val turn = turnRepository.findByIdAndWriterId(turnId, writer.id) ?: throw BusinessException(ErrorCode.TURN_ENDED)
        val now = Instant.now(clock)
        writer.visit(now)
        val sentences = sentenceRepository.findAllByNovelIdOrderByPosition(novel.id)

        // 응답을 못 받고 다시 보낸 것이면 처음과 같은 성공으로 답한다.
        sentences.find { it.turnId == turn.id && it.text == request.text.trim() }
            ?.let { return AddSentenceResponse.of(novel, it, sentences) }
        if (!turn.isOpen(now)) throw BusinessException(ErrorCode.TURN_ENDED)
        if (SentenceLength.of(request.text) !in SentenceLength.SHORTEST..novel.longestSentence) {
            throw BusinessException(ErrorCode.INVALID_REQUEST)
        }

        val sentence = sentenceRepository.save(
            SentenceEntity(
                novelId = novel.id,
                position = sentences.last().position + 1,
                text = request.text,
                turnId = turn.id,
                writerId = writer.id,
            ),
        )
        turn.write(now)
        val ending = novel.fill(sentence.text, writer.id)
        logger.info("event=sentence_added novelId={}", novel.id)
        if (ending) {
            novel.finish(writerCount = (sentences + sentence).mapNotNull { it.writerId }.distinct().size, now = now)
            logger.info("event=novel_finished novelId={}", novel.id)
        }

        return AddSentenceResponse.of(novel, sentence, sentences + sentence)
    }

    private fun lockWriter(authorization: String?): WriterEntity =
        WriterToken.fromHeader(authorization)?.let { writerRepository.findForUpdateByTokenHash(it.hash) }
            ?: throw BusinessException(ErrorCode.WRITER_REQUIRED)

    /** 남의 자리거나, 그사이 운영자가 소설을 지웠으면 끝난 자리와 같다. */
    private fun lockNovelOf(turnId: UUID, writer: WriterEntity): NovelEntity =
        turnRepository.findNovelId(turnId, writer.id)?.let(novelRepository::findForUpdateById)
            ?: throw BusinessException(ErrorCode.TURN_ENDED)

    private fun takeOpenOrNewTurn(writer: WriterEntity, now: Instant): TurnResponse {
        val open = turnRepository.findFirstByWriterIdAndWrittenAtIsNullAndReleasedAtIsNullAndEndsAtAfter(writer.id, now)

        return if (open != null) turnResponseOf(open) else takeNewTurn(writer, now)
    }

    private fun takeNewTurn(writer: WriterEntity, now: Instant): TurnResponse {
        val novel = novelRepository.findWritableForUpdate(writer.id, now, now - SKIP_WINDOW, Limit.of(1)).firstOrNull()
            ?: startNovel()
        val turn = turnRepository.save(TurnEntity(novelId = novel.id, writerId = writer.id, endsAt = novel.hold(now)))
        logger.info("event=turn_taken novelId={}", novel.id)

        return turnResponseOf(turn)
    }

    private fun startNovel(): NovelEntity {
        val text = PreparedSentences.of(novelRepository.count())
        val novel = novelRepository.save(NovelEntity(firstSentence = text))
        sentenceRepository.save(SentenceEntity(novelId = novel.id, position = 0, text = text))

        return novel
    }

    private fun turnResponseOf(turn: TurnEntity): TurnResponse =
        TurnResponse.of(
            turn = turn,
            novel = novelRepository.getReferenceById(turn.novelId),
            previous = sentenceRepository.getPrevious(turn.novelId),
        )

    private companion object {
        val SKIP_WINDOW: Duration = Duration.ofHours(1)
        const val SKIPS_PER_WINDOW = 5
        val REPORT_WINDOW: Duration = Duration.ofHours(1)
        const val REPORTS_PER_WINDOW = 5
    }
}
