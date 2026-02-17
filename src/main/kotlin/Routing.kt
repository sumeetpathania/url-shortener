package com.example

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*

fun Application.configureRouting(repository: UrlRepository) {
    val baseUrl = environment.config.propertyOrNull("app.baseUrl")?.getString() ?: "http://localhost:8080"

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Internal server error"))
        }
    }

    routing {
        get("/") {
            call.respondText("URL Shortener API")
        }

        get("/health") {
            call.respondText("ok")
        }

        post("/shorten") {
            val req = call.receive<ShortenRequest>()

            val validationError = UrlService.validateUrl(req.longUrl)
            if (validationError != null) {
                call.respond(HttpStatusCode.BadRequest, ErrorResponse(validationError))
                return@post
            }

            val sanitizedUrl = UrlService.sanitizeUrl(req.longUrl)

            val existingCode = repository.findByLongUrl(sanitizedUrl)
            if (existingCode != null) {
                call.respond(HttpStatusCode.OK, ShortenResponse(existingCode, "$baseUrl/$existingCode"))
                return@post
            }

            val code = UrlService.generateUniqueShortCode(repository)
            repository.save(UrlEntity(code, sanitizedUrl))
            call.respond(HttpStatusCode.Created, ShortenResponse(code, "$baseUrl/$code"))
        }

        get("/stats/{code}") {
            val code = call.parameters["code"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing short code"))

            val stats = repository.getStats(code)
            if (stats != null) {
                call.respond(StatsResponse(stats.shortCode, stats.longUrl, stats.clickCount, stats.createdAt))
            } else {
                call.respond(HttpStatusCode.NotFound, ErrorResponse("Short link not found"))
            }
        }

        get("/{code}") {
            val code = call.parameters["code"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Missing short code"))

            val longUrl = repository.findByCode(code)
            if (longUrl != null) {
                repository.incrementClickCount(code)
                call.respondRedirect(longUrl)
            } else {
                call.respond(HttpStatusCode.NotFound, ErrorResponse("Short link not found"))
            }
        }
    }
}