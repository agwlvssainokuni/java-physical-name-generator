import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension

plugins {
    id("io.spring.dependency-management") version "1.1.7" apply false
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
            dependency("org.junit.jupiter:junit-jupiter:5.11.4")
            dependency("org.junit.platform:junit-platform-launcher:1.11.4")
            dependency("net.jqwik:jqwik:1.9.1")
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}
