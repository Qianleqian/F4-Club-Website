package edu.campus.routes

import edu.campus.model.*
import edu.campus.service.CampusService
import edu.campus.service.ActivityTranslation
import io.ktor.server.request.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal suspend fun translated(source: String, service: CampusService, translator: ActivityTranslation): ContentTranslation {
    val masked = service.maskTranslation(source) ?: return ContentTranslation(source, false, source)
    val result = withContext(Dispatchers.IO) { translator.translate(masked.text) } ?: return ContentTranslation(source, false, source)
    if (masked.originals.keys.any { !result.contains(it) }) return ContentTranslation(source, false, source)
    var restored: String = result
    masked.originals.forEach { (marker, original) -> restored = restored.replace(marker, original) }
    return ContentTranslation(restored, true, source)
}

fun Route.authRoutes(service: CampusService) {
    val translator = ActivityTranslation()
    get("/api/config") {
        call.respond(PublicConfig(Role.entries.none { System.getenv("BOOTSTRAP_${it.name}_PASSWORD") != null }))
    }
    get("/api/health") { call.respond(Message("ok")) }
    post("/api/auth/register") { call.respond(HttpStatusCode.Created, service.registerAccount(call.receive())) }
    post("/api/auth/login") {
        val user = service.login(call.receive())
        call.sessions.set(LoginSession(user.id))
        call.respond(user)
    }
    post("/api/auth/logout") { call.sessions.clear<LoginSession>(); call.respond(Message("已退出")) }
    get("/api/auth/me") { call.respond(service.current(call.userId())) }
    get("/api/messages") { call.respond(service.messages(call.userId())) }
    patch("/api/messages/{id}/read") { call.respond(service.markRead(call.userId(), call.recordId())) }
    get("/api/activities/{id}/history") { call.respond(service.history(call.userId(), call.recordId())) }
    get("/api/posts") { call.respond(service.publicPosts()) }
    get("/api/clubs") { call.respond(service.clubs()) }
    get("/api/activities") { call.respond(service.published(call.request.queryParameters["q"].orEmpty(), call.request.queryParameters["category"].orEmpty())) }
    get("/api/activities/{id}/translation") {
        val source = service.translationSource(call.recordId(), call.sessions.get<LoginSession>()?.userId, call.request.queryParameters["field"].orEmpty())
        call.respond(translated(source, service, translator))
    }
    get("/api/posts/{id}/translation") {
        val source = service.postTranslationSource(call.recordId(), call.sessions.get<LoginSession>()?.userId, call.request.queryParameters["field"].orEmpty())
        call.respond(translated(source, service, translator))
    }
    get("/api/clubs/{id}/translation") {
        val source = service.clubTranslationSource(call.recordId())
        call.respond(translated(source, service, translator))
    }
    get("/api/messages/{id}/translation") { call.respond(translated(service.privateTranslationSource(call.userId(), "messages", call.recordId(), call.request.queryParameters["field"].orEmpty()), service, translator)) }
    get("/api/reviews/{id}/translation") { call.respond(translated(service.privateTranslationSource(call.userId(), "reviews", call.recordId(), call.request.queryParameters["field"].orEmpty()), service, translator)) }
    get("/api/club-applications/{id}/translation") { call.respond(translated(service.privateTranslationSource(call.userId(), "club-applications", call.recordId(), call.request.queryParameters["field"].orEmpty()), service, translator)) }
}
