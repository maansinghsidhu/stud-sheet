# プライバシーポリシー — StudSheet (`com.northfield.studsheet`)

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**オンラインポリシーURL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. ローカルファーストオフライン動作
StudSheetはデフォルトで100%オフラインで動作します。すべての石膏ボード積算、粗い開口部、下地計算、カスタム価格表、案件履歴は、デバイス上のRoom SQLiteおよびAndroid DataStoreにローカルに保存されます。アカウント登録は不要であり、広告SDKやサードパーティ製アナリティクストラッカーは一切含まれていません。

## 2. オプショナルGoogleログイン & クラウドチーム同期 (Pro)
デバイス間でプロジェクトを同期するためにGoogle Credential Manager経由でサインインすることを選択した場合、StudSheetはFirebase Identity Platform（テナント `stud-sheet-wo23f`）を使用して認証を行い、同期された積算レコードのみをCloud Firestore (`stud-sheet`) 内のプライベートな `users/{uid}` パスに保存します。いつでもサインアウトでき、ローカルデータはそのまま維持されます。

## 3. オプショナルAI平面図 & 壁面写真抽出 (Pro)
パーミッション不要のAndroidフォトピッカー (`PickVisualMedia`) を介して平面図や下地壁の写真を選択すると、StudSheetはその選択された画像のみをFirebase AI Logic (`gemini-2.5-flash`) に送信し、部屋の寸法と開口部を抽出します。StudSheetは広範な `READ_MEDIA_IMAGES` または `CAMERA` パーミッションを要求しません。

## 4. Google Play 課金
アプリ内サブスクリプションおよび買い切りプランの解放は、Google Play Billingによって排他的に処理されます。Northfield Software LTDは、お客様の決済カード詳細を受信または保存することは一切ありません。

## 5. お問い合わせ & データ削除
同期されたクラウドデータの削除リクエストやプライバシーに関するご質問については、`maanindersinghsidhu@gmail.com` までお問い合わせください。
