# StudSheet (`com.northfield.studsheet`)

**数秒で石膏ボード、パテ、テープ、木製/軽量鉄骨スタッドの下地積算を完了。**

StudSheetは、Kotlin、Jetpack Compose、Material 3、Room、DataStore、Jetpack Glance、Google Play Billing v8、Firebase AI Logic (`gemini-2.5-flash`)、およびテナントスコープのCloud Firestore同期を使用して構築された、乾式壁ハンーパー、テーパー、フレーマー、および総合建設業者向けの本格的な商用グレードAndroid推計アプリです。

## 主な機能

- **100%オフフライン無料プラン**: ログイン不要、広告なし、水平 vs 垂直の貼り方最適化と開口部控除付きの部屋ごとの石膏ボード枚数 (`4x8`, `4x9`, `4x10`, `4x12`) の即座の集計。
- **インタラクティブ壁面展開図グリッドキャンバス**: スケールされた図面グリッドを直接タップしてドアや窓を配置・検査。`16インチ`/`24インチ` O.C. スタッドピッチと千鳥状ボード継ぎ目に対応。
- **USGレベル 1〜5 仕上げ計算**: ジョイントコンパウンド（ガロンバケツ `4.5 gal`）、ペーパー/メッシュテープ、`8/10/12フィート` コーナービード、粗目/細目石膏ボードビスの数量算出 (`~1.25/sq ft`)。
- **木製 & 軽量鉄骨スタッド下地**: `2x4`/`2x6` 木製および `3-5/8インチ`/`6インチ` (`25ga`/`20ga`) 鉄骨下地（プレート/トラック、キング/ジャック/クリップルスタッド、ヘッダー木材を含む）。
- **ネイティブAndroidスーパーパワー**: 静的アプリショートカット（*新規石膏ボード部屋*、*軽量鉄骨壁*、*パテ & テープ確認*）、CSV共有ターゲットインポート、Jetpack Glanceホーム画面ウィジェット。
- **プロプラン (Google Play Billing v8)**: マルチモーダルAI平面図 & 下地壁写真抽出ツール (`gemini-2.5-flash`)、自社ブランド付きクライアント見積PDF提案書、カスタム単価表、オプショナルマルチデバイスGoogleログイン + Firestore同期。

## クラウドビルド & リリース

すべてのビルド、Spotless、Detekt、Android Lint、Robolectric Compose UIテスト、R8フルモード圧縮、16 KBアライメントチェック、KVM Maestro E2Eフロー、署名済みPlay AAB検証はGitHub Actionsで実行されます。

- **プライバシーポリシー**: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet
- **開発者**: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
