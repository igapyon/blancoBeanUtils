# blancoBeanUtils

blancoCgの型情報から、ValueObjectの`copyTo()`などのJavaコードを生成する補助ライブラリです。

## ビルドと回帰テスト

JDK 17、Maven 3.6.3以上を使用します。本体はJava 8のAPI・bytecode（class major 52）を対象にします。

```sh
mvn --batch-mode --no-transfer-progress clean verify
```

`1.1.2`は`BlancoCgType.getGenerics()`が`java.lang.String`と`<java.lang.String>`のどちらを返してもList型を認識します。テストでは両方の表記から生成したJavaをコンパイル・実行し、Stringとnullの要素、およびListの独立性を確認します。依存する`blanco-commons:2.1.4`と`blanco-cg:2.3.13`は固定しています。

生成物は`target/blanco-beanutils-1.1.2.jar`と`target/blanco-beanutils-1.1.2-sources.jar`です。

## Mavenリポジトリへの公開

ソース変更とテストをレビューしてcommit・pushした後、POM、通常JAR、sources JARとチェックサムを`igapyon/blancofw-maven2`の`gh-pages`ブランチへ追加します。既存バージョンのファイルは上書きしません。POMの`distributionManagement`は`target/maven-repository`へのローカル出力であり、`mvn deploy`だけでGitHubへ公開する設定ではありません。

利用側には次のリポジトリを設定します。既存のBlanco依存は別途`uedaueo/blancofw-maven2`の`gh-pages-poi5`から解決します。

```xml
<repository>
  <id>blancofw-igapyon</id>
  <url>https://raw.githubusercontent.com/igapyon/blancofw-maven2/gh-pages/</url>
</repository>
```

公開後に空のMavenキャッシュから利用側の再生成・テストが成功することを確認します。ローカルinstallだけの成功を公開確認として扱わないでください。
