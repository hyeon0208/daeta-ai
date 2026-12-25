package com.example.daetaai.branch.domain

import com.example.daetaai.support.domain.BaseEntity
import com.example.daetaai.support.text.VisibleText
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.Instant
import java.util.Locale
import java.util.UUID

@Entity
@Table(
    name = "branch_member",
    uniqueConstraints = [UniqueConstraint(name = "uk_branch_member_nickname", columnNames = ["branch_id", "nickname_key"])],
)
class BranchMemberEntity(
    branchId: UUID,
    nickname: String,
    owner: Boolean,
    token: MemberToken,
    joinedAt: Instant,
) : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    @Column(name = "branch_id", nullable = false, updatable = false)
    val branchId: UUID = branchId

    @Column(nullable = false, length = 10)
    val nickname: String = nickname.trim()

    @Column(name = "nickname_key", nullable = false)
    val nicknameKey: String = nicknameKeyOf(nickname)

    @Column(nullable = false)
    val owner: Boolean = owner

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    val tokenHash: String = token.hash

    @Column(name = "age_confirmed_at", nullable = false)
    val ageConfirmedAt: Instant = joinedAt

    @Column(name = "joined_at", nullable = false)
    val joinedAt: Instant = joinedAt

    companion object {
        /** 눈으로 같은 닉네임이면 같은 값. 다른 사람인 척하지 못하게 한다. */
        fun nicknameKeyOf(nickname: String): String =
            VisibleText.withoutWhitespace(nickname).lowercase(Locale.ROOT)
    }
}
