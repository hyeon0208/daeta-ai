package com.example.daetaai.question.infrastructure

import java.util.UUID

interface MemberPoints {
    val memberId: UUID
    val points: Long
}
