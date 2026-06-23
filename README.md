# Brain Protector

中毒性の高いショートコンテンツから脳を守るAndroidアプリ。

## ブロック対象

- **YouTube Shorts** - 再生しようとすると自動で戻る
- **X おすすめタブ** - 自動で「フォロー中」タブに切り替え
- **Instagram リール** - 再生しようとすると自動で戻る

## 仕組み

Accessibility Serviceを使用してUI要素を検出し、対象コンテンツを表示しようとすると自動で回避する。非rootで動作。

## セットアップ

1. Android Studioでプロジェクトを開く
2. 実機にインストール
3. アプリを起動し、アクセシビリティサービスを有効化

## License

MIT
