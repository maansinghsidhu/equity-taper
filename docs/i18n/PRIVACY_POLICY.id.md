# Kebijakan Privasi EquityTaper

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (`89 Queens Head Road, Birmingham, UK`)  
**Kontak:** `maanindersinghsidhu@gmail.com`

## 1. Arsitektur Privasi Inti (Offline-First)
EquityTaper dirancang sebagai **workbench amortisasi KPR, curtailment, dan breakeven refinancing yang mengutamakan offline (offline-first)**. Perhitungan keuangan inti, jadwal amortisasi, recast lump-sum, proyeksi penurunan PMI, ekspor CSV, dan laporan PDF bermerek dieksekusi **100% secara lokal di perangkat Anda**.

- Kami **tidak** mengharuskan pembuatan akun atau kredensial bank untuk menggunakan EquityTaper.
- Semua profil KPR, peristiwa lump-sum, dan skenario refinancing disimpan secara pribadi di perangkat Anda di dalam database Room lokal yang terenkripsi dan preferensi Jetpack DataStore.
- Pencadangan Otomatis Android (Android Auto Backup) yang tidak terenkripsi mengecualikan database KPR Room lokal Anda.

## 2. Fitur Cloud Opsional & Layanan Pihak Ketiga
Permintaan jaringan terjadi **hanya** ketika Anda secara eksplisit memanggil fitur online opsional:

1. **Sinkronisasi Cloud Multi-Perangkat Opsional (Pro):** Jika Anda memilih untuk masuk dengan Google Credential Manager (`Google Sign-In`) dan mengetuk **Sync Cloud**, EquityTaper melakukan autentikasi melalui tenant Firebase Identity Platform terisolasi (`equity-taper-56ejh`) dan menyimpan dokumen JSON KPR berlingkup pengguna yang terenkripsi di dalam database Cloud Firestore bernama (`equity-taper`). Hanya akun terautentikasi Anda yang dapat membaca atau menghapus catatan terisolasi tenant Anda.
2. **Parser Pengungkapan Penutupan Gemini 2.5 Flash Opsional (Pro):** Jika Anda mengetuk **Extract Terms** atau **Pick Photo**, teks atau gambar yang dipilih dikirimkan melalui TLS via Firebase AI Logic ke model Gemini 2.5 Flash Google semata-mata untuk mengurai angka pokok terstruktur, APR, escrow, PMI, origination, dan biaya penutupan kembali ke perangkat Anda.
3. **Google Play Billing:** Langganan dalam aplikasi (`equitytaper_pro_monthly`, `equitytaper_pro_yearly`) dan buka kunci seumur hidup (`equitytaper_pro_lifetime`) diproses secara ketat oleh Google Play Billing. Northfield Software LTD tidak pernah menerima atau menyimpan detail kartu pembayaran Anda.

## 3. Tanpa Iklan & Tanpa Pelacakan Perilaku
EquityTaper berisi **nol SDK iklan pihak ketiga**, nol pengidentifikasi pelacakan lintas aplikasi, dan nol pengumpul telemetri tersembunyi.

## 4. Ekspor, Retensi, & Penghapusan Data
- **Ekspor:** Anda dapat mengekspor jadwal amortisasi Anda ke CSV/PDF atau mencadangkan workbench Anda ke JSON lokal kapan saja.
- **Hapus:** Menghapus pinjaman secara lokal akan segera menghapus jadwal dan penawaran refinancing-nya. Menghapus instalasi EquityTaper akan menghapus semua data Room dan DataStore lokal. Untuk meminta penghapusan catatan Cloud Sync opsional, kirim email ke `maanindersinghsidhu@gmail.com`.

## 5. Hubungi Kami
Jika Anda memiliki pertanyaan seputar privasi, hubungi **Northfield Software LTD**, `89 Queens Head Road, Birmingham, UK`, melalui `maanindersinghsidhu@gmail.com`.
