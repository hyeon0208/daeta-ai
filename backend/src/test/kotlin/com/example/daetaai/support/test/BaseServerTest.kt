package com.example.daetaai.support.test

import java.net.Socket
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest

/** 실제 포트에 서버를 띄운다. 서버(Tomcat) 자체가 하는 일은 MockMvc로 볼 수 없다. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class BaseServerTest : BaseControllerTest() {
    @Value("\${local.server.port}")
    private var port: Int = 0

    private val client = HttpClient.newHttpClient()

    protected fun send(
        method: String,
        path: String,
        accept: String,
        body: String? = null,
        contentType: String = "application/json",
    ): HttpResponse<String> =
        client.send(
            HttpRequest.newBuilder(URI("http://localhost:$port$path"))
                .header("Content-Type", contentType)
                .header("Accept", accept)
                .method(method, body?.let(HttpRequest.BodyPublishers::ofString) ?: HttpRequest.BodyPublishers.noBody())
                .build(),
            HttpResponse.BodyHandlers.ofString(),
        )

    /** HTTP 클라이언트가 고쳐 보내거나 거절하는 주소를 그대로 보내고 첫 줄을 돌려준다. */
    protected fun sendRaw(path: String): String =
        Socket("localhost", port).use { socket ->
            socket.getOutputStream().write("GET $path HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n".toByteArray())
            socket.getInputStream().bufferedReader().readLine()
        }
}
