import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.tasks.CompileClasspath
import org.gradle.process.CommandLineArgumentProvider

/**
 * コンパイル時の`--module-path`を明示的に渡すための引数プロバイダ。
 *
 * Gradleはモジュール記述子(module-info.class)やAutomatic-Module-Name属性を持たないjar
 * (kuromoji-ipadic/kuromoji-core)を自動ではmodule-pathに含めない。そのため、compileClasspath
 * 全体をmodule-pathとして渡し、javac自身がファイル名から自動モジュール名を導出する標準動作に委ねる。
 * 入力として宣言することで、up-to-date判定・ビルドキャッシュ・configuration cacheにも対応する。
 */
abstract class ModulePathArgumentProvider : CommandLineArgumentProvider {

    @get:CompileClasspath
    abstract val modulePath: ConfigurableFileCollection

    override fun asArguments(): Iterable<String> = listOf("--module-path", modulePath.asPath)
}
