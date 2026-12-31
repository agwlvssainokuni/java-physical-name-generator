plugins {
    // Springは使用しない。依存jarを入れ子で同梱した実行可能jar(bootJar)の生成にのみSpring Bootプラグインを用いる。
    id("pnamegen.spring-boot-application")
}

// `-V`とMCPのserverInfoで示すバージョンを、リソースファイルに埋め込む
tasks.named<ProcessResources>("processResources") {
    val version = project.version.toString()
    inputs.property("version", version)
    filesMatching("**/version.properties") {
        expand("version" to version)
    }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.picocli)
    implementation(libs.mcp.core)
    runtimeOnly(libs.mcp.json.jackson3)
    runtimeOnly(libs.slf4j.simple)
}
