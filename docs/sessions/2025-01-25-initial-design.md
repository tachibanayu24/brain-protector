# Brain Protector - 初期設計

## 概要

非root Androidデバイスで、中毒性の高いショートコンテンツ・レコメンドをブロックするアプリ。

## 技術的アプローチ

**Accessibility Service** を使用してUI要素を検出・介入する。

### なぜ Accessibility Service か

| アプローチ | 評価 | 理由 |
|------------|------|------|
| VPN/DNSブロック | ❌ | 同一ドメイン内のコンテンツを分離不可 |
| TLS Inspection | ❌ | 非rootでは証明書インストール不可 |
| **Accessibility Service** | ✅ | UI要素レベルで検出・介入可能 |

## ブロック対象と検出ロジック

### 1. YouTube Shorts

**検出方法**:
- パッケージ名: `com.google.android.youtube`
- ショート再生画面特有のUI要素を検出（縦スワイプUI、Shortsアイコン等）

**ブロック挙動**:
1. ショート動画再生画面を検出
2. 自動で「戻る」アクションを実行
3. 通知で警告メッセージを表示

### 2. X（Twitter）おすすめタブ

**検出方法**:
- パッケージ名: `com.twitter.android`
- 「おすすめ」タブがアクティブかどうかを検出

**ブロック挙動**:
1. おすすめタブを検出
2. 自動で「フォロー中」タブをタップ
3. 通知で警告メッセージを表示

※ 単純に「戻る」だとアプリが閉じてしまい、再度開くとまたおすすめタブになるため

### 3. 将来の拡張対象

- TikTok (`com.zhiliaoapp.musically`)
- Instagram Reels (`com.instagram.android`)
- その他レコメンド系機能

## アプリ構成

```
app/
├── src/main/
│   ├── java/com/tachibanayu24/brainprotector/
│   │   ├── MainActivity.kt           # 設定画面
│   │   ├── service/
│   │   │   └── BlockerAccessibilityService.kt  # メイン処理
│   │   ├── blocker/
│   │   │   ├── ContentBlocker.kt     # ブロッカーの抽象インターフェース
│   │   │   ├── YouTubeShortsBlocker.kt
│   │   │   ├── TwitterRecommendBlocker.kt
│   │   │   └── BlockerRegistry.kt    # ブロッカーの登録・管理
│   │   ├── notification/
│   │   │   └── WarningNotificationManager.kt
│   │   └── settings/
│   │       └── SettingsRepository.kt  # ON/OFF設定の永続化
│   ├── res/
│   │   ├── layout/
│   │   │   └── activity_main.xml
│   │   ├── values/
│   │   │   └── strings.xml           # 警告メッセージ
│   │   └── xml/
│   │       └── accessibility_service_config.xml
│   └── AndroidManifest.xml
```

## 警告メッセージ（案）

ストイックかつ厳しいメッセージをランダム表示：

```
"お前の人生はそんなに暇じゃない。"
"今の自分を見ろ。これが望んだ姿か？"
"1時間後、何も残らない。それでいいのか？"
"受動的な快楽に逃げるな。"
"その指を止めろ。思考を取り戻せ。"
"アルゴリズムの奴隷になるな。"
"集中力は筋肉だ。今、鍛えろ。"
"お前には時間がない。本当にない。"
"これを見る時間で本が1ページ読めた。"
"脳が腐る音が聞こえるか？"
```

## 設定画面

- 各ブロッカーのON/OFF切り替え
- 解除時の警告ダイアログ（厳しい確認）
  - 例: 「自分に負けるのか？」→「負ける」「やっぱりやめる」
  - 例: 「意志の弱さを認めるか？」→「認める」「まだ戦える」

## 必要な権限

1. **BIND_ACCESSIBILITY_SERVICE** - UI検出・操作
2. **POST_NOTIFICATIONS** - 警告通知表示
3. **FOREGROUND_SERVICE** - バックグラウンド動作（必要に応じて）

## 実装ステップ

1. [x] Android プロジェクトの初期セットアップ
2. [x] Accessibility Service の基盤実装
3. [x] YouTube Shorts ブロッカー実装
4. [x] X おすすめタブブロッカー実装
5. [x] 通知システム実装
6. [x] 設定画面実装
7. [ ] テスト・デバッグ（実機で検証）

## 技術スタック

- **言語**: Kotlin
- **最小SDK**: API 26 (Android 8.0)
- **ビルド**: Gradle (Kotlin DSL)
- **UI**: Jetpack Compose（設定画面）

## パフォーマンス影響

| 項目 | 影響 | 理由 |
|------|------|------|
| 通信料 | ゼロ | 通信は一切しない。ローカルでUI要素を検出するだけ |
| 電力消費 | 極めて軽微 | イベント駆動型。UI変更時のみコールバックで処理 |

Accessibility Serviceはシステムからのコールバックで動作するため、
常時ポーリングせず、対象アプリを使用していないときは何もしない。

## 注意事項

### Accessibility Service の制限

- Google Play での審査が厳しい（自分用なら問題なし）
- 対象アプリのUI変更で検出ロジックが壊れる可能性あり
- 定期的なメンテナンスが必要

### UI要素の検出

YouTubeやXのUI構造はリバースエンジニアリングで調査が必要。
初期実装後、実機で検証しながらチューニングする。

---

## ビルド・インストール手順

### 前提条件

- Android Studio (最新版推奨)
- Android SDK (API 26以上)
- 実機 または エミュレータ

### 手順

1. **Android Studioでプロジェクトを開く**
   ```
   File > Open > brain-protector フォルダを選択
   ```

2. **Gradleの同期を待つ**
   - 初回は依存関係のダウンロードに数分かかる

3. **実機をUSBで接続（推奨）**
   - 開発者オプションを有効化
   - USBデバッグを有効化

4. **ビルド＆インストール**
   - 緑の▶ボタンをクリック
   - または: `./gradlew installDebug`

5. **アクセシビリティサービスを有効化**
   - アプリを起動
   - 「アクセシビリティサービス」カードをタップ
   - 設定画面で「Brain Protector」を探して有効化

6. **通知権限を許可**
   - 初回ブロック時に権限リクエストが表示される

### 動作確認

1. YouTubeアプリを開く
2. Shortsタブをタップ → ショート動画を再生しようとする
3. 自動で戻り、通知が表示されれば成功

---

## トラブルシューティング

### ブロックが効かない場合

1. アクセシビリティサービスが有効か確認
2. アプリの設定でブロッカーがONになっているか確認
3. YouTube/XのUIが更新された可能性 → 検出ロジックの調整が必要

### 検出ロジックの調査方法

Android Studioの「Layout Inspector」でYouTube/Xの画面を調査：
1. 対象アプリを表示した状態で
2. Tools > Layout Inspector
3. UI要素のIDや階層構造を確認
4. `YouTubeShortsBlocker.kt` / `TwitterRecommendBlocker.kt` を修正
