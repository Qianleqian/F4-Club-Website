# 利兹学院课程演示数据：Kotlin 导入

网站仍由 Kotlin/Ktor 运行，Gradle 使用 `build.gradle.kts` 和 `settings.gradle.kts`。`LeedsDemoImport.kt` 是 Kotlin/JVM 命令行工具，使用同一项目的 `State` 和 Kotlin 序列化检查数据格式。演示数据以 JSON 打包；网站继续使用现有 `LocalRepository` 文件，不依赖 SQLite 或 Python 运行。SQLite 仅为之前制作的独立展示资料。

工具在服务停止期间生成新的候选文件，不直接覆盖输入；检查账号、社团名称和重复导入，并保留旧数据。服务器脚本检查服务与版本、备份、导入并检查启动，失败时尝试恢复。现有数据和配置不打包。导入的数据仅是虚构样本，社团名前有“【演示】”。

学生 47、社长 8、教师 5、管理员 2；教师比例是演示假设，不代表学院实际比例。所有演示账号密码为 12345678，包含有权限的管理员；不适合公开互联网使用。网站尚不支持完整的取消报名、社长转让和分享历史，因此这几类历史不会被导入。

导入器由 `gradlew test installDist` 编译；使用应用依赖运行 `edu.campus.tools.LeedsDemoImportKt`，依次传入原始状态、演示 JSON、尚不存在的输出文件路径。服务器操作要先停止服务并备份，不要在运行时直接改写 JSON，因为 Ktor 将状态保存在内存中。
