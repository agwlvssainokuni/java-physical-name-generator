// 実行可能jar(bootJar)を生成するSpring Bootアプリケーションモジュール(cli/web)の共通設定。

plugins {
    id("pnamegen.java-conventions")
    id("org.springframework.boot")
}

// 成果物は実行可能jar(bootJar)のみとし、使用しないplain jarの生成を省く。
tasks.named<Jar>("jar") {
    enabled = false
}
