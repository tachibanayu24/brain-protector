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

## 検出ロジック（要・実機チューニング）

Instagram は内部でリールを「clips」というコードネームで扱う。リールビューア特有の viewId を
`InstagramReelsBlocker.clipsPlayerIndicators` に列挙し、`contains` で部分一致判定している。

現在の候補:

- `clips_viewer_view_pager`
- `clips_viewer_recycler_view`
- `clips_viewer_layout`
- `clips_viewer_container`
- `clips_swipe_refresh_container`
- `reel_viewer_media_container`

これらはバージョン依存のため、**実機の Layout Inspector で実際の viewId を確認して調整**する必要がある。

### 実機での確認手順

1. アプリをインストールし、アクセシビリティサービスを有効化
2. Instagram でリールを再生 → 自動で戻れば成功
3. 効かない場合: Android Studio の Tools > Layout Inspector でリール再生画面の viewId を確認し、
   `clipsPlayerIndicators` に追加 / 修正する
   - 誤爆（ホームフィードのリールプレビュー等で戻ってしまう）する場合は、再生画面に固有の
     viewId のみへ絞り込む

## ビルド・インストール

```
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew installDebug
```

（このマシンには JDK が単体では入っておらず、Android Studio 同梱の JBR を使う）
