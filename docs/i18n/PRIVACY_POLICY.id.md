# Kebijakan Privasi — StudSheet (`com.northfield.studsheet`)

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**URL Kebijakan Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. Operasi Offline Berbasis Lokal
StudSheet bekerja 100% offline secara default. Semua estimasi lembar drywall, bukaan kasar, perhitungan rangka, buku harga satuan, dan riwayat pekerjaan disimpan secara lokal di perangkat Anda di Room SQLite dan Android DataStore. Kami tidak memerlukan pendaftaran akun, dan StudSheet tidak berisi SDK periklanan atau pelacak analitik pihak ketiga.

## 2. Login Google Opsional & Sinkronisasi Tim Cloud (Pro)
Jika Anda memilih untuk masuk melalui Google Credential Manager untuk menyinkronkan proyek di berbagai perangkat, StudSheet melakukan otentikasi menggunakan Firebase Identity Platform (tenant `stud-sheet-wo23f`) dan hanya menyimpan catatan estimasi yang disinkronkan di bawah jalur pribadi `users/{uid}` Anda di Cloud Firestore (`stud-sheet`). Anda dapat keluar kapan saja, meninggalkan data lokal Anda utuh.

## 3. Ekstraksi Foto Denah & Dinding AI Opsional (Pro)
Saat Anda memilih foto denah atau dinding berbingkai melalui Pemilih Foto Android tanpa izin (`PickVisualMedia`), StudSheet hanya mengirimkan gambar yang dipilih tersebut ke Firebase AI Logic (`gemini-2.5-flash`) untuk mengekstrak dimensi ruangan dan bukaan kasar. StudSheet tidak meminta izin `READ_MEDIA_IMAGES` atau `CAMERA` yang luas.

## 4. Google Play Billing
Langganan dalam aplikasi dan pembukaan kunci seumur hidup diproses secara eksklusif oleh Google Play Billing. Northfield Software LTD tidak pernah menerima atau menyimpan detail kartu pembayaran Anda.

## 5. Kontak & Penghapusan Data
Untuk meminta penghapusan data cloud yang disinkronkan atau mengajukan pertanyaan privasi, hubungi `maanindersinghsidhu@gmail.com`.
