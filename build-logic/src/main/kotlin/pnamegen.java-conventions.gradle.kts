// 全モジュール共通のJavaビルド設定。

import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
    java
    jacoco
    id("net.ltgt.errorprone")
}

val libs = the<VersionCatalogsExtension>().named("libs")

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.findVersion("java").get().requiredVersion)
    }
}

dependencies {
    // Spring Boot BOMで全モジュールのライブラリバージョンを揃える(coreはSpringに依存しないが、
    // slf4j/jspecify/JUnit等のバージョン整合のためにBOMのみを利用する)。
    val bom = platform(libs.findLibrary("spring-boot-dependencies").get())
    implementation(bom)
    compileOnly(bom)
    testImplementation(bom)

    compileOnly(libs.findLibrary("jspecify").get())

    testImplementation(libs.findLibrary("junit-jupiter").get())
    testImplementation(libs.findLibrary("jqwik").get())
    testImplementation(libs.findLibrary("archunit").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())

    errorprone(libs.findLibrary("errorprone-core").get())
    errorprone(libs.findLibrary("nullaway").get())
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    // 警告(Error Proneの警告を含む)をエラーとして扱い、警告のない状態を保つ
    options.compilerArgs.add("-Werror")
    options.errorprone {
        // JSpecify注釈(@NullMarked/@Nullable)に基づくnull安全性をNullAwayでコンパイル時に検査する。
        // 検査対象は@NullMarkedを付与したコード(mainの全パッケージ)のみとし、違反はコンパイルエラーとする。
        check("NullAway", CheckSeverity.ERROR)
        option("NullAway:OnlyNullMarked", "true")
        option("NullAway:JSpecifyMode", "true")
    }
}

// テストコードはmainと同じパッケージに属し@NullMarkedが及ぶが、null安全性の検査対象外とする
// (異常系の検証のため意図的にnullを扱う、戻り値の非nullを前提にアサーションする等のため)。
tasks.named<JavaCompile>("compileTestJava") {
    options.errorprone.check("NullAway", CheckSeverity.OFF)
}

tasks.named<JavaCompile>("compileJava") {
    val provider = objects.newInstance<ModulePathArgumentProvider>()
    provider.modulePath.from(classpath)
    options.compilerArgumentProviders.add(provider)
    classpath = files()
}

// jarのファイル名にはバージョンを含めない(例: core.jar、cli.jar)。バージョンはマニフェストに記録する。
tasks.withType<Jar>().configureEach {
    archiveVersion = ""
    val title = project.name
    val version = project.version.toString()
    manifest {
        attributes("Implementation-Title" to title, "Implementation-Version" to version)
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// テストカバレッジ(JaCoCo)。テストの実行後にレポート(HTML・XML)を build/reports/jacoco/test/ に出力する
jacoco {
    toolVersion = libs.findVersion("jacoco").get().requiredVersion
}

tasks.named<Test>("test") {
    finalizedBy(tasks.named("jacocoTestReport"))
}

tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.named("test"))
    reports {
        xml.required = true
        html.required = true
    }
}
