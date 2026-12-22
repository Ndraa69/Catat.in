# Catat.in — Catat Keuangan, Tanpa Ribet

<p align="center">
  <strong>Aplikasi pencatatan keuangan pribadi berbasis Android</strong><br>
  Bantu kamu lebih sadar ke mana uang pergi, satu transaksi dalam satu waktu.
</p>

<p align="center">
  <em>Simple • Offline-first • Private • Made for everyday finance</em>
</p>

---

## Tentang Catat.in

**Catat.in** adalah aplikasi Android untuk membantu pengguna mencatat pemasukan dan pengeluaran, mengelompokkan transaksi, serta memantau kondisi keuangan pribadi melalui satu aplikasi yang sederhana.

Mengatur uang tidak selalu mudah. Uang saku, gaji pertama, hasil freelance, biaya makan, transportasi, langganan, hingga pengeluaran impulsif sering kali tercampur dan terlupakan. Ketika catatan tidak teratur, pengguna pun kesulitan mengetahui berapa uang yang masuk, ke mana uang digunakan, dan berapa saldo berdasarkan transaksi yang sudah dicatat.

Catat.in hadir untuk membuat kebiasaan mencatat keuangan terasa lebih praktis dan mudah dilakukan sehari-hari. Tidak perlu membuat akun, menghubungkan rekening, atau bergantung pada koneksi internet. Pengguna cukup mencatat transaksi secara mandiri dan melihat rangkumannya kapan saja melalui perangkat Android.

> **Know your money. Build better habits.**

## Latar Belakang Masalah

Banyak anak muda mulai mengelola uang sendiri ketika memasuki masa kuliah atau dunia kerja. Namun, mencatat setiap transaksi sering dianggap merepotkan dan akhirnya ditunda.

Beberapa masalah yang ingin dibantu oleh Catat.in:

| Permasalahan | Pendekatan Catat.in |
|---|---|
| Sering lupa mencatat transaksi kecil | Form transaksi yang terstruktur untuk mencatat pemasukan dan pengeluaran. |
| Sulit mengetahui uang digunakan untuk apa | Pengelompokan transaksi berdasarkan kategori. |
| Harus menghitung saldo secara manual | Ringkasan saldo diperbarui berdasarkan transaksi yang tersimpan. |
| Riwayat transaksi menumpuk dan sulit dicari | Pencarian serta filter berdasarkan jenis, kategori, bulan, dan tahun. |
| Tidak tahu kategori pengeluaran yang paling besar | Grafik pengeluaran bulanan dan rincian nominal per kategori. |
| Tidak ingin data keuangan tersimpan di layanan cloud | Data transaksi disimpan secara lokal di perangkat. |

Catat.in berfokus pada pencatatan dan pemantauan keuangan pribadi. Aplikasi ini bukan layanan perbankan atau aplikasi pembayaran digital.

## Target Pengguna

Catat.in dirancang terutama untuk pengguna muda, khususnya Gen Z, yang ingin mulai membangun kebiasaan mengelola keuangan tanpa harus menggunakan aplikasi finansial yang kompleks.

Target pengguna meliputi:

- **Mahasiswa dan pelajar** — mengelola uang saku, pemasukan tambahan, dan kebutuhan sehari-hari.
- **Fresh graduate dan pekerja muda** — mulai mengatur gaji, biaya hidup, dan pengeluaran rutin.
- **Freelancer dan pekerja lepas** — mencatat pemasukan yang tidak selalu tetap serta biaya operasional pribadi.
- **Pengguna pemula dalam pengelolaan keuangan** — membutuhkan alat pencatatan yang mudah dipahami dan digunakan.
- **Pengguna yang mengutamakan privasi** — ingin menyimpan catatan keuangan secara lokal tanpa akun dan sinkronisasi cloud.

### Nilai yang Ditawarkan

