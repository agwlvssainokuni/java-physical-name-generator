# pnamegen-mcp

日本語論理名から物理名への変換を、AIエージェントにツールとして提供する[MCP(Model Context Protocol)](https://modelcontextprotocol.io/)サーバです。標準入出力(stdio)で通信します。

AIエージェントがテーブル定義やコードを書くときに、訳語をその都度考えるのではなく、辞書に基づいて命名を揃えられるようにすることを目的とします。

## ビルド

```sh
./gradlew :mcp:bootJar
```

`mcp/build/libs/mcp.jar`が生成されます。実行にはJava 25以降が必要です。

## クライアントへの登録

サーバはMCPクライアントが起動します。`mcp.jar`と辞書ファイルのパスは、**絶対パス**で指定してください(相対パスは、クライアントがサーバを起動する際の作業ディレクトリが基準になります)。

### Claude Code

```sh
claude mcp add pnamegen -- java -jar /path/to/mcp.jar \
    --dictionary /path/to/dictionary/ec.properties,/path/to/dictionary/common.properties
```

辞書をプロジェクトのリポジトリに置き、設定をチームで共有する場合は、プロジェクトのルートの`.mcp.json`に次のように記述します。`CLAUDE_PROJECT_DIR`(プロジェクトのルート)は、Claude Codeがサーバのプロセスに設定する環境変数です。

```json
{
  "mcpServers": {
    "pnamegen": {
      "command": "sh",
      "args": [
        "-c",
        "exec java -jar \"$HOME/tools/mcp.jar\" --dictionary \"$CLAUDE_PROJECT_DIR/dictionary/project.properties\""
      ]
    }
  }
}
```

### その他のクライアント

`mcpServers`の形式で設定するクライアント(Claude Desktopの`claude_desktop_config.json`等)では、次のように記述します。

```json
{
  "mcpServers": {
    "pnamegen": {
      "command": "java",
      "args": ["-jar", "/path/to/mcp.jar", "--dictionary", "/path/to/dictionary/common.properties"]
    }
  }
}
```

## ツール

| ツール | 内容 |
|---|---|
| `convert_names` | 論理名(最大200件)を一括で物理名に変換し、辞書に登録されていない語とあわせて返す |
| `lookup_terms` | 辞書を、日本語の見出し語・英語の訳語のどちらからでも検索する |
| `reload_dictionary` | 辞書ファイルを読み直し、編集した内容を反映する |

想定する使い方は次のとおりです。この手順は、サーバの説明(MCPの`instructions`)としてエージェントにも示します。

1. `convert_names`で変換する。
2. 結果の`unregisteredTerms`(辞書になくローマ字にした語)が空でなければ、`lookup_terms`で関連する登録済みの訳語を調べ、それと揃う訳語を決める。
3. 訳語を辞書ファイルに追記し、`reload_dictionary`で反映してから変換し直す。

**辞書ファイルを書き換えるツールはありません。** エージェントが辞書ファイルを直接編集し、その差分を人がgit等で確認する運用を想定しています。

### convert_names

| 引数 | 内容 |
|---|---|
| `names`(必須) | 論理名の配列。1〜200件、1件あたり最大1,000文字 |
| `caseStyle` | `camelCase`(既定値)、`CamelCase`、`snake_case`、`SNAKE_CASE`、`kebab-case`、`KEBAB-CASE` |
| `includeParts` | `true`の場合、論理名をどう区切り、各部分をどの単語にしたかの内訳(`parts`)を含める(既定値: `false`) |

```json
{"names": ["顧客名", "配送希望時間帯"], "caseStyle": "snake_case"}
```

```json
{
  "caseStyle": "snake_case",
  "results": [
    {"input": "顧客名", "output": "customer_name", "unregisteredTerms": []},
    {"input": "配送希望時間帯", "output": "haisou_requested_time_obi", "unregisteredTerms": ["配送", "帯"]}
  ],
  "unregisteredTerms": ["配送", "帯"]
}
```

`includeParts`が`true`の場合、各結果に次のような`parts`が加わります。`origin`は、`DICTIONARY`(辞書の訳語)・`ROMAJI`(辞書にない日本語)・`ALPHANUMERIC`(辞書にない英数字)のいずれかです。

```json
"parts": [
  {"text": "配送", "words": ["haisou"], "origin": "ROMAJI"},
  {"text": "希望", "words": ["requested"], "origin": "DICTIONARY"},
  {"text": "時間", "words": ["time"], "origin": "DICTIONARY"},
  {"text": "帯", "words": ["obi"], "origin": "ROMAJI"}
]
```

### lookup_terms

| 引数 | 内容 |
|---|---|
| `terms`(必須) | 検索する語の配列。1〜100件。日本語は見出し語、英語は訳語と照合する |
| `limit` | 1語あたりに返す件数の上限。1〜100(既定値: 20) |

```json
{"terms": ["解約"], "limit": 2}
```

```json
{
  "results": [
    {
      "term": "解約",
      "totalMatches": 4,
      "matches": [
        {"sourceTerm": "解約", "targetTerm": "cancellation", "dictionary": "dictionary/finance.properties", "exact": true, "usedInConversion": true},
        {"sourceTerm": "解約", "targetTerm": "termination", "dictionary": "dictionary/realestate.properties", "exact": true, "usedInConversion": false}
      ]
    }
  ]
}
```

- 検索した語を含むエントリも返します(部分一致)。完全一致、短い(検索した語に近い)もの、優先する辞書のものの順に並べます。
- 大文字・小文字、全角・半角、区切り文字(空白・`_`・`-`)の違いは区別しません。`postal_code`のような既存の物理名からも検索できます。
- 同じ見出し語が複数の辞書にある場合はすべて返します。`usedInConversion`が`true`のものが、変換に使われる訳語です。

### reload_dictionary

引数はありません。読み込んだ辞書ファイルごとに、件数(`entryCount`)と、読み直す前の件数(`previousEntryCount`)を返します。

- 辞書ファイルの変更は自動では反映されません。
- 読み込みに失敗した場合はエラーを返し、以前の内容を使い続けます。
- 形式の誤った行(区切り文字がない等)は読み飛ばします。追加した分だけ件数が増えたことを確認してください。

## 辞書ファイルの指定

指定方法はcli([`cli/README.md`](../cli/README.md))・web([`web/README.md`](../web/README.md))と共通です。`--dictionary`は、複数回の指定とカンマ区切りの指定のどちらも受け付け、先に指定した辞書ほど優先されます。各パスの前後の空白は除き、空の要素は無視します。

`--dictionary`を省略した場合の既定値は、次の順に解決されます。

1. システムプロパティ`pnamegen.dictionary`
2. 環境変数`PNAMEGEN_DICTIONARY`
3. 辞書なし(すべての日本語をローマ字で変換)

指定した辞書ファイルが存在しない・読み込めない場合は、エラーメッセージを標準エラー出力に出力し、終了コード1で終了します(クライアントからは接続の失敗に見えます)。辞書の形式は[core/README.md](../core/README.md)を、同梱の辞書は[dictionary/README.md](../dictionary/README.md)を参照してください。

## 注意事項

- 標準出力はMCPの通信専用です。ログはすべて標準エラー出力に出します。
- 標準入力が閉じられると終了します。
- 対応するプロトコルは、`initialize`で接続する版(2025-11-25以前)です。2026-07-28版以降の方式には対応していませんが、両方に対応するクライアント(Claude Code等)は自動的に従来の方式に切り替えて接続します。
- 公式の[MCP Java SDK](https://github.com/modelcontextprotocol/java-sdk)を直接利用し、Springには依存しません(実行可能jarの形式にのみSpring Bootのビルドプラグインを用いています)。
- `-V`/`--version`で、バージョン(例: `pnamegen-mcp 0.0.0`)を表示します。
