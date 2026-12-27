# EquityTaper プライバシーポリシー

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**連絡先:** maanindersinghsidhu@gmail.com

## 1. コアプライバシーアーキテクチャ（オフラインファースト）
EquityTaperは、**オフラインファーストの住宅ローン償還・繰り上げ返済・借り換え損益分岐点ワークベンチ**として設計されています。主要な金融計算、返済スケジュール、一括繰り上げ返済、PMI解除予測、CSVエクスポート、およびブランド付きPDFレポートは、**すべてお使いのデバイス上で100%ローカルに**実行されます。

- EquityTaperのご利用にあたり、アカウントの作成や銀行の認証情報は**必要ありません**。
- すべてのローンプロファイル、一括返済イベント、借り換えシナリオは、暗号化されたローカルの Room データベースおよび Jetpack DataStore プレフィランス内にデバイス上でプライベートに保存されます。
- 暗号化されていないAndroidの自動バックアップは、ローカルのRoomローンデータベースを除外します。

## 2. オプションのクラウド機能とサードパーティサービス
ネットワークリクエストは、オプションのオンライン機能を明示的に呼び出した場合に**のみ**発生します。

1. **オプションのマルチデバイスクラウド同期 (Pro):** Google Credential Manager (Google Sign-In) を使用してサインインし、**Sync Cloud** をタップすると、EquityTaperは独立したFirebase Identity Platformテナント (equity-taper-56ejh) を介して認証を行い、暗号化されたユーザーごとのローンJSONドキュメントを名前付きのCloud Firestoreデータベース (equity-taper) 内に保存します。認証されたアカウントのみが、テナント分離されたレコードを読み取りまたは削除できます。
2. **オプションの Gemini 2.5 Flash クロージング開示パーサー (Pro):** **条件を抽出** または **写真を選択** をタップすると、テキストまたは選択された画像がFirebase AI Logicを介してTLS経由でGoogleのGemini 2.5 Flashモデルに送信され、元金、APR、エスクロー、PMI、組成費用、クロージングコストの構造化された数値をデバイスに解析して返すためだけに処理されます。
3. **Google Play Billing:** アプリ内サブスクリプション (equitytaper_pro_monthly、equitytaper_pro_yearly) および買い切り版の無期限アンロック (equitytaper_pro_lifetime) は、Google Play Billingによって厳格に処理されます。Northfield Software LTDは、お客様の支払いカードの詳細を受信または保存することは一切ありません。

## 3. 広告ゼロおよび行動追跡ゼロ
EquityTaperには、**サードパーティの広告SDKは一切含まれておらず**、アプリ間追跡識別子や隠れたテレメトリーコレクターも一切ありません。

## 4. データの出力、保持、削除
- **出力 (エクスポート):** 返済スケジュールをCSV/PDFにエクスポートしたり、ワークスペースをローカルJSONにいつでもバックアップしたりできます。
- **削除:** ローンをローカルで削除すると、そのスケジュールと借り換えの見積もりが即座に削除されます。EquityTaperをアンインストールすると、すべてのローカルRoomおよびDataStoreデータが消去されます。オプションのクラウド同期レコードの削除をリクエストするには、maanindersinghsidhu@gmail.com までメールでお問い合わせください。

## 5. お問い合わせ
プライバシーに関するご質問は、**Northfield Software LTD** (89 Queens Head Road, Birmingham, UK) の maanindersinghsidhu@gmail.com までお問い合わせください。