1. **Mudah dimulai** — pengguna dapat memasukkan saldo awal atau melewatinya dan langsung mulai menggunakan aplikasi.
2. **Pencatatan praktis** — satu form digunakan untuk menambah maupun mengubah transaksi.
3. **Informasi lebih mudah dipahami** — ringkasan dan grafik membantu pengguna membaca catatan keuangannya.
4. **Privasi lebih terjaga** — data disimpan di perangkat, bukan dikirim ke server aplikasi.
5. **Bisa digunakan tanpa internet** — fitur inti berjalan secara lokal, termasuk ketika perangkat tidak terhubung ke jaringan.

*Catatan: target pengguna di atas merupakan sasaran desain produk, bukan klaim bahwa seluruh kelompok tersebut telah divalidasi melalui riset pengguna.*

---

## Fitur Utama

### 1. Onboarding dan Saldo Awal

Saat pertama kali membuka aplikasi, pengguna akan diperkenalkan dengan Catat.in dan dapat memasukkan saldo awal. Jika belum ingin mengisinya, pengguna dapat melewati langkah tersebut dengan saldo awal Rp0.

### 2. Dashboard Keuangan

Dashboard menyajikan gambaran kondisi keuangan berdasarkan catatan yang tersimpan, meliputi:

- Total saldo akumulasi.
- Total pemasukan pada bulan berjalan.
- Total pengeluaran pada bulan berjalan.
- Maksimal empat transaksi terbaru.
- Akses cepat untuk menambahkan transaksi.
- Grafik donat analisis pengeluaran per kategori.
- Rincian nominal dan persentase pengeluaran setiap kategori.
- Insight kategori dengan pengeluaran terbesar.
- Navigasi bulan sebelumnya dan berikutnya untuk meninjau pola pengeluaran.

**Perhitungan saldo:**

`Saldo = Saldo Awal + Total Pemasukan - Total Pengeluaran`

Angka saldo merupakan hasil perhitungan berdasarkan catatan di aplikasi, bukan saldo rekening bank atau dompet digital.

### 3. Pencatatan Pemasukan dan Pengeluaran

Pengguna dapat menambahkan transaksi dengan informasi:

- Jenis transaksi: pemasukan atau pengeluaran.
- Nominal dalam rupiah.
- Kategori transaksi.
- Tanggal transaksi.
- Keterangan tambahan (opsional).

Nominal menggunakan format rupiah dengan pemisah ribuan. Tanggal secara default mengikuti tanggal perangkat dan dapat diubah melalui pemilih tanggal. Validasi membantu mencegah transaksi dengan nominal tidak valid atau kategori yang belum dipilih.

Form yang sama digunakan untuk menambah dan mengubah transaksi agar pengalaman penggunaan tetap konsisten.

### 4. Riwayat Transaksi

Seluruh transaksi dapat ditinjau kembali melalui halaman riwayat. Fitur yang tersedia:

- Pengelompokan transaksi berdasarkan tanggal.
- Pencarian berdasarkan keterangan atau nama kategori.
- Filter jenis transaksi: semua, pemasukan, atau pengeluaran.
- Filter berdasarkan kategori.
- Filter berdasarkan bulan dan tahun.

### 5. Detail, Ubah, dan Hapus Transaksi

Pengguna dapat membuka transaksi untuk melihat informasi lengkap, mengubah data yang sudah dicatat, atau menghapus transaksi.

Penghapusan dilengkapi dialog konfirmasi. Setelah perubahan dilakukan, ringkasan keuangan diperbarui berdasarkan data terbaru.

### 6. Kelola Kategori

Kategori membantu pengguna memahami alokasi pemasukan dan pengeluaran.

- Kategori pemasukan dan pengeluaran dikelola pada tab terpisah.
- Pengguna dapat menambahkan kategori kustom.
- Kategori kustom dapat diubah atau dihapus.
- Kartu kategori dapat dibuka untuk melihat rincian transaksi di dalam kategori tersebut.
- Rincian kategori menampilkan total, jumlah transaksi, tanggal, keterangan, dan nominal.
- Kategori bawaan sistem dilindungi agar tidak terhapus.

Jika kategori kustom yang masih digunakan oleh transaksi dihapus, transaksi terkait dipindahkan ke kategori cadangan **Lainnya** sesuai jenis transaksinya. Dengan demikian, riwayat transaksi tetap terjaga.

### 7. Pengaturan dan Ekspor Data

