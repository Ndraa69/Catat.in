# Catat.in — implementasi PRD 2.1

Kelanjutan commit asli `6e39ccc` — Tambah CatatinViewModel dan rute navigasi Screen. Platform Android native Kotlin, Jetpack Compose Material 3, Room, DataStore, minSdk 29. Versi aplikasi tetap 1.0, versi dokumen PRD 2.1. Tidak ada layanan backend, login, integrasi pembayaran, AI, kamera, lokasi, NFC, atau izin INTERNET.

## Buka dan jalankan

1. Ekstrak ZIP ke folder baru atau terapkan patch pada repo asli (disarankan bila repo sudah terhubung GitHub).
2. Android Studio → **Open** → pilih folder `Catatin` yang memuat `settings.gradle.kts`.
3. Jalankan **Sync Project with Gradle Files**. Versi AGP, Gradle, SDK, Kotlin, dan dependensi mengikuti project asli; pastikan SDK/project JDK yang digunakan pada commit lama masih terpasang. Jangan salin `local.properties` dari komputer lain; Android Studio membuatnya untuk SDK lokalmu.
4. Pilih emulator atau HP Android API 29 ke atas, klik **Run**. Gradle sync/build pertama bisa membutuhkan internet untuk dependensi; aplikasi setelah terpasang dirancang beroperasi tanpa internet.
5. Lakukan uji penerimaan dalam `docs/PENGUJIAN.md`. Uji pertama kali dengan perangkat/emulator bersih. Jangan menghapus data aplikasi yang sudah dipakai untuk transaksi pribadi.

## Terapkan ke repository Git yang sudah ada

Simpan `Catatin_PRD_2.1.patch` di luar repo, misalnya folder Downloads. Buka Terminal Android Studio pada project lama. Pastikan `git status` bersih, dan commit dasar adalah `6e39ccc` (atau periksa kompatibilitas bila sudah berubah):

```bash
git status
git log -1 --oneline
git apply --check "C:/Users/NamaKamu/Downloads/Catatin_PRD_2.1.patch"
git apply "C:/Users/NamaKamu/Downloads/Catatin_PRD_2.1.patch"
```

Ganti `NamaKamu` dengan nama folder user Windows atau gunakan lokasi patch yang sebenarnya. Jika `--check` gagal, jangan paksa; periksa perubahan lokal atau minta bantuan. Setelah build dan uji lolos:

```bash
git add app/src docs README.md
git commit -m "Implementasi fitur inti Catat.in sesuai PRD 2.1"
git push origin master
```

Ganti `master` jika branch aktif berbeda. Tidak ada push atau commit baru yang dibuat oleh asisten.

## Implementasi FR

- FR-01 — Onboarding satu kali dan saldo awal DataStore; pilihan lewati Rp 0.
- FR-02 — Saldo akumulasi, pemasukan/pengeluaran bulan berjalan, maksimal 4 transaksi terbaru, empty state dan FAB.
- FR-03 — Satu form tambah/ubah; nominal rupiah dengan titik ribuan, toggle jenis, pilihan kategori, DatePicker, validasi real-time, simpan Room.
- FR-04 — Riwayat dikelompokkan per hari, pencarian kategori/keterangan, filter jenis, kategori, bulan dan tahun.
- FR-05 — Detail lengkap, ubah, dialog konfirmasi hapus, kalkulasi otomatis lewat Flow.
- FR-06 — Dua tab kategori, total transaksi, tambah/ubah kategori kustom, kategori bawaan terkunci, migrasi ke Lainnya di DAO `@Transaction`.
- FR-07 — Ubah saldo awal, ekspor CSV/JSON melalui `CreateDocument`, versi aplikasi dan informasi lokal.
- Enforced local-only — manifest tanpa izin INTERNET, Android Auto Backup dinonaktifkan, aset Material lokal, tanggal/jam perangkat, format lokal Indonesia.

## Dokumen dan catatan

- `docs/PRD_2.1.md`: PRD sumber, isi tidak diubah (spasi akhir baris dinormalisasi).
- `docs/mockup_hifi.html`: mockup Dashboard, Form valid, dan Form error; buka dari browser tanpa jaringan. Representasi visual ikon dalam mockup bukan aset final; Compose memakai Material Icons lokal. Desain disusun berdasarkan palet dan struktur PRD karena aset kerangka SVG tidak ditemukan di arsip.
- `docs/PENGUJIAN.md`: langkah uji AC-01–AC-08 dan perintah tes.
- `docs/VALIDASI_PENGGUNA.md`: panduan mengisi riset aktual. Daftar kategori bawaan yang ada pada commit awal dipertahankan sementara, belum dianggap final/tervalidasi.

## Status verifikasi

Seluruh FR diimplementasikan di kode sumber. Build belum berhasil dijalankan di lingkungan penyusunan karena wrapper belum tersedia dan akses ke distribusi Gradle diblokir; Android SDK lokal juga tidak tersedia. Unit test dan instrumented test telah ditulis **tetapi belum dijalankan**; jalankan pada Android Studio yang memiliki SDK dan Gradle. Tidak ada APK baru yang dibuat. Mockup diperiksa struktur HTML-nya, tetapi preview visual otomatis tidak tersedia karena executable Chromium tidak lengkap.

Asumsi antarmuka: input saldo awal berupa rupiah nonnegatif (Rp 0 diperbolehkan); transaksi wajib lebih dari nol. Saldo akhir dapat negatif jika pengeluaran melebihi pemasukan. Penyimpanan ekspor menggunakan lokasi lokal yang dipilih pengguna pada pemilih file Android; pilih Downloads/penyimpanan internal. Tidak ada impor/restore otomatis karena tidak diminta PRD.
