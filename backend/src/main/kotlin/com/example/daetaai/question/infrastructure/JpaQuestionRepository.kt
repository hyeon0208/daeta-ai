package com.example.daetaai.question.infrastructure

import com.example.daetaai.question.domain.QuestionEntity
import jakarta.persistence.LockModeType
import java.util.UUID
import org.springframework.data.domain.Limit
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock

interface JpaQuestionRepository : JpaRepository<QuestionEntity, UUID> {
    fun findByIdAndBranchId(id: UUID, branchId: UUID): QuestionEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findForUpdateByIdAndBranchId(id: UUID, branchId: UUID): QuestionEntity?

    fun findAllByBranchIdOrderByAskedAtDesc(branchId: UUID, limit: Limit): List<QuestionEntity>

    fun findFirstByBranchIdAndAskerIdOrderByAskedAtDesc(branchId: UUID, askerId: UUID): QuestionEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findFirstForUpdateByBranchIdAndAskerIdOrderByAskedAtDesc(branchId: UUID, askerId: UUID): QuestionEntity?
}
