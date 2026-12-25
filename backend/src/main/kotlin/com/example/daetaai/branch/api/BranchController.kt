package com.example.daetaai.branch.api

import com.example.daetaai.branch.application.BranchReadService
import com.example.daetaai.branch.application.BranchWriteService
import com.example.daetaai.branch.application.dto.BranchResponse
import com.example.daetaai.branch.application.dto.InvitationResponse
import com.example.daetaai.branch.application.dto.JoinBranchRequest
import com.example.daetaai.branch.application.dto.MembershipResponse
import com.example.daetaai.branch.application.dto.OpenBranchRequest
import jakarta.validation.Valid
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/branches", produces = [MediaType.APPLICATION_JSON_VALUE])
class BranchController(
    private val branchReadService: BranchReadService,
    private val branchWriteService: BranchWriteService,
) : BranchApi {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    override fun openBranch(@Valid @RequestBody request: OpenBranchRequest): MembershipResponse =
        branchWriteService.openBranch(request)

    @GetMapping("/{inviteCode}/invitation")
    override fun getInvitation(@PathVariable inviteCode: String): InvitationResponse =
        branchReadService.getInvitation(inviteCode)

    @PostMapping("/{inviteCode}/members")
    @ResponseStatus(HttpStatus.CREATED)
    override fun joinBranch(
        @PathVariable inviteCode: String,
        @Valid @RequestBody request: JoinBranchRequest,
    ): MembershipResponse =
        branchWriteService.joinBranch(inviteCode, request)

    @GetMapping("/{inviteCode}")
    override fun getBranch(
        @PathVariable inviteCode: String,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
    ): BranchResponse =
        branchReadService.getBranch(inviteCode, authorization)
}