Halaman pengaturan menyediakan:

- Mengubah saldo awal.
- Mengatur tema terang atau gelap.
- Mengekspor data transaksi ke format CSV atau JSON.
- Melihat informasi versi aplikasi dan penyimpanan lokal.

File ekspor disimpan melalui pemilih dokumen Android sehingga pengguna dapat menentukan lokasi penyimpanannya, misalnya folder Downloads.

---

## Panduan Penggunaan

Berikut alur penggunaan Catat.in dari awal.

### Langkah 1 — Buka aplikasi dan atur saldo awal

1. Jalankan Catat.in di perangkat Android.
2. Pada layar onboarding, masukkan saldo awal yang ingin dijadikan titik awal pencatatan.
3. Jika belum memiliki saldo awal yang ingin dicatat, pilih opsi lewati.
4. Setelah itu, pengguna akan diarahkan ke dashboard.

### Langkah 2 — Catat pemasukan atau pengeluaran

1. Tekan tombol tambah transaksi (`+`) pada dashboard.
2. Pilih jenis transaksi: **Pemasukan** atau **Pengeluaran**.
3. Masukkan nominal transaksi.
4. Pilih kategori yang sesuai.
5. Periksa tanggal transaksi. Ubah melalui date picker jika diperlukan.
6. Tambahkan keterangan bila dibutuhkan.
7. Pastikan informasi sudah benar, kemudian tekan **Simpan**.

Contoh penggunaan:
- Mencatat uang saku atau gaji sebagai pemasukan.
- Mencatat pembelian makanan sebagai pengeluaran.
- Mencatat biaya transportasi sebagai pengeluaran.
- Mencatat pendapatan freelance sebagai pemasukan.

Contoh tersebut hanya ilustrasi penggunaan; kategori yang tersedia mengikuti kategori di dalam aplikasi.

### Langkah 3 — Pantau kondisi keuangan di dashboard

Setelah transaksi disimpan, dashboard akan menampilkan pembaruan saldo dan ringkasan pemasukan serta pengeluaran bulan berjalan.

Gunakan grafik pengeluaran untuk melihat kategori dengan porsi pengeluaran terbesar. Gunakan navigasi bulan untuk membandingkan catatan pada periode yang berbeda.

### Langkah 4 — Cari transaksi lama

1. Buka halaman **Riwayat**.
2. Gunakan kolom pencarian untuk mencari keterangan atau kategori.
3. Pilih filter jenis transaksi jika ingin menampilkan pemasukan atau pengeluaran saja.
4. Atur kategori, bulan, atau tahun sesuai kebutuhan.
5. Ketuk transaksi untuk membuka detailnya.

### Langkah 5 — Ubah atau hapus transaksi

1. Buka transaksi dari dashboard atau riwayat.
2. Pada halaman detail, pilih **Ubah** untuk memperbaiki informasi.
3. Simpan perubahan setelah selesai.
4. Untuk menghapus, pilih **Hapus** dan konfirmasikan tindakan pada dialog yang muncul.

Periksa kembali transaksi sebelum menghapusnya karena penghapusan akan memengaruhi perhitungan saldo.

### Langkah 6 — Kelola kategori

1. Buka halaman **Kategori**.
2. Pilih tab pemasukan atau pengeluaran.
3. Gunakan tombol tambah untuk membuat kategori kustom.
4. Ketuk kategori untuk melihat rincian transaksi di dalamnya.
5. Kelola nama kategori kustom sesuai kebutuhan.

Kategori bawaan sistem tidak dapat dihapus. Jika kategori kustom yang memiliki transaksi dihapus, transaksi terkait akan dialihkan ke kategori Lainnya.

### Langkah 7 — Atur aplikasi dan ekspor data

1. Buka halaman **Pengaturan**.
2. Ubah saldo awal jika diperlukan.
3. Pilih tema terang atau gelap sesuai preferensi.
4. Pilih ekspor CSV atau JSON.
5. Tentukan lokasi penyimpanan melalui pemilih dokumen Android.

Simpan file ekspor di lokasi yang mudah ditemukan agar pengguna memiliki salinan data transaksi.

