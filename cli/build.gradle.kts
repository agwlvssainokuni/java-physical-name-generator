plugins {
    // Springは使用しない。依存jarを入れ子で同梱した実行可能jar(bootJar)の生成にのみSpring Bootプラグインを用いる。
    id("pnamegen.spring-boot-application")
}

// cliの`-V`で表示するバージョンを、リソースファイルに埋め込む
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
    implementation(libs.slf4j.api)
    runtimeOnly(libs.slf4j.simple)
}
