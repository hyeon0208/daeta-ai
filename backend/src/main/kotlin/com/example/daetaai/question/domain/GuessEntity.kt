package com.example.daetaai.question.domain

import com.example.daetaai.support.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.util.UUID

/** 한 사람이 대타로 고른 사람. 대타의 고르는 척도 똑같이 남긴다. */
@Entity
@Table(
    name = "guess",
    uniqueConstraints = [UniqueConstraint(name = "uk_guess_once", columnNames = ["question_id", "guesser_id"])],
)
class GuessEntity(
    questionId: UUID,
    guesserId: UUID,
    pickedId: UUID,
) : BaseEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    lateinit var id: UUID
        protected set

    @Column(name = "question_id", nullable = false, updatable = false)
    val questionId: UUID = questionId

    @Column(name = "guesser_id", nullable = false, updatable = false)
    val guesserId: UUID = guesserId

    @Column(name = "picked_id", nullable = false, updatable = false)
    val pickedId: UUID = pickedId
}
