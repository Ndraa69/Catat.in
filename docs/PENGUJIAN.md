# Uji Penerimaan Catat.in — PRD 2.1

Status awal seluruh skenario: **belum dieksekusi** pada perangkat. Gunakan emulator baru atau data eksperimen. Pastikan aplikasi tidak memiliki data pribadi sebelum melakukan uji hapus.

| ID | Langkah uji | Hasil yang diharapkan | Hasil aktual |
|---|---|---|---|
| AC-01 | Install pada emulator bersih. Isi saldo awal Rp 500.000, lanjut; tutup lalu buka kembali. Ulangi pada install bersih dengan pilihan Lewati. | Dashboard terbuka; saldo Rp 500.000 atau Rp 0 untuk lewati; onboarding tidak muncul lagi. | Belum diuji |
| AC-02 | Klik +. Isi nominal 0, kategori kosong; coba nominal 25.000 dan pilih kategori yang sesuai. Ubah jenis transaksi. | Pesan merah untuk nominal/kategori tidak valid; Simpan nonaktif sampai valid; jenis berubah, kategori lama dilepas. | Belum diuji |
| AC-03 | Saldo awal Rp 500.000, tambah pemasukan Rp 850.000 dan pengeluaran Rp 25.000 pada bulan berjalan. | Saldo Rp 1.325.000; arus kas masuk Rp 850.000, keluar Rp 25.000 tanpa restart. | Belum diuji |
| AC-04 | Buka detail pengeluaran Rp 25.000 → Ubah → ganti jadi Rp 35.000. | Form sama dengan data terisi; saldo menjadi Rp 1.315.000. | Belum diuji |
| AC-05 | Tambah kategori kustom Pengeluaran, buat transaksi Rp 10.000, lalu hapus kategori itu. Ulangi untuk Pemasukan. | Kategori terhapus; transaksi berpindah ke Lainnya sesuai jenis; nominal & saldo tidak berubah. Kategori bawaan tidak mempunyai aksi hapus. | Belum diuji |
| AC-06 | Tambah transaksi pada Desember tahun ini dan November tahun lalu. Filter bulan serta tahun tertentu, kategori dan kata kunci. | Hanya data sesuai seluruh filter tampil, dikelompokkan tanggal dan urut terbaru. | Belum diuji |
| AC-07 | Pengaturan → Ekspor CSV; pilih Downloads, buka hasil. Ulangi JSON. | Pemilih file sistem terbuka; kedua file berisi saldo awal dan transaksi lokal; jika dibatalkan, tampil pemberitahuan. | Belum diuji |
| AC-08 | Setelah install/sync, aktifkan mode pesawat dan ulangi tambah, edit, hapus, kategori, pencarian, ekspor lokal. Periksa merged manifest Android Studio. | Semua fitur berfungsi tanpa jaringan. `android.permission.INTERNET` tidak ada. Android Auto Backup dimatikan. | Belum diuji |

Tambahan: uji detail → Hapus → Batal (data tetap ada); konfirmasi Hapus (data hilang dan saldo berubah); set saldo awal dari Pengaturan dan periksa Dashboard. Uji 5 transaksi untuk memastikan Dashboard hanya menampilkan 4 terakhir. Uji tanggal pilihan pada zona waktu perangkat Indonesia; DatePicker tidak boleh menggeser tanggal. Uji input Long yang terlalu besar: muncul kesalahan, tidak tersimpan.

## Jalankan tes menggunakan Terminal Android Studio

Windows:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:assembleDebug
```

Mac/Linux: ganti `.\gradlew.bat` dengan `./gradlew`.

Test unit `FinanceRulesTest`: saldo akumulasi, arus kas bulan tertentu, filter tahun/bulan/keterangan/kategori, format rupiah.

Test perangkat `RoomIntegrityTest`: migrasi kategori kustom dua jenis, proteksi bawaan, perubahan nama terlihat pada transaksi lama, format CSV/JSON. Dibutuhkan emulator/HP terhubung untuk `connectedDebugAndroidTest`.

Periksa Merged Manifest, bukan hanya file manifest sumber, untuk memastikan dependensi tidak menyisipkan izin internet. Jangan klaim lulus sebelum seluruh uji aktual selesai.
