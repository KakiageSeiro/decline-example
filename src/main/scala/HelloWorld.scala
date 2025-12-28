import cats.syntax.all.*
import com.monovore.decline.*

/**
 *  @see [[https://ben.kirw.in/decline/ ここのサンプルコードをもとにしているよ]]
 *  `sbt "run --target Kakiage"`
 *  で起動する。""で囲む必要があることに注意。割と起動時間があるのでsbt常時起動推奨
 */
object HelloWorld
    extends CommandApp(
      name   = "hello-world",
      header = "Says hello!",
      main = {
        import HelloWorldLogic.*
        outputOpts().map(_.foreach(println))
      }
    )

object HelloWorldLogic {
  // Opts.optionで、コマンドのオプションを定義する。
  // `run --target Kakiage`のようにオプションの後に引数をとる。デフォルト値をwithDefaultで指定できる
  private val userOpt: Opts[String] = Opts.option[String]("target", help = "挨拶する対象を入力してください").withDefault("world")

  // `run --quiet`のようにオプション名だけで有効になる。指定しない場合はorFalseでfalseにしている
  private val quietOpt: Opts[Boolean] = Opts.flag("quiet", help = "trueで静かにします").orFalse

  // ■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■■
  // @see [[https://ben.kirw.in/decline/usage.html 基本的なオプションのページをやってみるよ]]

  /**
   *  数値を取る
   *  `run --lines 10 --target "かきあげ"`
   *  と入力すると以下が10回表示される
   *  "ハロー かきあげ!"
   *
   *  shortで短縮形のオプションを使える。つまり`run -n 10 --target "かきあげ"`ができる
   *  metavarでヘルプでの引数部分の表示を指定できる。以下のように表示される
   *
   *  `--lines <count>, -n <count>`
   */
  private val linesOpt: Opts[Int] =
    Opts.option[Int]("lines", short = "n", metavar = "count", help = "あいさつの回数を指定してね").withDefault(1)

  /**
   *  位置引数という、`run /sample/file1`のようにオプション名を指定せずにとる引数
   *  Pathはパスっぽい形式の文字列を格納する型
   *  .orNoneを使うことでオプショナル（省略可能）にできる
   */
  import java.nio.file.Path
  private val maybeFilePathOpt: Opts[Option[Path]] = Opts.argument[Path](metavar = "file").orNone

  def outputOpts(): Opts[List[String]] = {
    (userOpt, quietOpt, linesOpt, maybeFilePathOpt).mapN { (user, quiet, lines, maybeFilePath) =>
      generateOutput(user, quiet, lines, maybeFilePath)
    }
  }

  private def generateOutput(user: String, quiet: Boolean, lines: Int, maybeFilePath: Option[Path]): List[String] = {
    if (quiet) List("...")
    else {
      val greetings = List.fill(lines)(s"ハロー $user!")
      maybeFilePath match {
        case Some(filePath) => greetings :+ s"ファイルは$filePath"
        case None => greetings
      }
    }
  }
}
