# EquityTaper

**EquityTaper** , **Northfield Software LTD** tarafından geliştirilmiş, profesyonel düzeyde ipotek amortismanı (amortization), iki haftada bir anapara azaltımı (biweekly curtailment) ve yeniden finansman başabaş (refinance breakeven) çalışma tezgahıdır.

## Genel Bakış

EquityTaper; ipotek amortisman takviminden yıllar silmek, toplu anapara yeniden yapılandırmalarını (lump-sum recast) modellemek, PMI (Özel İpotek Sigortası) düşüşünü takip etmek ve kesin yeniden finansman başabaş noktalarını hesaplamak isteyen ev sahipleri için tasarlanmıştır. Tam gizlilikle ve hiçbir banka kimlik bilgisi gerektirmeden tamamen yerel olarak çalışır.

## Temel Özellikler

- **Kuruş Hassasiyetinde Amortisman Motoru**: Sabit ve değişken faizli ipotekleri modelleyen hassas BigDecimal amortisman takvimi.
- **İki Haftada Bir ve Toplu Ödeme Simülatörü**: Tasarruf edilen ayları ve faiz telemetrisini anında görmek için isteğe bağlı ödeme yeniden yapılandırmalarıyla iki haftada bir yapılan azaltımları ve toplu anapara ödemelerini modelleyin.
- **Otomatik PMI Düşüş Takibi**: Özel İpotek Sigortası'nın kaldırılması için %78 ve %80 LTV (Kredi/Değer) eşiklerinin otomatik takibi ve bildirimi.
- **NPV Yeniden Finansman Başabaş Analizcisi**: Kapanış maliyetlerini, indirim puanlarını ve yeni Yıllık Yüzde Oranlarını (APR) hesaba katarak gerçek net bugünkü değer (NPV) başabaş ufkunu hesaplayın.
- **Gemini 2.5 Flash Belge Ayrıştırıcısı**: Kredi Tahminleri ve Kapanış Açıklamalarının doğrudan yapılandırılmış amortisman girdilerine yapay zeka destekli ayrıştırılması.
- **Glance Araç Takımları ve Kısayollar**: Amortisman hesaplayıcılarına anında erişim için ana ekran araç takımları ve uygulama kısayolları.
- **Önce Gizlilik**: Zorunlu oturum açma olmaksızın %100 çevrimdışı öncelikli yürütme ve Firebase aracılığıyla isteğe bağlı güvenli çoklu cihaz senkronizasyonu.
- **Reklamsız**: Temiz, dikkat dağıtmayan prosumer çalışma tezgahı deneyimi.

## Özellik Tablosu

| Özellik | Ücretsiz Sürüm (Free) | Pro Sürüm (Pro) |
| :--- | :---: | :---: |
| Kuruş Hassasiyetinde Amortisman ve İki Haftada Bir Hesaplayıcı | ✅ | ✅ |
| Çift Eğrili Anapara - Faiz Grafiği | ✅ | ✅ |
| Tekli Kredi Toplu Yeniden Yapılandırma ve PMI Tahmincisi | ✅ | ✅ |
| 30 Yıllık Aylık Amortisman CSV Dışa Aktarımı | ✅ | ✅ |
| Gemini 2.5 Flash Kredi Tahmini ve Kapanış Açıklaması Ayrıştırıcısı | ❌ | ✅ |
| Çoklu Cihaz Güvenli Bulut Senkronizasyonu (Firebase Auth + Firestore) | ❌ | ✅ |
| Çoklu Borç Veren Yen finansman ve Puan Başabaş Matrisi | ❌ | ✅ |
| Markalı Müşteri/Komisyoncu PDF Takvim Dışa Aktarımı | ❌ | ✅ |

## Gizlilik Politikası

Veri toplama ve gizlilik ile ilgili ayrıntılar için lütfen [Gizlilik Politikası](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper) sayfasına bakın.

## Derleme Talimatları

Hata ayıklama APK'sını yerelde derlemek için:

```bash
./gradlew assembleDebug
```

## Lisans

Copyright © 2026 Northfield Software LTD. Apache-2.0 Lisansı altında lisanslanmıştır.
