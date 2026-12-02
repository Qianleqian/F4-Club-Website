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
        val translated = withContext(Dispatchers.IO) { translator.translate(source) }
        call.respond(ContentTranslation(translated ?: source, translated != null, source))
    }
}
