package com.example.daetaai.novel.api

import com.example.daetaai.novel.application.NovelReadService
import com.example.daetaai.novel.application.ReportWriteService
import com.example.daetaai.novel.application.TurnWriteService
import com.example.daetaai.novel.application.dto.AddSentenceRequest
import com.example.daetaai.novel.application.dto.AddSentenceResponse
import com.example.daetaai.novel.application.dto.NovelPageResponse
import com.example.daetaai.novel.application.dto.NovelResponse
import com.example.daetaai.novel.application.dto.ReportSentenceResponse
import com.example.daetaai.novel.application.dto.ShelfResponse
import com.example.daetaai.novel.application.dto.TurnResponse
import com.example.daetaai.novel.application.dto.WriterResponse
import jakarta.validation.Valid
import java.util.UUID
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1", produces = [MediaType.APPLICATION_JSON_VALUE])
class NovelController(
    private val novelReadService: NovelReadService,
    private val turnWriteService: TurnWriteService,
    private val reportWriteService: ReportWriteService,
) : NovelApi {
    @PostMapping("/writers")
    @ResponseStatus(HttpStatus.CREATED)
    override fun addWriter(): WriterResponse =
        turnWriteService.addWriter()

    @PostMapping("/turns")
    override fun takeTurn(@RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?): TurnResponse =
        turnWriteService.takeTurn(authorization)

    @GetMapping("/turns/current")
    override fun getCurrentTurn(@RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?): TurnResponse =
        novelReadService.getCurrentTurn(authorization)

    @PostMapping("/turns/{turnId}/skip")
    override fun skipTurn(
        @PathVariable turnId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
    ): TurnResponse =
        turnWriteService.skipTurn(authorization, turnId)

    @PostMapping("/turns/{turnId}/report")
    override fun reportPrevious(
        @PathVariable turnId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
    ): TurnResponse =
        turnWriteService.reportPrevious(authorization, turnId)

    @PostMapping("/turns/{turnId}/sentence")
    override fun addSentence(
        @PathVariable turnId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
        @Valid @RequestBody request: AddSentenceRequest,
    ): AddSentenceResponse =
        turnWriteService.addSentence(authorization, turnId, request)

    @GetMapping("/novels")
    override fun getFinishedNovels(@RequestParam(required = false) before: UUID?): NovelPageResponse =
        novelReadService.getFinishedNovels(before)

    @GetMapping("/novels/{novelId}")
    override fun getNovel(
        @PathVariable novelId: UUID,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
    ): NovelResponse =
        novelReadService.getNovel(novelId, authorization)

    @PostMapping("/novels/{novelId}/sentences/{position}/report")
    override fun reportSentence(@PathVariable novelId: UUID, @PathVariable position: Int): ReportSentenceResponse =
        reportWriteService.reportSentence(novelId, position)

    @GetMapping("/shelf")
    override fun getShelf(@RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?): ShelfResponse =
        novelReadService.getShelf(authorization)
}
