package com.example.daetaai.novel.application

import com.example.daetaai.novel.application.dto.ReportSentenceResponse
import com.example.daetaai.novel.infrastructure.JpaNovelRepository
import com.example.daetaai.novel.infrastructure.JpaSentenceRepository
import com.example.daetaai.support.error.BusinessException
import com.example.daetaai.support.error.ErrorCode
import java.time.Clock
import java.time.Instant
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/** 읽는 사람의 신고. 표가 없는 사람도 하므로 누가 했는지는 남기지 않는다. */
@Service
@Transactional
class ReportWriteService(
    private val novelRepository: JpaNovelRepository,
    private val sentenceRepository: JpaSentenceRepository,
    private val clock: Clock,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun reportSentence(novelId: UUID, position: Int): ReportSentenceResponse {
        val novel = novelRepository.findById(novelId).orElseThrow { BusinessException(ErrorCode.NOVEL_NOT_FOUND) }
        if (novel.finishedAt == null) throw BusinessException(ErrorCode.NOVEL_NOT_FINISHED)

        if (sentenceRepository.report(novelId, position, Instant.now(clock)) > 0) {
            logger.info("event=sentence_reported novelId={}", novelId)
        }
        val sentence = sentenceRepository.findByNovelIdAndPosition(novelId, position)
            ?: throw BusinessException(ErrorCode.SENTENCE_NOT_FOUND)

        return ReportSentenceResponse.from(sentence)
    }
}
