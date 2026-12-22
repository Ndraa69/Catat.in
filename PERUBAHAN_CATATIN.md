# Perubahan Catat.in

1. Logo Green Wallet dari pengguna ditampilkan pada layar onboarding saat memasukkan saldo awal.
2. Kartu kategori pada Kelola Kategori dapat diketuk untuk membuka rincian transaksi kategori tersebut.
3. Rincian kategori menampilkan total, jumlah transaksi, tanggal, keterangan, dan nominal setiap transaksi. Mengetuk transaksi membuka Detail Transaksi yang sudah ada.
4. Label "Bawaan" dihilangkan dari UI Kelola Kategori. Perlindungan kategori bawaan tetap aktif.

5. Dashboard menampilkan analisis pengeluaran per bulan dalam grafik donat, rincian nominal dan persentase per kategori, serta insight kategori dengan pengeluaran terbesar.
6. Pemilih bulan sebelumnya/berikutnya ditambahkan agar pola pengeluaran bulan lain dapat diperiksa.
7. Pengaturan menyediakan mode terang dan mode gelap. Pilihan tema disimpan melalui DataStore sehingga tetap digunakan saat aplikasi dibuka kembali.

## Perlindungan data

Perubahan ini tidak mengubah skema Room, versi database, proses onboarding, DataStore, atau mekanisme penghapusan data. Tidak ada perintah reset database atau penghapusan riwayat.

Untuk mempertahankan data pada perangkat, pasang pembaruan dengan applicationId yang sama (`com.indra.catatin`) di atas aplikasi yang sudah terpasang. Jangan uninstall aplikasi atau menghapus data aplikasi sebelum pembaruan. Data Room dan DataStore tersimpan di perangkat, bukan di dalam source ZIP.

## Catatan build

Build belum dapat diverifikasi di lingkungan ini karena Gradle Wrapper memerlukan unduhan Gradle 9.6.0 dari services.gradle.org dan jaringan tidak tersedia. Buka project di Android Studio dan jalankan Gradle Sync serta `:app:assembleDebug` untuk verifikasi akhir.
