# EquityTaper

**EquityTaper** adalah workbench amortisasi KPR (mortgage amortization), curtailment dua mingguan, dan breakeven refinancing kelas profesional yang dikembangkan oleh **Northfield Software LTD**.

## Ringkasan

EquityTaper dirancang untuk pemilik rumah yang ingin memangkas tahun-tahun dari jadwal amortisasi KPR mereka, memodelkan recast pokok lump-sum, melacak penurunan PMI (Asuransi KPR Swasta), dan menghitung titik impas refinancing yang akurat—semuanya secara lokal dengan privasi lengkap dan tanpa memerlukan kredensial bank.

## Fitur Utama

- **Mesin Amortisasi Presisi-Sen**: Pemodelan jadwal amortisasi BigDecimal presisi tinggi untuk KPR suku bunga tetap dan variabel.
- **Simulator Dua Mingguan & Lump-Sum**: Modelkan curtailment dua mingguan dan pelunasan pokok lump-sum dengan recast pembayaran opsional untuk melihat telemetri bulan dan bunga yang berhasil dihemat secara instan.
- **Pelacakan Otomatis Penurunan PMI**: Pelacakan otomatis dan pemberitahuan ambang batas LTV (Loan-to-Value) 78% dan 80% untuk penghapusan Asuransi KPR Swasta.
- **Analisis Breakeven Refinancing NPV**: Hitung horizon titik impas Net Present Value (NPV) yang sebenarnya dengan memperhitungkan biaya penutupan, poin diskon, dan APR baru.
- **Parser Dokumen Gemini 2.5 Flash**: Pemrosesan bertenaga AI untuk Perkiraan Pinjaman (Loan Estimates) dan Pengungkapan Penutupan (Closing Disclosures) langsung ke dalam input amortisasi terstruktur.
- **Glance Widget & Pintasan**: Widget layar beranda dan pintasan aplikasi untuk akses instan ke kalkulator amortisasi.
- **Mengutamakan Privasi**: Eksekusi 100% offline-first tanpa login wajib dan sinkronisasi multi-perangkat opsional yang aman melalui Firebase.
- **Tanpa Iklan**: Pengalaman workbench prosumer yang bersih dan bebas gangguan.

## Tabel Fitur

| Fitur | Versi Gratis (Free) | Versi Pro (Pro) |
| :--- | :---: | :---: |
| Kalkulator Amortisasi & Dua Mingguan Presisi-Sen | ✅ | ✅ |
| Grafik Kurva Ganda Pokok vs Bunga | ✅ | ✅ |
| Recast Lump-Sum Pinjaman Tunggal & Estimator PMI | ✅ | ✅ |
| Ekspor CSV Amortisasi Bulanan 30 Tahun | ✅ | ✅ |
| Parser Perkiraan Pinjaman & Penutupan Gemini 2.5 Flash | ❌ | ✅ |
| Sinkronisasi Cloud Aman Multi-Perangkat (Firebase Auth + Firestore) | ❌ | ✅ |
| Matriks Breakeven Refinancing & Poin Multi-Pemberi Pinjaman | ❌ | ✅ |
| Ekspor Jadwal PDF Klien/Broker Bermerek | ❌ | ✅ |

## Kebijakan Privasi

Untuk detail mengenai pengumpulan data dan privasi, silakan baca [Kebijakan Privasi](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper).

## Petunjuk Build

Untuk membuild APK debug secara lokal:

```bash
./gradlew assembleDebug
```

## Lisensi

Copyright © 2026 Northfield Software LTD. Dilisensikan di bawah Lisensi Apache-2.0.
