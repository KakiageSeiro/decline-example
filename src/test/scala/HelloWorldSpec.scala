import HelloWorldLogic.*
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.should.Matchers
import com.monovore.decline.Command

class HelloWorldSpec extends AnyFreeSpec with Matchers {

  "greetOpts" - {
    val cmd = Command("testCommandName", "testHeader")(greetOpts())
    "オプションをなにも指定せず実行すると、ハロー world!になる" in {
      val result = cmd.parse(Seq())
      result.toOption should be(Some(List("ハロー world!")))
    }

    // targetオプション■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■
    "targetオプションを指定すると、あいさつにtargetが含まれる" in {
      val result = cmd.parse(Seq("--target", "かきあげ"))
      result.toOption should be(Some(List("ハロー かきあげ!")))
    }

    // linesオプション■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■
    "linesオプションを指定して指定回数分のメッセージを返す" in {
      val result = cmd.parse(Seq("--lines", "3"))
      result.toOption should be(Some(List("ハロー world!", "ハロー world!", "ハロー world!")))
    }

    "linesは短縮形の-nで実行できる" in {
      val result = cmd.parse(Seq("-n", "3"))
      result.toOption should be(Some(List("ハロー world!", "ハロー world!", "ハロー world!")))
    }

    "targetとlinesオプションを指定" in {
      val result = cmd.parse(Seq("--target", "かきあげ", "--lines", "2"))
      result.toOption should be(Some(List("ハロー かきあげ!", "ハロー かきあげ!")))
    }

    // quietオプション■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■
    "quietオプションを指定すると...を返す" in {
      val result = cmd.parse(Seq("--quiet", "--lines", "5"))
      result.toOption should be(Some(List("...")))
    }

    "quietオプションを指定すると、他のオプションは無視される" in {
      val result = cmd.parse(Seq("ふぁいる", "--target", "かきあげ", "--quiet", "--lines", "5", "--epithets", "天才"))
      result.toOption should be(Some(List("...")))
    }

    // 位置引数（file）のテスト■■■■■■■■■■■■■■■■■■■■■■■■■
    "位置引数fileを指定すると、ファイル情報が追加される" in {
      val result = cmd.parse(Seq("test.txt"))
      result.toOption should be(Some(List("ハロー world!", "ファイルはtest.txt")))
    }

    "位置引数fileとtargetを指定" in {
      val result = cmd.parse(Seq("--target", "かきあげ", "data.txt"))
      result.toOption should be(Some(List("ハロー かきあげ!", "ファイルはdata.txt")))
    }

    // 異名（epithets）のテスト■■■■■■■■■■■■■■■■■■■■■■■■■
    "epithetsを1つ指定すると、名前の前に異名が付く" in {
      val result = cmd.parse(Seq("--epithets", "Scalaマスター", "--target", "かきあげ"))
      result.toOption should be(Some(List("ハロー Scalaマスターのかきあげ!")))
    }

    "epithetsを複数指定すると、「で」で結合される" in {
      val result = cmd.parse(Seq("--epithets", "Scalaマスター", "--epithets", "チームビルディングうまい", "--target", "かきあげ"))
      result.toOption should be(Some(List("ハロー Scalaマスターでチームビルディングうまいのかきあげ!")))
    }

    "epithetsの短縮形-eが使える" in {
      val result = cmd.parse(Seq("-e", "天才", "--target", "かきあげ"))
      result.toOption should be(Some(List("ハロー 天才のかきあげ!")))
    }

    "epithetsとlinesを組み合わせ" in {
      val result = cmd.parse(Seq("--epithets", "伝説", "--target", "勇者", "--lines", "2"))
      result.toOption should be(Some(List("ハロー 伝説の勇者!", "ハロー 伝説の勇者!")))
    }

    // 環境変数（prefix）のテスト■■■■■■■■■■■■■■■■■■■■■■■■■
    "環境変数が設定されていない場合、デフォルトのプレフィックス「ハロー」が使用される" in {
      val result = cmd.parse(Seq("--target", "world"))
      result.toOption should be(Some(List("ハロー world!")))
    }

    "環境変数でプレフィックスを変更できる" in {
      val env = Map("decline_HELLOWORLD_GREETING_PREFIX" -> "こんにちは〜〜")
      // cmd.parseは第２引数にenvを取れる
      val result = cmd.parse(Seq("--target", "かきあげ"), env)
      result.toOption should be(Some(List("こんにちは〜〜 かきあげ!")))
    }

    // バリデーション（mapValidated）のテスト■■■■■■■■■■■■■■■■■■■
    "ユーザー名が空の場合はエラーを返す" in {
      val result = cmd.parse(Seq("--target", ""))
      result.isLeft should be(true)
      result.swap.toOption.get.toString should include("ユーザー名は空にできません")
    }

    "繰り返し回数が5を超える場合はエラーを返す" in {
      val result = cmd.parse(Seq("--lines", "6"))
      result.isLeft should be(true)
      result.swap.toOption.get.toString should include("繰り返し回数は5以下にしてください")
    }

    "複数のバリデーションエラーが累積される" in {
      val result = cmd.parse(Seq("--target", "", "--lines", "10"))
      result.isLeft should be(true)
      val errorMsg = result.swap.toOption.get.toString
      errorMsg should include("ユーザー名は空にできません")
      errorMsg should include("繰り返し回数は5以下にしてください")
    }

    "バリデーションを通過する正常なケース" in {
      val result = cmd.parse(Seq("--target", "かきあげ", "--lines", "3"))
      result.toOption should be(Some(List("ハロー かきあげ!", "ハロー かきあげ!", "ハロー かきあげ!")))
    }

    // 異常系■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■
    "不正な値の場合はエラーを返す" in {
      cmd.parse(Seq("--lines", "abc")).isLeft should be(true)
    }
  }

  "farewellOpts" - {
    val cmd = Command("testCommandName", "testHeader")(farewellOpts())

    "targetオプションを指定すると、別れの挨拶が返る" in {
      val result = cmd.parse(Seq("--target", "かきあげ"))
      result.toOption should be(Some(List("さようなら かきあげ!")))
    }

    "targetオプションを指定しないとエラーになる" in {
      val result = cmd.parse(Seq())
      result.isLeft should be(true)
    }

    "異なる名前でも動作する" in {
      val result = cmd.parse(Seq("--target", "世界"))
      result.toOption should be(Some(List("さようなら 世界!")))
    }
  }
}
