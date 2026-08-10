import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension

plugins {
    `java-library`
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

// coreはSpring Boot BOMを持たないため、JUnitのバージョンをここで明示的に固定する
// (cli/webはSpring Boot BOMが提供する整合バージョンに委ねるため、ここでは固定しない)。
configure<DependencyManagementExtension> {
    dependencies {
        dependency("org.junit.jupiter:junit-jupiter:5.11.4")
        dependency("org.junit.platform:junit-platform-launcher:1.11.4")
    }
}

dependencies {
    implementation("com.atilika.kuromoji:kuromoji-ipadic")
    implementation("org.slf4j:slf4j-api")
    compileOnly("org.jspecify:jspecify")

    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("net.jqwik:jqwik")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Gradleはモジュール記述子(module-info.class)やAutomatic-Module-Name属性を持たないjar
// (kuromoji-ipadic/kuromoji-core)を自動ではmodule-pathに含めないため、コンパイル時の
// module-pathを明示的にcompileClasspath全体に置き換える(javac自身がファイル名から
// 自動モジュール名を導出する標準動作に委ねる)。
tasks.named<JavaCompile>("compileJava") {
    doFirst {
        options.compilerArgs.addAll(listOf("--module-path", classpath.asPath))
        classpath = files()
    }
}
