# Kebijakan Privasi — KitSheet

**Pengembang:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**Paket:** `com.northfield.kitsheet`  
**Tanggal Efektif:** 28 Desember 2026

## 1. Penyimpanan Offline-First
KitSheet menyimpan inventaris koper Pelican Anda, nomor seri perlengkapan, prasetel tarif harian, dan call sheet syuting secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Tidak ada akun atau login yang diperlukan untuk menggunakan fitur inti.

## 2. Izin Kamera
`android.permission.CAMERA` digunakan secara eksklusif saat Anda membuka Pemindai Seri &amp; Koper dalam aplikasi untuk memotret label perlengkapan atau isi koper. Foto tidak pernah diunggah kecuali Anda secara eksplisit memicu analisis Gemini AI dalam mode Pro.

## 3. Cloud Sync Opsional &amp; Gemini AI (Pro)
Jika Anda memilih untuk login dengan Google di Pengaturan Pro, data Anda diautentikasi melalui Firebase Identity Platform (`kit-sheet-mjbgx`) dan disinkronkan khusus ke catatan pengguna pribadi Anda di Cloud Firestore (`kit-sheet`). Saat menggunakan ekstraksi brief Gemini AI atau foto koper, teks atau gambar yang dikirimkan diproses melalui Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengembalikan call-sheet terstruktur atau data seri.

## 4. Pembelian &amp; Periklanan
Langganan dalam aplikasi dan pembukaan seumur hidup diproses secara aman melalui Google Play Billing. KitSheet berisi **nol SDK iklan pihak ketiga** dan **nol pelacakan perilaku**.

## 5. Kontak &amp; Penghapusan Data
Untuk meminta penghapusan catatan yang disinkronkan ke cloud opsional atau mengajukan pertanyaan privasi, email `maanindersinghsidhu@gmail.com`.