package com.example.daetaai.branch.infrastructure

import com.example.daetaai.branch.domain.BranchEntity
import jakarta.persistence.LockModeType
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock

interface JpaBranchRepository : JpaRepository<BranchEntity, UUID> {
    fun findByInviteCode(inviteCode: String): BranchEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findForUpdateByInviteCode(inviteCode: String): BranchEntity?
}
