package com.example.daetaai.branch.api

import com.example.daetaai.branch.application.dto.BranchResponse
import com.example.daetaai.branch.application.dto.InvitationResponse
import com.example.daetaai.branch.application.dto.JoinBranchRequest
import com.example.daetaai.branch.application.dto.MembershipResponse
import com.example.daetaai.branch.application.dto.OpenBranchRequest
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.annotations.tags.Tag

@Tag(name = "Branch")
@SecurityScheme(name = "memberToken", type = SecuritySchemeType.HTTP, scheme = "bearer")
interface BranchApi {
    @Operation(summary = "지점을 연다")
    fun openBranch(request: OpenBranchRequest): MembershipResponse

    @Operation(summary = "초대 링크로 온 사람이 지점 이름과 인원을 본다")
    fun getInvitation(inviteCode: String): InvitationResponse

    @Operation(summary = "닉네임을 정하고 들어온다")
    fun joinBranch(inviteCode: String, request: JoinBranchRequest): MembershipResponse

    @Operation(summary = "구성원, 점수, 질문 목록을 본다")
    @SecurityRequirement(name = "memberToken")
    fun getBranch(inviteCode: String, @Parameter(hidden = true) authorization: String?): BranchResponse
}
