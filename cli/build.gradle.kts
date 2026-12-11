plugins {
    id("pnamegen.spring-boot-application")
}

dependencies {
    implementation(project(":core"))
    implementation(libs.spring.boot.starter)
    implementation(libs.picocli.spring.boot.starter)

    testImplementation(libs.spring.boot.starter.test)
}