---

## Keunggulan Catat.in

| Keunggulan | Penjelasan |
|---|---|
| Offline-first | Fitur inti dapat digunakan tanpa koneksi internet. |
| Tanpa registrasi | Tidak memerlukan akun atau proses login. |
| Penyimpanan lokal | Data transaksi dan preferensi disimpan di perangkat pengguna. |
| Pencatatan terstruktur | Transaksi memiliki jenis, nominal, kategori, tanggal, dan keterangan. |
| Ringkasan otomatis | Saldo dan ringkasan bulanan dihitung dari data transaksi. |
| Analisis visual | Grafik donat, persentase kategori, dan insight pengeluaran membantu membaca pola pengeluaran. |
| Riwayat yang dapat ditelusuri | Pencarian dan filter mempermudah peninjauan transaksi. |
| Ekspor data | Catatan dapat diekspor ke CSV atau JSON. |
| Tema fleksibel | Tersedia pilihan mode terang dan gelap. |

## Privasi dan Batasan Produk

Privasi merupakan salah satu prinsip utama Catat.in.

- Data transaksi disimpan menggunakan database lokal Room.
- Preferensi aplikasi, termasuk saldo awal dan pengaturan tema, disimpan menggunakan DataStore.
- Aplikasi tidak membutuhkan akun, backend, atau sinkronisasi cloud.
- Aplikasi tidak meminta izin internet pada manifest.
- Aset visual yang digunakan disediakan secara lokal.
- Ekspor data dilakukan ke lokasi penyimpanan yang dipilih pengguna.

**Hal yang perlu diketahui:** karena data disimpan secara lokal, data tidak otomatis tersinkronisasi ke perangkat lain. Pengguna perlu menyimpan hasil ekspor secara mandiri jika ingin memiliki salinan cadangan.

### Di luar cakupan versi ini

Catat.in bukan aplikasi perbankan atau dompet digital. Versi ini tidak menyediakan:

- Integrasi rekening bank atau e-wallet.
- Sinkronisasi dan penyimpanan cloud.
- Transfer dana atau pembayaran digital.
- Login dan akun pengguna.
- Prediksi pengeluaran berbasis AI.
- Pemindaian struk otomatis (OCR).
- Rekomendasi investasi.

---

## Teknologi yang Digunakan

Catat.in dikembangkan sebagai aplikasi Android native dengan pendekatan modern Android development.

| Teknologi | Peran |
|---|---|
| **Kotlin** | Bahasa pemrograman utama. |
| **Jetpack Compose** | Membangun antarmuka pengguna secara deklaratif. |
| **Material 3** | Komponen dan sistem desain antarmuka. |
| **Room Database** | Menyimpan data transaksi dan kategori secara lokal. |
| **Jetpack DataStore** | Menyimpan preferensi aplikasi dan saldo awal. |
| **Kotlin Flow / StateFlow** | Mengalirkan perubahan data agar UI dapat diperbarui secara reaktif. |
| **MVVM** | Memisahkan tanggung jawab UI, ViewModel, dan data. |
| **Storage Access Framework** | Memungkinkan pengguna memilih lokasi file ekspor. |

### Gambaran Arsitektur

Aplikasi menggunakan pola **Model–View–ViewModel (MVVM)**. UI dibangun dengan Jetpack Compose, sedangkan ViewModel mengelola state dan logika presentasi. Repository dan komponen data menghubungkan aplikasi dengan penyimpanan lokal.

```text
┌──────────────────────────────────┐
│          UI Layer                 │
│       Jetpack Compose             │
└────────────────┬─────────────────┘
                 │ State / Event
┌────────────────▼─────────────────┐
│       Presentation Layer          │
│          ViewModel                │
│       StateFlow / Flow             │
└────────────────┬─────────────────┘
                 │
┌────────────────▼─────────────────┐
│           Data Layer               │
│           Repository               │
└────────────┬──────────────┬────────┘
             │              │
┌────────────▼──────┐ ┌─────▼────────────┐
│   Room Database   │ │  Jetpack         │
│ Transaksi/Kategori│ │  DataStore       │
└───────────────────┘ └──────────────────┘
```

