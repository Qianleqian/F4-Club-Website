package edu.campus.tools

import edu.campus.model.State
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.*
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

private const val PREFIX = "leeds-demo-2026-"
private val fields = listOf("users", "clubs", "activities", "registrations", "notifications", "history",
    "clubApplications", "reminders", "posts", "reviews", "accountApplications", "clubMemberships")
private val json = Json { prettyPrint = true }

/** Merge a fictional data bundle into a stopped server's state without modifying either input. */
fun mergeDemoState(existingText: String, bundleText: String, now: LocalDateTime): String {
    val existing = json.parseToJsonElement(existingText).jsonObject
    val bundle = json.parseToJsonElement(bundleText).jsonObject
    json.decodeFromString<State>(existingText)
    val sample = bundle.getValue("state").jsonObject
    json.decodeFromString<State>(sample.toString())
    val generated = LocalDateTime.parse(bundle.getValue("generatedAt").jsonPrimitive.content)
    val shift = ChronoUnit.MINUTES.between(generated, now.withSecond(0).withNano(0))
    fun array(obj: JsonObject, field: String): JsonArray = obj[field]?.jsonArray ?: JsonArray(emptyList())
    fun field(row: JsonObject, name: String): String = row[name]?.jsonPrimitive?.contentOrNull.orEmpty()
    fun norm(value: String) = value.trim().lowercase(java.util.Locale.ROOT)
    val currentUsers = array(existing, "users").map { it.jsonObject }
    val importedUsers = array(sample, "users").map { it.jsonObject }
    require(currentUsers.none { field(it, "id").startsWith(PREFIX) }) { "演示数据已导入，拒绝重复导入" }
    val occupied = currentUsers.map { norm(field(it, "username")) }.toMutableSet()
    array(existing, "accountApplications").map { it.jsonObject }
        .filter { field(it, "status") == "PENDING" }.forEach { occupied.add(norm(field(it, "nickname"))) }
    val duplicateNames = importedUsers.map { field(it, "username") }.filter { norm(it) in occupied }
    require(duplicateNames.isEmpty()) { "账号名已存在，未更改数据：${duplicateNames.joinToString()}" }
    val names = array(existing, "clubs").map { norm(field(it.jsonObject, "name")) }.toSet()
    val clubs = array(sample, "clubs").map { field(it.jsonObject, "name") }.filter { norm(it) in names }
    require(clubs.isEmpty()) { "演示社团名称已存在：${clubs.joinToString()}" }
    val result = existing.toMutableMap()
    for (key in fields) {
        val old = array(existing, key)
        val add = array(sample, key)
        val existingIds = old.mapNotNull { it.jsonObject["id"]?.jsonPrimitive?.contentOrNull }.toSet()
        require(add.none { it.jsonObject["id"]?.jsonPrimitive?.contentOrNull in existingIds }) { "数据编号冲突：$key" }
        val shifted = if (key == "activities") add.map { value ->
            val activity = value.jsonObject.toMutableMap()
            listOf("deadline", "startsAt", "endsAt").forEach { dateField ->
                val date = activity[dateField]?.jsonPrimitive?.contentOrNull
                if (!date.isNullOrBlank()) activity[dateField] = JsonPrimitive(LocalDateTime.parse(date).plusMinutes(shift).toString())
            }
            JsonObject(activity)
        } else add
        result[key] = JsonArray(old + shifted)
    }
    val text = json.encodeToString(JsonObject.serializer(), JsonObject(result))
    json.decodeFromString<State>(text)
    return text
}

fun main(args: Array<String>) {
    require(args.size == 3) { "用法：LeedsDemoImportKt 原数据文件 演示数据文件 输出候选文件" }
    val input = Path.of(args[0]); val sample = Path.of(args[1]); val output = Path.of(args[2])
    val merged = mergeDemoState(Files.readString(input), Files.readString(sample), LocalDateTime.now(ZoneId.of("Asia/Shanghai")))
    Files.writeString(output, merged, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
    println("已生成候选数据：新增 62 个账号、8 个演示社团、24 场活动、30 条有效报名及 8 条社团成员申请。")
}
