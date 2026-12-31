// 実行可能jar(bootJar)を生成するアプリケーションモジュール(cli/web/mcp)の共通設定。
// Spring Bootプラグインのjar形式(依存jarを入れ子で同梱)を用いる。cli・mcpはSpring自体には依存しない。

plugins {
    id("pnamegen.java-conventions")
    id("org.springframework.boot")
}

// 成果物は実行可能jar(bootJar)のみとし、使用しないplain jarの生成を省く。
tasks.named<Jar>("jar") {
    enabled = false
}
