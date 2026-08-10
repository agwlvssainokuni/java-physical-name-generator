import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension

plugins {
    id("io.spring.dependency-management") version "1.1.7" apply false
    id("org.springframework.boot") version "4.1.0" apply false
}

allprojects {
    group = "cherry.pnamegen"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "io.spring.dependency-management")

    configure<DependencyManagementExtension> {
        dependencies {
            dependency("com.atilika.kuromoji:kuromoji-ipadic:0.9.0")
            dependency("org.slf4j:slf4j-api:2.0.16")
            dependency("org.jspecify:jspecify:1.0.0")
            dependency("net.jqwik:jqwik:1.9.1")
            dependency("info.picocli:picocli-spring-boot-starter:4.7.7")
            dependency("info.picocli:picocli:4.7.7")
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}
