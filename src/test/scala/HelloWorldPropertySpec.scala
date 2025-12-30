import HelloWorldLogic.*
import org.scalacheck.Prop.forAll
import org.scalacheck.Properties

object HelloWorldPropertySpec extends Properties("HelloWorld") {
  // property("")でテストを定義する。ただこれは今までのテストやってた人向けの説明で、プロパティベースドテストにおいては"テストを定義"というよりは、「"プロパティを定義"してそれをScalaCheckがテストする」に近いっぽい
  //
  // forAllはPropに定義されている関数で、引数は f: (A1, A2, A3, ...たくさん) => P
  // 「全ての値に対してこのプロパティが成り立つ」を意味する
  // 全ての値とは、引数の関数の左辺部分で受け取るランダム生成される値の集まりであるAn部分
  // ↓のプロパティの例だと「quiet = true の場合は他の引数がどんな値でも結果がList("...")になる」という意味
  //
  // 右辺部分は値の生成と、検証ロジックを書く。
  //
  // Prop.existsなどのforAllの仲間と、Genというパッケージにある値生成用の関数は、大量にあるのでIDEかAIに教えてもらった方がよさそう
  property("quietがtrueなら常に...を返す") = forAll { (user: String, lines: Int, epithets: List[String], prefix: String) =>
    val result = generateGreeting(user, quiet = true, lines, None, epithets, prefix)
    result == List("...")
  }

  // どうやってプロパティを考えていけばよいだろうか。
  // 一旦テスト対象ロジックで変数が使われる順番になにか書いてみる。
  property("epithetsが空ならuserがそのまま使われる") = forAll { (user: String, prefix: String) =>
    val result = generateGreeting(user, quiet = false, lines = 1, None, Nil, prefix)
    result.head.contains(user)
  }

  property("ファイルなしの場合、出力リスト長はlinesと一致") = forAll { (user: String, lines: Int, epithets: List[String], prefix: String) =>
    // linesを1-5の範囲に制限（実際のバリデーションと合わせる）
    val validLines = Math.abs(lines % 5) + 1
    val result     = generateGreeting(user, quiet = false, validLines, None, epithets, prefix)
    result.length == validLines
  }

  property("quietがfalseなら全てのメッセージにprefixが含まれる") = forAll {
    (user: String, lines: Int, epithets: List[String], prefix: String) =>
      val validLines = Math.abs(lines % 5) + 1
      val result     = generateGreeting(user, quiet = false, validLines, None, epithets, prefix)
      // "ファイルは..." 以外のメッセージは全てprefixを含む
      result.forall(msg => msg.startsWith(prefix) || msg.startsWith("ファイル"))
  }
}
