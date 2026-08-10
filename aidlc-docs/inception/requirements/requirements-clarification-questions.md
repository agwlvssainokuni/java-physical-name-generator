# Requirements Clarification Questions

Question 10(CLIの入出力方法)への回答で、入力側の仕様(位置引数で複数ファイル指定可、0件ならstdinから読み込み)は明確になりましたが、**出力側**の仕様が未確定です。以下の質問にご回答ください。

## Clarification Question 1: CLIの出力先
変換結果(各行に物理名を追記したもの)は、どこに出力しますか？

A) 常に標準出力(stdout)に書き出す(入力ファイルを指定した場合も出力は常にstdout)

B) 出力先ファイルもオプション/引数で指定できるようにする(例: `--output` オプション、省略時はstdout)

C) 各入力ファイルごとに、同名+サフィックス等の出力ファイルを自動生成する(例: `input.txt` → `input.out.txt`)

X) Other (please describe after [Answer]: tag below)

[Answer]: B
