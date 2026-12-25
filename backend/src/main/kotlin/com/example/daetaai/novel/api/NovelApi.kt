package com.example.daetaai.novel.api

import com.example.daetaai.novel.application.dto.AddSentenceRequest
import com.example.daetaai.novel.application.dto.AddSentenceResponse
import com.example.daetaai.novel.application.dto.NovelPageResponse
import com.example.daetaai.novel.application.dto.NovelResponse
import com.example.daetaai.novel.application.dto.ShelfResponse
import com.example.daetaai.novel.application.dto.TurnResponse
import com.example.daetaai.novel.application.dto.WriterResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.annotations.tags.Tag
import java.util.UUID

@Tag(name = "Novel")
@SecurityScheme(name = "writerToken", type = SecuritySchemeType.HTTP, scheme = "bearer", description = "쓴 사람 표")
interface NovelApi {
    @Operation(summary = "쓰는 사람이 된다", description = "표는 이때 한 번만 내준다.")
    fun addWriter(): WriterResponse

    @Operation(summary = "쓸 소설 하나와 5분을 받는다", description = "잡고 있는 자리가 있으면 그대로 돌려준다.")
    @SecurityRequirement(name = "writerToken")
    fun takeTurn(@Parameter(hidden = true) authorization: String?): TurnResponse

    @Operation(summary = "잡고 있는 자리를 다시 본다")
    @SecurityRequirement(name = "writerToken")
    fun getCurrentTurn(@Parameter(hidden = true) authorization: String?): TurnResponse

    @Operation(summary = "자리를 내놓고 다른 소설을 받는다", description = "한 시간에 5번까지다.")
    @SecurityRequirement(name = "writerToken")
    fun skipTurn(turnId: UUID, @Parameter(hidden = true) authorization: String?): TurnResponse

    @Operation(summary = "다음 문장을 쓴다", description = "같은 자리로 같은 문장을 다시 보내면 처음과 같이 답한다.")
    @SecurityRequirement(name = "writerToken")
    fun addSentence(turnId: UUID, @Parameter(hidden = true) authorization: String?, request: AddSentenceRequest): AddSentenceResponse

    @Operation(summary = "완성된 소설을 새로 완성된 순서로 20편씩 본다")
    fun getFinishedNovels(@Parameter(description = "이 소설보다 먼저 완성된 것부터") before: UUID?): NovelPageResponse

    @Operation(summary = "완성된 소설을 읽는다", description = "쓴 사람 표를 함께 보내면 내 문장을 표시한다.")
    fun getNovel(novelId: UUID, @Parameter(hidden = true) authorization: String?): NovelResponse

    @Operation(summary = "내가 문장을 쓴 소설을 본다")
    @SecurityRequirement(name = "writerToken")
    fun getShelf(@Parameter(hidden = true) authorization: String?): ShelfResponse
}
