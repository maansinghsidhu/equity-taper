# EquityTaper Gizlilik Politikası

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`89 Queens Head Road, Birmingham, UK`)  
**İletişim:** `maanindersinghsidhu@gmail.com`

## 1. Temel Gizlilik Mimarisi (Çevrimdışı Öncelikli)
EquityTaper, **çevrimdışı öncelikli bir ipotek amortismanı, azaltım ve yeniden finansman başabaş çalışma tezgahı** olarak tasarlanmıştır. Temel finansal hesaplamalar, amortisman takvimleri, toplu ödeme yeniden yapılandırmaları, PMI düşüş tahminleri, CSV dışa aktarımları ve markalı PDF raporları **cihazınızda %100 yerel olarak** çalıştırılır.

- EquityTaper'ı kullanmak için hesap oluşturmanız veya banka kimlik bilgileri sağlamanız **gerekmez**.
- Tüm ipotek profilleri, toplu ödeme olayları ve yeniden finansman senaryoları, cihazınızda şifrelenmiş yerel bir Room veritabanında ve Jetpack DataStore tercihlerinde özel olarak saklanır.
- Şifrelenmemiş Android Otomatik Yedekleme (Android Auto Backup), yerel Room ipotek veritabanınızı harici tutar.

## 2. İsteğe Bağlı Bulut Özellikleri ve Üçüncü Taraf Hizmetleri
Ağ istekleri **yalnızca** isteğe bağlı bir çevrimiçi özelliği açıkça başlattığınızda gerçekleşir:

1. **İsteğe Bağlı Çoklu Cihaz Bulut Senkronizasyonu (Pro):** Google Credential Manager (`Google ile Oturum Aç`) kullanarak oturum açmayı seçer ve **Sync Cloud** öğesine dokunursanız, EquityTaper yalıtılmış bir Firebase Identity Platform kiracısı (`equity-taper-56ejh`) aracılığıyla kimlik doğrulaması yapar ve şifrelenmiş kullanıcı kapsamlı ipotek belgenizi adlandırılmış Cloud Firestore veritabanımız (`equity-taper`) içinde saklar. Yalnızca kimliği doğrulanmış hesabınız kiracı yalıtımlı kayıtlarınızı okuyabilir veya silebilir.
2. **İsteğe Bağlı Gemini 2.5 Flash Kapanış Açıklaması Ayrıştırıcısı (Pro):** **Extract Terms** veya **Pick Photo** öğesine dokunursanız, metin veya seçilen görüntü, yapılandırılmış anapara, APR, emanet, PMI, başlangıç ve kapanış maliyeti rakamlarını cihazınıza geri ayrıştırmak amacıyla Firebase AI Logic aracılığıyla TLS üzerinden Google'ın Gemini 2.5 Flash modeline iletilir.
3. **Google Play Faturalandırma:** Uygulama içi abonelikler (`equitytaper_pro_monthly`, `equitytaper_pro_yearly`) ve ömür boyu kilit açma (`equitytaper_pro_lifetime`) sıkı bir şekilde Google Play Faturalandırma tarafından işlenir. Northfield Software LTD asla ödeme kartı bilgilerinizi almaz veya saklamaz.

## 3. Reklamsız ve Davranışsal İzleme Yok
EquityTaper **sıfır üçüncü taraf reklam SDK'sı**, sıfır uygulamalar arası izleme tanımlayıcısı ve sıfır gizli telemetri toplayıcısı içerir.

## 4. Veri Dışa Aktarma, Saklama ve Silme
- **Dışa Aktarma:** Amortisman takvimlerinizi istediğiniz zaman CSV/PDF olarak dışa aktarabilir veya çalışma tezgahınızı yerel JSON olarak yedekleyebilirsiniz.
- **Silme:** Bir krediyi yerelde silmek, takvimini ve yeniden finansman tekliflerini hemen kaldırır. EquityTaper'ı kaldırmak, tüm yerel Room ve DataStore verilerini siler. İsteğe bağlı Bulut Senkronizasyonu kayıtlarının silinmesini istemek için `maanindersinghsidhu@gmail.com` adresine e-posta gönderin.

## 5. Bize Ulaşın
Gizlilikle ilgili sorularınız için **Northfield Software LTD** (`89 Queens Head Road, Birmingham, UK`), `maanindersinghsidhu@gmail.com` adresinden bizimle iletişime geçin.
