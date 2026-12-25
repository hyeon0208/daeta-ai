package com.example.daetaai.novel.domain

import com.example.daetaai.support.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.Instant
import java.util.UUID

/** 소설을 이어 쓰는 사람. 이름도 계정도 없이 표로만 알아본다. */
@Entity
@Table(name = "writer", uniqueConstraints = [UniqueConstraint(name = "uk_writer_token", columnNames = ["token_hash"])])
class WriterEntity(
    token: WriterToken,
    visitedAt: Instant,
) : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    @Column(name = "token_hash", nullable = false, updatable = false, length = 64)
    val tokenHash: String = token.hash

    @Column(name = "last_visited_at", nullable = false)
    var lastVisitedAt: Instant = visitedAt
        protected set

    fun visit(now: Instant) {
        lastVisitedAt = now
    }
}
