plugins {
    id("pnamegen.spring-boot-application")
}

dependencies {
    implementation(project(":core"))
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.thymeleaf)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.actuator)

    testImplementation(libs.spring.boot.starter.test)
    // Spring Boot 4.1以降、MockMvcのテストサポート(@AutoConfigureMockMvc等)が
    // 専用モジュールへ分離されたため、明示的に依存を追加する。
    testImplementation(libs.spring.boot.webmvc.test)
    testImplementation(libs.spring.security.test)
}
