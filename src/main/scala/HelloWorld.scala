import cats.syntax.all.*
import com.monovore.decline.*

// @see [[https://ben.kirw.in/decline/ ここのサンプルコードだよ]]
// sbt "run --target ebi"
// で起動する。""で囲む必要があることに注意。割と起動時間があるのでsbt常時起動推奨
object HelloWorld
    extends CommandApp(
      name   = "hello-world",
      header = "Says hello!",
      main = {
        // Opts.optionで、コマンドのオプションを定義する。
        // run --target ebiのようにオプションの後に引数をとる。デフォルト値をwithDefaultで指定できる
        val userOpt: Opts[String] = Opts.option[String]("target", help = "挨拶する対象を入力してください.").withDefault("world")

        // run --quietのようにオプション名だけで有効になる。指定しない場合はorFalseでfalseにしている
        val quietOpt: Opts[Boolean] = Opts.flag("quiet", help = "trueで静かにします").orFalse

        (userOpt, quietOpt).mapN { (user, quiet) =>
          if (quiet) println("...")
          else println(s"Hello $user!")
        }
      }
    )
