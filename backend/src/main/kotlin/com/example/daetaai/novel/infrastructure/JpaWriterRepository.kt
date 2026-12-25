package com.example.daetaai.novel.infrastructure

import com.example.daetaai.novel.domain.WriterEntity
import jakarta.persistence.LockModeType
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock

interface JpaWriterRepository : JpaRepository<WriterEntity, UUID> {
    fun findByTokenHash(tokenHash: String): WriterEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findForUpdateByTokenHash(tokenHash: String): WriterEntity?
}