### Struktur Data

- **Transaksi:** menyimpan jenis, nominal, kategori, tanggal, dan keterangan.
- **Kategori:** menyimpan nama, jenis, ikon, serta status kategori bawaan.
- **Preferensi:** menyimpan saldo awal, status onboarding, dan pilihan tema.

Nominal transaksi disimpan sebagai bilangan bulat rupiah (`Long`) untuk menghindari masalah pembulatan desimal pada nilai uang.

---

## Menjalankan Project

### Persyaratan

- Android Studio.
- Android SDK dengan minimum target perangkat Android 10 (API 29).
- Gradle sesuai konfigurasi project.
- Perangkat Android atau emulator untuk menjalankan aplikasi.

### Langkah menjalankan

1. Clone repository atau ekstrak source code project.
2. Buka folder project `Catatin` melalui Android Studio.
3. Tunggu proses Gradle Sync selesai.
4. Hubungkan perangkat Android atau jalankan emulator.
5. Jalankan konfigurasi aplikasi melalui tombol **Run**.

Untuk membuat build debug melalui terminal:

```bash
./gradlew :app:assembleDebug
```

Pada Windows:

```bash
gradlew.bat :app:assembleDebug
```

> **Catatan verifikasi:** pada saat dokumentasi ini disusun, build belum berhasil diverifikasi di lingkungan penyusunan karena distribusi Gradle 9.6.0 dan Android SDK tidak tersedia. Unit test serta instrumented test telah ditulis, tetapi belum dijalankan. Jalankan Gradle Sync, build, dan pengujian di lingkungan Android Studio sebelum menyatakan aplikasi siap rilis.

---

## Pengujian dan Validasi

Project menyediakan dokumentasi pengujian pada:

- [`docs/PENGUJIAN.md`](docs/PENGUJIAN.md) — skenario pengujian dan kriteria penerimaan.
- [`docs/VALIDASI_PENGGUNA.md`](docs/VALIDASI_PENGGUNA.md) — panduan validasi kebutuhan pengguna.
- [`docs/PRD_2.1.md`](docs/PRD_2.1.md) — product requirements document.

**Status riset pengguna:** wawancara pengguna yang disyaratkan dalam PRD belum dilakukan berdasarkan dokumentasi project. Karena itu, kebutuhan target pengguna dan daftar kategori bawaan masih perlu divalidasi melalui wawancara atau pengujian langsung dengan calon pengguna. Jangan menganggap asumsi desain sebagai hasil riset empiris.

---

## Rencana Pengembangan

Beberapa area yang dapat dikembangkan pada iterasi berikutnya:

- Melakukan usability testing bersama mahasiswa dan pekerja muda.
- Menyempurnakan kategori bawaan berdasarkan hasil riset pengguna.
- Menambahkan pengujian menyeluruh untuk alur transaksi, filter, kategori, dan ekspor.
- Memvalidasi pengalaman penggunaan pada berbagai ukuran layar dan versi Android.
- Menyempurnakan dokumentasi visual dengan screenshot aplikasi aktual.

Pengembangan lanjutan perlu mempertahankan fokus utama Catat.in: pencatatan keuangan pribadi yang sederhana, mudah dipahami, dan mengutamakan penyimpanan lokal.

---

## Tentang Project

**Catat.in** merupakan project aplikasi Android yang berfokus pada pencatatan dan pemantauan keuangan pribadi.

Project ini memperlihatkan penerapan beberapa konsep pengembangan aplikasi Android, seperti:

- Declarative UI dengan Jetpack Compose.
- Arsitektur MVVM.
- Penyimpanan lokal menggunakan Room dan DataStore.
- Reactive state menggunakan Kotlin Flow.
- CRUD transaksi dan kategori.
- Validasi input dan pengelolaan state UI.
- Ekspor file menggunakan Android Storage Access Framework.
- Implementasi tema terang dan gelap.

---

<p align="center">
  <strong>Catat.in — Mulai kenali kebiasaan finansialmu.</strong><br>
  <em>Catat hari ini, pahami keuanganmu esok hari.</em>
</p>
