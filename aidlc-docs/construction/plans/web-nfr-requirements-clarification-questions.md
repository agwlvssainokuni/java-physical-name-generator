# web ユニット NFR要件 確認質問(追加)

Question 3(辞書リロードエンドポイントの実現方式)で「A+B」(専用REST APIエンドポイント + Spring Boot Actuatorのカスタムエンドポイント、の両方)とご回答いただきましたが、具体的にどちらを指しているか、あるいは両方を組み合わせる意図かを確認させてください。

## Clarification Question 1: リロードエンドポインの実現方式の詳細
「A+B」は、以下のどれに近いですか?

A) Spring Boot Actuatorを導入し、Actuatorの仕組み(`@Endpoint`アノテーション等)でカスタムエンドポイントを実装する(結果としてREST的な形にはなるが、Actuatorのインフラ(パス規約`/actuator/*`、有効化設定等)に乗る)

B) Actuatorは導入せず、通常のSpring MVCコントローラとして専用のREST APIエンドポイント(例: `POST /admin/reload`)を自前で実装する

C) 両方とも導入する(Actuatorも導入しつつ、別途独自のエンドポイントも用意する。両方を用意する具体的な理由があれば教えてください)

X) Other (please describe after [Answer]: tag below)

[Answer]: C(両方導入する。実際に使うのは専用REST API(`POST /admin/reload`)を想定。Actuatorのカスタムエンドポイントは、実装方法を確認するための参考実装として別途用意する)
