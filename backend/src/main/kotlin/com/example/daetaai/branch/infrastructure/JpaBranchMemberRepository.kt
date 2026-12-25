package com.example.daetaai.branch.infrastructure

import com.example.daetaai.branch.domain.BranchMemberEntity
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface JpaBranchMemberRepository : JpaRepository<BranchMemberEntity, UUID> {
    fun countByBranchId(branchId: UUID): Int

    fun existsByBranchIdAndNicknameKey(branchId: UUID, nicknameKey: String): Boolean

    fun findByBranchIdAndTokenHash(branchId: UUID, tokenHash: String): BranchMemberEntity?

    fun findAllByBranchIdOrderByJoinedAt(branchId: UUID): List<BranchMemberEntity>
}
