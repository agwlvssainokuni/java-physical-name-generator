// 全モジュール共通のJavaビルド設定。

plugins {
    java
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
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<JavaCompile>("compileJava") {
    val provider = objects.newInstance<ModulePathArgumentProvider>()
    provider.modulePath.from(classpath)
    options.compilerArgumentProviders.add(provider)
    classpath = files()
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
