package com.example.daetaai.novel.infrastructure

import com.example.daetaai.novel.domain.ReviewState
import com.example.daetaai.novel.domain.SentenceEntity
import java.util.UUID

/** 다음 사람이 보고 이어 쓸 문장. 운영자가 지운 문장은 건너뛴다. 준비한 첫 문장은 지우지 않아 늘 하나는 있다. */
fun JpaSentenceRepository.getPrevious(novelId: UUID): SentenceEntity =
    checkNotNull(findFirstByNovelIdAndReviewStateNotOrderByPositionDesc(novelId, ReviewState.REMOVED))
