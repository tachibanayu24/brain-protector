# Instagram リールブロッカーの追加

## 概要

ブロック対象に Instagram リールを追加。YouTube Shorts ブロッカーと同じ「再生画面を検出して戻る」方式で実装した。

## 実装内容

| ファイル | 変更 |
|----------|------|
| `blocker/InstagramReelsBlocker.kt` | 新規。リール再生画面を viewId で検出して GoBack |
| `blocker/BlockerRegistry.kt` | `InstagramReelsBlocker` を登録 |
| `res/xml/accessibility_service_config.xml` | `packageNames` に `com.instagram.android` を追加 |
| `settings/SettingsRepository.kt` | `instagram_reels_enabled` の Flow / setter を追加 |
| `statistics/StatisticsRepository.kt` | `BlockerType.INSTAGRAM_REELS` と集計・データクラスを拡張 |
| `ui/statistics/BarChart.kt` | 積み上げ棒グラフを3層化、Instagram 凡例を追加 |
| `ui/statistics/StatisticsSection.kt` | `instagramCount` をグラフに渡す |
| `MainActivity.kt` | トグルカードと無効化ダイアログの分岐を追加 |
| `service/BlockerAccessibilityService.kt` | `instagram_reels_enabled` → `INSTAGRAM_REELS` のマッピング |
| `res/values/strings.xml` | `instagram_reels_blocker` 文字列、サービス説明を更新 |

## 検出ロジック

当初は「リールビューア特有の viewId (`clips_viewer_*`) を検出」する方式だったが、
実機 (Pixel 10a) 調査で **ホームフィードにもインラインのリールが埋め込まれており、
再生画面と同じ `clips_viewer_*` 系 viewId がホーム画面にも常時存在する** ことが判明した。
このため viewId の有無では区別できず、ホームのスクロールや pull-to-refresh のたびに
`GoBack` が連発され「フィード先頭に戻される」「アプリが落ちる」誤爆が発生していた。

最終的に **ナビゲーションバーのリールタブ (`clips_tab`) が選択状態 (`isSelected=true`)
かどうか** で判定する方式に変更（X おすすめタブブロッカーと同じ「選択タブ」方式）。

実機調査での観測:

| 画面 | `clips_tab` の状態 |
|------|--------------------|
| ホーム（インラインリール表示中を含む） | `sel=false` のみ |
| リールタブを開いた状態 | `sel=true` が出現 |

→ `clips_tab` かつ `isSelected=true` のノードが存在すれば「リールを開いている」と判定し `GoBack`。

検証結果: ホームでのスクロール／pull refresh でブロック発火 0 回、リールタブを開くと 1 回ブロック。

### 効かなくなった場合

Instagram のアップデートで `clips_tab` の viewId や選択状態の扱いが変わる可能性がある。
調査するには `InstagramReelsBlocker` に viewId と `isSelected` をログ出力するコードを仕込み、
`adb logcat` でホーム／リール各画面を比較する。
**uiautomator dump はリール再生中（SurfaceView）では取得できない**ため、
AccessibilityService 経由のログ出力が確実（uiautomator では root node が空になる）。

## ビルド・インストール

```
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew installDebug
```

（このマシンには JDK が単体では入っておらず、Android Studio 同梱の JBR を使う）
