# テスト実行ガイド

`:shared` モジュールのテスト(純粋ロジック / ViewModel / Compose UI / DI 検証)の実行方法をまとめる。
戦略の背景・テストケース一覧は [docs/test-strategy.html](./test-strategy.html) を参照。

> **前提:** すべてのテストは JVM 上で動き、実機・エミュレータは不要。
> Compose UI テストはデフォルトで **ヘッドレス(オフスクリーン描画)** で実行される。ウィンドウは表示されない。

## 基本コマンド

```bash
# 全テストを実行(Layer 1〜4 すべて。日常開発はこれ一発)
./gradlew :shared:jvmTest

# 変更検知で自動再実行(TDD 向け)
./gradlew :shared:jvmTest --continuous

# キャッシュを無視して強制再実行
./gradlew :shared:jvmTest --rerun
```

### テストの絞り込み

```bash
# クラス単位
./gradlew :shared:jvmTest --tests "com.github.georgeh1998.timer.feature.timer.TimerViewModelTest"

# メソッド単位
./gradlew :shared:jvmTest --tests "com.github.georgeh1998.timer.feature.timer.TimerViewModelTest.開始して1分経過すると残りが4分になる"

# パッケージ単位(ワイルドカード)
./gradlew :shared:jvmTest --tests "com.github.georgeh1998.timer.core.*"
```

### 結果レポート

失敗時の詳細・全ケースの一覧は HTML レポートで確認する。

```bash
open shared/build/reports/tests/jvmTest/index.html
```

コンソールに各テストの結果を出したい場合:

```bash
./gradlew :shared:jvmTest --info | grep -E "PASSED|FAILED"
```

## その他のターゲット・レポート

```bash
# iOS ターゲットでも共通テストを実行(週次 or リリース前。macOS のみ・シミュレータ起動あり)
./gradlew :shared:iosSimulatorArm64Test
```

> **カバレッジ(kover)は導入保留:** kover 0.9.1 は AGP 9 の
> `com.android.kotlin.multiplatform.library` プラグインに未対応のため、`:shared` に適用すると
> 構成エラーになる。バージョンカタログには定義済みなので、対応版がリリースされたら
> `shared/build.gradle.kts` のコメントアウトを解除する。

## Compose UI テストを「目で見て」確認したいとき

`runComposeUiTest` は仕様としてオフスクリーン描画(Skiko)であり、**テスト実行中にウィンドウを表示するモードはない**。
描画結果を目視したい場合は、以下のいずれかを使う。

### 方法 1: テスト内でスクリーンショットを保存する(推奨)

ヘッドレスのまま、描画結果を PNG として書き出して確認する。デバッグしたいテストに一時的に追加する。

```kotlin
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

@OptIn(ExperimentalTestApi::class)
@Test
fun デバッグ用スクリーンショット() = runComposeUiTest {
    setContent { TimerScreen(viewModel = vm, isPageVisible = true) }

    // 画面全体をキャプチャして build/screenshots/ に保存
    val image = onRoot().captureToImage().asSkiaBitmap()
    val data = org.jetbrains.skia.Image.makeFromBitmap(image)
        .encodeToData(EncodedImageFormat.PNG)!!
    File("build/screenshots").mkdirs()
    File("build/screenshots/timer_screen.png").writeBytes(data.bytes)
}
```

```bash
./gradlew :shared:jvmTest --tests "*デバッグ用スクリーンショット*"
open shared/build/screenshots/timer_screen.png
```

`onRoot()` の代わりに `onNodeWithTag(...)` を使えば特定ノードだけ切り出せる。

### 方法 2: デスクトップアプリで実際に表示して手動確認する

アプリそのものをウィンドウ表示して操作する。Pager のスワイプなど、自動テスト対象外の挙動の確認はこちら。

```bash
./gradlew :desktopApp:run
```

### 方法 3: 確認したい Composable だけをウィンドウ表示する

画面単体を隔離して表示したい場合、`desktopApp` に一時的なエントリポイントを作る
(プレビュー代わり。確認が済んだら削除するか、`previewMain.kt` として残してもよい)。

```kotlin
// desktopApp/src/main/kotlin/.../previewMain.kt
fun main() = singleWindowApplication(title = "TimerScreen Preview") {
    val vm = remember { TimerViewModel(SystemTimeSource()) }
    MaterialTheme {
        TimerScreen(viewModel = vm, isPageVisible = true)
    }
}
```

```bash
# build.gradle.kts の mainClass を一時的に切り替えるか、IDE から main 関数を直接実行する
```

IntelliJ / Android Studio なら、この `main` 関数の左の ▶ ボタンから直接起動できるのが手軽。

### 方法 4: Android エミュレータで表示する(現状は手動確認のみ)

instrumented test は整備していない(戦略上スコープ外)。Android 上での見た目確認はアプリを直接インストールして行う。

```bash
./gradlew :androidApp:installDebug
```

## CI での実行

- `.github/workflows/ci.yml` が PR と main への push ごとに `ubuntu-latest` で
  `:shared:jvmTest` と JVM/Android ターゲットのコンパイルを実行する。
- Skiko はソフトウェアレンダリングにフォールバックするため **xvfb 等の仮想ディスプレイは不要**。
- もし CI 環境でレンダリング起因のエラーが出た場合は、環境変数 `SKIKO_RENDER_API=SOFTWARE` を明示して強制できる。
- iOS ターゲットは macOS ランナーが必要なため CI に常設せず、リリース前に手動で実行する。

## テスト追加の規約

新しいロジックを追加するときは以下を守る。これにより全テストが JVM 数秒で回り続ける。

1. ロジックは `commonMain` に書く(プラットフォーム actual は1行ラッパーに留める)
2. 時間へのアクセスは `TimeSource` / `WallClock` 経由にする(直接 `expect` 関数を呼ばない)
3. Layer 1(純粋ロジック)/ Layer 2(ViewModel)のテストを同じ PR で追加する
4. UI の操作・検証対象ノードには `*ScreenTags` の testTag を付与し、UI テストはタグで検索する(文言・ロケール非依存)

テストユーティリティは `shared/src/commonTest/kotlin/.../testutil/` にある:

| クラス | 用途 |
|---|---|
| `FakeTimeSource(scheduler)` | 仮想クロック同期の TimeSource。`advanceTimeBy` で時間を進める ViewModel テスト用 |
| `ManualTimeSource(now)` | `now` を直接書き換える TimeSource。Compose UI テスト用 |
| `FakeWallClock(scheduler, baseEpochMillis)` | 現在時刻の Fake。`CurrentTimeViewModel` 系のテスト用 |
| `ViewModelTest` | `Dispatchers.setMain` を共通化した基底クラス。ViewModel テストはこれを継承する |

## トラブルシューティング

| 症状 | 対処 |
|---|---|
| `Module with the Main dispatcher had failed to initialize` | ViewModel テストで `Dispatchers.setMain` を忘れている。`ViewModelTest` 基底クラスを継承する |
| UI テストで `stringResource` が解決できない | testTag ベースのノード検索に切り替える(文言依存を避けるのが基本方針) |
| テストが実時間を待ってタイムアウトする | `delay` を実時間で待っていないか確認。`runTest` + `advanceTimeBy` / `FakeTimeSource` を使う |
| 結果がキャッシュされて再実行されない | `--rerun` を付ける |
