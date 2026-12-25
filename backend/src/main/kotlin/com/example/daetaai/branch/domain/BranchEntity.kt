package com.example.daetaai.branch.domain

import com.example.daetaai.support.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "branch")
class BranchEntity(
    name: String,
    openedAt: Instant,
) : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    @Column(name = "invite_code", nullable = false, unique = true, updatable = false, length = 22)
    val inviteCode: String = InviteCode.create()

    @Column(nullable = false, length = 20)
    val name: String = name.trim()

    @Column(name = "last_activity_at", nullable = false)
    var lastActivityAt: Instant = openedAt
        protected set

    fun recordActivity(at: Instant) {
        lastActivityAt = at
    }

    companion object {
        const val MIN_MEMBERS_TO_ASK = 4
        const val MAX_MEMBERS = 20
    }
}
