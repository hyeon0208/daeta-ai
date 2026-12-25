package com.example.daetaai.branch.application.dto

import com.example.daetaai.support.validation.NoPersonalInfo
import com.example.daetaai.support.validation.OneLineName
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Size

data class OpenBranchRequest(
    @field:Size(min = 1, max = 20)
    @field:OneLineName
    @field:NoPersonalInfo
    val branchName: String,
    @field:Size(min = 1, max = 10)
    @field:OneLineName
    @field:NoPersonalInfo
    val nickname: String,
    @field:AssertTrue
    val ageConfirmed: Boolean,
)
