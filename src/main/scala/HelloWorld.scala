import cats.syntax.all.*
import cats.data.Validated
import com.monovore.decline.*
import java.nio.file.Path

/**
 *  @see [[https://ben.kirw.in/decline/ ここのサンプルコードをもとにしているよ]]
 *  greetとfarewallの2種のサブコマンドがある
 *  `sbt "run greet --target Kakiage"`
 *  `sbt "run farewell --name Kakiage"`
 *  で起動する。""で囲む必要があることに注意。割と起動時間があるのでsbt常時起動推奨
 */
object HelloWorld
    extends CommandApp( // CommandAppを継承すると、mainに色々書かなくて良くなる
      name   = "hello-world",
      header = "Says hello and farewell!",
      main = {
        import HelloWorldLogic.*

        val greetCommand = Opts.subcommand("greet", "挨拶する") {
          greetOpts()
        }

        val farewellCommand = Opts.subcommand("farewell", "別れの挨拶") {
          farewellOpts()
        }

        (greetCommand orElse farewellCommand).map(_.foreach(println))
      }
    )

object HelloWorldLogic {
  private object HelloWorldOpts {
    // Opts.optionで、コマンドのオプションを定義する。
    // `run --target Kakiage`のようにオプションの後に引数をとる。デフォルト値をwithDefaultで指定できる
    val userOpt: Opts[String] =
      Opts.option[String]("target", help = "挨拶する対象を入力してください")
        .withDefault("world")
        .mapValidated { user =>
          if (user.nonEmpty) Validated.valid(user)
          else Validated.invalidNel("ユーザー名は空にできません")
        }

    // `run --quiet`のようにオプション名だけで有効になる。指定しない場合はorFalseでfalseにしている
    val quietOpt: Opts[Boolean] = Opts.flag("quiet", help = "trueで静かにします").orFalse

    // ■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■
    // @see [[https://ben.kirw.in/decline/usage.html 基本的なオプションのページをやってみるよ]]

    /**
     * 数値を取る
     * `run --lines 10 --target "かきあげ"`
     * と入力すると以下が10回表示される
     * "ハロー かきあげ!"
     *
     * shortで短縮形のオプションを使える。つまり`run -n 10 --target "かきあげ"`ができる
     * metavarでヘルプでの引数部分の表示を指定できる。以下のように表示される
     *
     * `--lines <count>, -n <count>`
     */
    val linesOpt: Opts[Int] =
      Opts.option[Int]("lines", short = "n", metavar = "count", help = "あいさつの回数を指定してね")
        .withDefault(1)
        .mapValidated { lines =>
          if (lines <= 5) Validated.valid(lines)
          else Validated.invalidNel("繰り返し回数は5以下にしてください")
        }

    /**
     * 位置引数という、`run /sample/file1`のようにオプション名を指定せずにとる引数
     * Pathはパスっぽい形式の文字列を格納する型
     * .orNoneを使うことでオプショナル（省略可能）にできる
     */
    val maybeFilePathOpt: Opts[Option[Path]] = Opts.argument[Path](metavar = "file").orNone

    /**
     * 複数の異名(エピテット)を受け取る
     * `run --epithets "Scalaマスター" --epithets "チームビルディングうまい" --target かきあげ`
     * のように複数回指定できる
     *
     * Opts.optionsはNonEmptyListを返す(必須かつ複数指定可能なオプションを想定)が、.orEmptyを使うことでList[String]に変換し必須ではないようにできる
     * 指定なしの場合は空リストになる
     *
     * ちなみに、Opts.flagsとOpts.argumentsもあるよ
     */
    val epithetsOpt: Opts[List[String]] =
      Opts.options[String]("epithets", short = "e", help = "異名を指定（複数可）").orEmpty

    /**
     * 環境変数から挨拶の接頭辞を取得する
     * `decline_HELLOWORLD_GREETING_PREFIX=こんにちは` を設定すると「こんにちは world!」になる
     * `decline_HELLOWORLD_GREETING_PREFIX="こんにちは" sbt "run --target かきあげ"`
     *
     * Opts.envで環境変数から値を取得できる
     * 環境変数が設定されていない場合はデフォルト値"ハロー"が使用される
     */
    val prefixOpt: Opts[String] =
      Opts.env[String]("decline_HELLOWORLD_GREETING_PREFIX", help = "挨拶の接頭辞").withDefault("ハロー")
  }

  import HelloWorldOpts.*

  def greetOpts(): Opts[List[String]] = {
    // 各オプションの定義部分でバリデーションを行っているため、 ここではmapNで組み合わせるだけでエラーが自動的に累積される
    (userOpt, quietOpt, linesOpt, maybeFilePathOpt, epithetsOpt, prefixOpt).mapN { (user, quiet, lines, maybeFilePath, epithets, prefix) =>
      generateGreeting(user, quiet, lines, maybeFilePath, epithets, prefix)
    }
  }

  def farewellOpts(): Opts[List[String]] = {
    Opts.option[String]("target", help = "別れを告げる対象の名前").map { target =>
      List(s"さようなら $target!")
    }
  }

  private def generateGreeting(user: String, quiet: Boolean, lines: Int, maybeFilePath: Option[Path], epithets: List[String], prefix: String): List[String] = {
    if (quiet) List("...")
    else {
      val fullName = epithets match {
        case Nil => user
        case list => list.mkString("で") + "の" + user
      }
      val greetings = List.fill(lines)(s"$prefix $fullName!")
      maybeFilePath match {
        case Some(filePath) => greetings :+ s"ファイルは$filePath"
        case None => greetings
      }
    }
  }
}