# Validasi empiris pengguna — belum dilakukan

PRD mensyaratkan wawancara 3–5 mahasiswa sebelum memfinalkan kategori bawaan dan laporan akhir. Tidak ada data responden atau hasil wawancara di arsip yang diterima. Nama kategori bawaan dari commit `6e39ccc` dipertahankan sementara. Implementasi CRUD kategori tetap dapat diuji tanpa menganggap daftar bawaan sudah tervalidasi.

Gunakan 6 pertanyaan wawancara asli yang telah disusun dalam kegiatan riset. Jika belum tersedia, berikut **usulan draf**, bukan pengganti resmi atau hasil wawancara:

1. Bagaimana cara Anda mencatat pemasukan dan pengeluaran saat ini?
2. Dalam situasi apa transaksi biasanya tidak tercatat atau terlupakan?
3. Kategori pemasukan apa saja yang Anda temui dalam kehidupan sehari-hari?
4. Kategori pengeluaran apa saja yang paling sering Anda gunakan?
5. Informasi ringkasan dan filter riwayat apa yang paling membantu Anda memantau uang berdasarkan catatan?
6. Bagaimana kebutuhan Anda untuk menyimpan atau mengekspor catatan transaksi secara lokal tanpa akun dan internet?

Catat jawaban aktual, persetujuan responden, kode anonim, tanggal wawancara, dan simpulan berdasarkan temuan. Jangan mengisi data simulasi sebagai data nyata.

| Kode | Tanggal | Ringkasan jawaban Q1–Q6 | Implikasi terhadap kategori bawaan |
|---|---|---|---|
| M1 | | | |
| M2 | | | |
| M3 | | | |
| M4 (opsional) | | | |
| M5 (opsional) | | | |

Setelah wawancara, evaluasi apakah kategori bawaan perlu disesuaikan. Pertahankan kategori cadangan Lainnya terpisah untuk Pemasukan/Pengeluaran dan jangan menghapus kategori lama yang masih direferensikan transaksi tanpa migrasi yang menjaga data. Dokumentasikan perubahan dalam Git.
