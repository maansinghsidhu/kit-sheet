# プライバシーポリシー — KitSheet

**開発者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**パッケージ:** `com.northfield.kitsheet`  
**発効日:** 2026年12月28日

## 1. オフラインファーストのストレージ
KitSheetは、ペリカンケースのインベントリ、機材シリアルナンバー、日当レート、撮影コールシートをAndroid RoomとDataStoreを使用してデバイス上にローカル保存します。コア機能を使用するためにアカウントやサインインは必要ありません。

## 2. カメラの権限
`android.permission.CAMERA` は、機材ラベルやケース内の写真を撮影するためにアプリ内のシリアル＆ケーススキャナーを開く場合にのみ使用されます。ProモードでGemini AI分析を明示的にトリガーしない限り、写真がアップロードされることはありません。

## 3. オプションのクラウド同期 &amp; Gemini AI (Pro)
Pro設定でGoogleサインインを選択した場合、データはFirebase Identity Platform (`kit-sheet-mjbgx`) を介して認証され、Cloud Firestore (`kit-sheet`) 内のプライベートユーザーレコードにのみ同期されます。Gemini AIブリーフまたはケース写真抽出を使用する場合、送信されたテキストまたは画像は、構造化されたコールシートまたはシリアルデータを返す目的のみで Firebase AI Logic (`gemini-2.5-flash`) を介して処理されます。

## 4. 購入と広告
アプリ内サブスクリプションおよび買い切り版は、Google Play Billingを通じて安全に処理されます。KitSheetには**サードパーティの広告SDKは一切含まれておらず**、**行動追跡も行われません**。

## 5. お問い合わせとデータ削除
クラウド同期されたレコードの削除依頼やプライバシーに関するご質問は、`maanindersinghsidhu@gmail.com` までメールでお問い合わせください。
