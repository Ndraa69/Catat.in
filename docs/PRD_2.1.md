# Product Requirements Document (PRD): Catat.in

* **Versi Dokumen:** 2.1 (Unified Rancangan Sistem, UI/UX & Standar Offline-First)

* **Platform Target:** Android Native (Minimal Android 10 / API 29, Orientasi Potret)

* **Teknologi Utama:** Kotlin, Jetpack Compose (Material 3), Room Database, Jetpack DataStore

* **Mode Operasi:** 100% Offline-First (Tanpa Akses Internet)

* **Bahasa Antarmuka:** Bahasa Indonesia

## 1. Ringkasan Eksekutif & Batasan Ruang Lingkup

**Catat.in** adalah aplikasi Android *offline-first* untuk mencatat pemasukan, mencatat pengeluaran, mengelompokkan transaksi berdasarkan kategori, menelusuri riwayat, dan memantau ringkasan saldo pribadi secara mandiri. Seluruh data dan aset aplikasi disimpan serta diproses 100% secara lokal di perangkat pengguna.

### Batasan Ketat Produk (Out of Scope Versi 1.0)

Untuk menjaga fokus pengembangan dan menghindari kompleksitas di luar kebutuhan inti, fitur-fitur berikut **secara eksplisit tidak disertakan** dalam versi 1.0:

* **Bukan Layanan Keuangan/Perbankan:** Tidak mencakup integrasi rekening bank, mutasi otomatis, dompet elektronik (*e-wallet*), pembayaran digital (*QRIS/virtual account*), maupun transfer dana antar-pengguna.

* **Tanpa Backend & Jaringan:** Tidak memiliki sistem registrasi/login akun, penyimpanan *cloud*, maupun sinkronisasi data antar-perangkat.

* **Tanpa Analitik Cerdas/AI:** Tidak menyertakan fitur prediksi pengeluaran berbasis AI, pengenalan struk otomatis (OCR), maupun rekomendasi investasi.

* **Tanpa Sensor Perangkat:** Tidak menggunakan kamera, GPS, maupun NFC.

## 2. Latar Belakang, Permasalahan & Riset Pengguna

Pencatatan transaksi harian membantu individu menelusuri arus kas dan memahami komposisi pengeluaran, sedangkan catatan yang tidak teratur membuat pemeriksaan sisa uang sulit dilakukan.

### Masalah Utama yang Diselesaikan

* **Transaksi terlewat dicatat:** Proses pencatatan manual yang dianggap merepotkan membuat pengguna menunda pencatatan hingga lupa nominal maupun tujuannya.

* **Tidak ada pengelompokan kategori:** Transaksi tercampur sehingga pengeluaran per pos kebutuhan (seperti makanan atau transportasi) sulit ditinjau.

* **Perhitungan saldo manual:** Pengguna harus menjumlahkan ulang pemasukan dan pengeluaran secara berkala untuk mengetahui sisa uang berdasarkan catatan.

### Validasi Empiris Pengguna

Status temuan pada analisis awal masih berupa asumsi rancangan karena pengumpulan data lapangan belum dijalankan. Sebelum mengunci daftar kategori bawaan di dalam kode dan menyusun laporan akhir mata kuliah, pengembang wajib melakukan wawancara terstruktur menggunakan 6 pertanyaan riset yang telah disusun kepada **3–5 mahasiswa** sebagai bukti empiris kebutuhan pengguna.

## 3. Arsitektur Sistem, Penyimpanan Data & Standar Offline-First

Aplikasi menerapkan pola arsitektur **MVVM (Model–View–ViewModel)** dengan aliran data reaktif (`Kotlin Flow` dan `StateFlow`) agar setiap perubahan data langsung memperbarui ringkasan saldo dan daftar riwayat di layar. Penyimpanan lokal dibagi menjadi tiga komponen yang saling terintegrasi:

### A. Jetpack DataStore (Preferensi Aplikasi)

Digunakan untuk menyimpan konfigurasi ringan yang muncul pada layar *Onboarding* dan *Pengaturan*:

* `saldoAwal: Long` (default `0L`, satuan rupiah)

* `sudahOnboarding: Boolean` (default `false`, menentukan apakah layar *onboarding* ditampilkan saat aplikasi dibuka)

### B. Room Database — Tabel `kategori`

Menyimpan daftar kategori pemasukan dan pengeluaran agar dapat dikelola pada layar *Kelola Kategori*:

| Kolom | Tipe Data | Keterangan & Batasan |
| ----- | ----- | ----- |
| `id` | `Long` | Primary Key (`autoGenerate = true`) |
| `nama` | `String` | Nama kategori (wajib diisi, tidak boleh kosong) |
| `jenis` | `String` | `"PEMASUKAN"` atau `"PENGELUARAN"` |
| `ikon` | `String` | Identifier ikon kategori lokal untuk tampilan UI |
| `isBawaan` | `Boolean` | `true` untuk kategori bawaan sistem, `false` untuk kategori kustom |

### C. Room Database — Tabel `transaksi`

Menyimpan seluruh catatan transaksi harian dan terhubung ke tabel `kategori` menggunakan *Foreign Key*:

| Kolom | Tipe Data | Keterangan & Batasan |
| ----- | ----- | ----- |
| `id` | `Long` | Primary Key (`autoGenerate = true`) |
| `jenis` | `String` | `"PEMASUKAN"` atau `"PENGELUARAN"` |
| `nominal` | `Long` | Bilangan bulat dalam satuan rupiah (`> 0`), mencegah galat pembulatan desimal |
| `kategoriId` | `Long` | Foreign Key merujuk ke `kategori.id` agar perubahan nama kategori otomatis memperbarui riwayat lama |
| `tanggal` | `Long` | Waktu transaksi dalam *epoch milliseconds* untuk pengurutan dan filter periode yang akurat |
| `keterangan` | `String?` | Catatan tambahan bersifat opsional |

### D. Aturan Integritas & Perlindungan Data

* **Proteksi Kategori Bawaan:** Kategori dengan `isBawaan = true` (termasuk kategori cadangan `"Lainnya"`) terkunci dan tidak dapat dihapus oleh pengguna.

* **Migrasi Transaksi Saat Hapus Kategori Kustom:** Ketika pengguna menghapus kategori kustom yang masih terikat pada transaksi lama, sistem menjalankan `@Transaction` di DAO untuk memindahkan seluruh `kategoriId` transaksi terkait ke kategori bawaan `"Lainnya"` (sesuai jenis transaksinya) sebelum menghapus baris kategori tersebut.

### E. Standar Teknis Operasi 100% Offline-First

Untuk menjamin aplikasi berjalan penuh tanpa jaringan seluler maupun Wi-Fi (termasuk dalam mode pesawat), implementasi wajib memenuhi empat aturan teknis berikut:

* **Tanpa Izin Internet di `AndroidManifest.xml`:** Pastikan tidak ada deklarasi `<uses-permission android:name="android.permission.INTERNET" />` di dalam manifest aplikasi. Selain mencegah fitur berbasis jaringan masuk secara tidak sengaja, ketiadaan izin ini menjadi bukti teknis saat demo kuliah bahwa aplikasi murni lokal dan menjaga privasi data pengguna.

* **Penyematan Seluruh Aset Visual Secara Lokal:** Dilarang memuat ikon, ilustrasi, atau *font* dari URL internet. Seluruh elemen visual wajib menggunakan pustaka ikon bawaan Compose (`androidx.compose.material:material-icons-extended`) atau file vektor SVG/XML yang disimpan langsung di direktori `res/drawable`, serta berkas *font* lokal di direktori `res/font`.

* **Penggunaan Sistem Waktu dan Format Lokal Perangkat:** Tanggal transaksi diambil otomatis dari jam sistem perangkat melalui `System.currentTimeMillis()` atau `java.time.LocalDate`. Pemformatan angka mata uang rupiah menggunakan `NumberFormat` bawaan Java/Kotlin dengan konfigurasi `Locale("id", "ID")`.

* **Penyimpanan File Backup Langsung ke Memori Internal:** Fitur ekspor data cadangan ke format CSV atau JSON pada menu *Pengaturan* wajib menggunakan *Storage Access Framework* (`ActivityResultContracts.CreateDocument`) sehingga pengguna dapat menyimpan file cadangan langsung ke folder *Downloads* atau penyimpanan internal perangkat tanpa memerlukan koneksi jaringan.

## 4. Spesifikasi Fungsional & Aturan Bisnis

### FR-01: Onboarding & Inisialisasi Saldo Awal

* Menampilkan layar pengenalan aplikasi dan input **Saldo Awal** satu kali saat pertama kali dipasang (`sudahOnboarding == false`).

* Pengguna dapat memasukkan nominal saldo awal atau memilih opsi lewati (otomatis menyimpan nilai `Rp 0`), lalu diarahkan ke *Dashboard*.

### FR-02: Dashboard & Ringkasan Keuangan

* **Kartu Saldo Utama:** Menampilkan **Total Saldo Akumulasi** yang diformat menggunakan `NumberFormat` (`Locale("id", "ID")`) dengan rumus:

$$
\text{Total Saldo} = \text{Saldo Awal} + \sum \text{Pemasukan} - \sum \text{Pengeluaran}
$$

Dilengkapi keterangan bahwa angka tersebut merupakan saldo berdasarkan catatan lokal, bukan saldo rekening bank.

* **Kartu Arus Kas Bulan Berjalan:** Menampilkan ringkasan **Pemasukan Bulan Ini** dan **Pengeluaran Bulan Ini** secara terpisah agar pengguna tetap mudah memantau kondisi keuangan bulanan meski catatan sudah menumpuk selama beberapa bulan.

* **Daftar Transaksi Terbaru & Empty State:** Menampilkan maksimal 4 transaksi terakhir. Jika database transaksi masih kosong, komponen *Empty State* otomatis menggantikan daftar tersebut lengkap dengan tombol ajakan mencatat transaksi pertama.

* **Akses Cepat:** Menyediakan *Floating Action Button* (`+`) di sudut kanan bawah untuk membuka form tambah transaksi.

### FR-03: Form Tambah & Edit Transaksi Terpadu

* **Penyatuan Komponen UI:** Layar *Tambah Transaksi* dan *Edit Transaksi* menggunakan satu komponen Jetpack Compose yang identik (`TransaksiFormScreen(transaksiId: Long?)`) agar tata letak konsisten. Bagian atas menggunakan pemilih jenis transaksi (*segmented toggle* Pengeluaran/Pemasukan), diikuti 4 kolom input terstruktur.

* **Interaksi Input Nominal:** Kolom hanya menerima angka bulat dan menerapkan pemisah titik ribuan otomatis melalui `VisualTransformation` (contoh: ketik `25000` tampil sebagai `25.000`). Nilai wajib lebih besar dari `0`.

* **Sinkronisasi Pilihan Kategori:** Daftar *chip* atau *dropdown* kategori otomatis menyesuaikan jenis transaksi yang sedang aktif (Pengeluaran atau Pemasukan).

* **Interaksi Input Tanggal:** Kolom tanggal otomatis terisi tanggal hari ini dari jam sistem perangkat (`System.currentTimeMillis()` / `java.time.LocalDate`) secara *default* dan dikunci agar hanya dapat diubah melalui komponen material `DatePicker` (mencegah ketik manual yang salah format).

* **Validasi Real-time:** Jika nominal $\le 0$ atau kategori belum terpilih, sistem menampilkan pesan kesalahan berwarna merah di bawah kolom terkait dan menonaktifkan tombol Simpan.

### FR-04: Riwayat Transaksi, Pencarian & Filter Periode

* Menampilkan seluruh riwayat transaksi yang dikelompokkan berdasarkan tanggal (*grouped list*).

* Mendukung pencarian kata kunci (*search bar*) berdasarkan keterangan atau nama kategori, filter jenis transaksi (`Semua`, `Pemasukan`, `Pengeluaran`), filter kategori, serta **filter periode bulan dan tahun**.

### FR-05: Detail & Penghapusan Transaksi

* Mengetuk salah satu item pada *Dashboard* atau *Riwayat* membuka layar *Detail Transaksi* yang menampilkan nominal, jenis, kategori, tanggal, dan keterangan secara lengkap.

* Menyediakan tombol **Ubah** (membuka `TransaksiFormScreen` dengan data transaksi terisi) dan tombol **Hapus**.

* Menekan tombol **Hapus** memunculkan dialog konfirmasi (`AlertDialog`) sebelum data dihapus permanen dan ringkasan saldo dihitung ulang.

### FR-06: Manajemen Kategori

* Menyediakan tab pemisah antara daftar kategori **Pengeluaran** dan **Pemasukan**, masing-masing menampilkan total akumulasi transaksi pada kategori tersebut.

* Penambahan kategori kustom dipusatkan melalui satu tombol aksi (`+ Tambah`) yang membuka dialog input nama kategori, menghindari duplikasi tombol pada satu layar.

* Kategori kustom dapat diubah namanya atau dihapus (dengan aturan migrasi ke `"Lainnya"`), sedangkan kategori bawaan ditandai label `Bawaan` dan tidak dapat dihapus.

### FR-07: Pengaturan & Ekspor Cadangan Data Lokal

* Menyediakan menu untuk mengubah nilai **Saldo Awal** kapan saja melalui dialog.

* Menyediakan menu **Ekspor Data Transaksi** ke file `.csv` atau `.json` langsung ke penyimpanan internal perangkat (folder *Downloads*) menggunakan *Storage Access Framework* (`ActivityResultContracts.CreateDocument`) tanpa koneksi internet.

* Menampilkan informasi versi aplikasi dan keterangan penyimpanan lokal perangkat.

## 5. Pemetaan Navigasi & Rencana Penyempurnaan UI/UX

### Pemetaan 10 Kerangka Desain ke Komponen Layar Compose

| Layar Desain | Komponen Jetpack Compose | Mekanisme Navigasi & State |
| ----- | ----- | ----- |
| `01-onboarding-saldo-awal` | `OnboardingScreen` | Rute awal jika `sudahOnboarding == false` |
| `02-dashboard` & `09-empty-state` | `DashboardScreen` | Tab 1 (Beranda); merender `EmptyStateView` saat `list.isEmpty()` |
| `03-tambah-transaksi` & `06-edit-transaksi` | `TransaksiFormScreen` | Satu layar terpadu; membedakan mode via `transaksiId` |
| `04-riwayat-filter` | `RiwayatScreen` | Tab 2 (Riwayat) dengan *search bar*, *filter chip*, & pemilih bulan |
| `05-detail-transaksi` & `10-konfirmasi-hapus` | `DetailTransaksiScreen` | Rute detail dengan komponen `AlertDialog` konfirmasi hapus |
| `07-kelola-kategori` | `KategoriScreen` | Tab 3 (Kategori) dengan tab Pengeluaran/Pemasukan & dialog tambah |
| `08-pengaturan` | `PengaturanScreen` | Tab 4 (Pengaturan) untuk ubah saldo awal & ekspor CSV/JSON lokal |

### Standar Visual & Tindak Lanjut Prototipe Hi-Fi

* **Palet Warna & Tipografi:** Menggunakan warna aksen utama hijau emerald (`#16A34A`) untuk identitas utama dan pemasukan, merah semantik (`#DC2626`) untuk pengeluaran dan pesan error validasi, latar belakang abu-abu terang (`#F5F7F6`), serta kartu putih dengan sudut membulat (`12.dp`–`16.dp`).

* **Pembuatan Mockup High-Fidelity:** Karena 10 aset SVG saat ini masih berupa kerangka blok warna (*low-fidelity*), minimal dua layar inti (**Dashboard** dan **Form Transaksi**) perlu dilengkapi teks label nyata, ikon kategori lokal, serta simulasi status error merah sebelum proses penulisan kode UI dimulai untuk memastikan proporsi jarak antar-elemen akurat.

## 6. Kriteria Penerimaan (Acceptance Criteria)

| ID Uji | Skenario Pengujian | Hasil yang Diharapkan |
| ----- | ----- | ----- |
| **AC-01** | Pengguna baru membuka aplikasi pertama kali | Layar *Onboarding* muncul; setelah mengisi atau melewati saldo awal, aplikasi masuk ke *Dashboard* dan tidak menampilkan *Onboarding* lagi pada pembukaan berikutnya. |
| **AC-02** | Pengguna memasukkan nominal `0` atau mengosongkan kategori | Sistem menampilkan pesan kesalahan merah pada kolom terkait dan tombol Simpan tetap nonaktif. |
| **AC-03** | Pengguna menyimpan transaksi pemasukan/pengeluaran valid | Data tersimpan di Room, *Dashboard* langsung memperbarui Total Saldo Akumulasi dan ringkasan bulan berjalan dalam format rupiah lokal (`Locale("id", "ID")`) tanpa *restart* aplikasi. |
| **AC-04** | Pengguna membuka mode Ubah Transaksi | Tampilan form identik dengan form Tambah Transaksi dengan data lama terisi otomatis, dan perubahan data langsung menghitung ulang saldo. |
| **AC-05** | Pengguna menghapus kategori kustom yang memiliki transaksi | Kategori kustom terhapus dan seluruh transaksi yang sebelumnya memakai kategori tersebut otomatis berpindah ke kategori bawaan `"Lainnya"`. |
| **AC-06** | Pengguna memfilter riwayat berdasarkan bulan tertentu | Daftar riwayat hanya menampilkan transaksi pada bulan dan tahun yang dipilih. |
| **AC-07** | Pengguna menekan tombol Ekspor Data di Pengaturan | Pemilih file sistem (`ActivityResultContracts.CreateDocument`) terbuka dan menghasilkan file `.csv` atau `.json` di memori internal perangkat tanpa memerlukan internet. |
| **AC-08** | Aplikasi dijalankan dalam Mode Pesawat (*Airplane Mode*) & inspeksi `AndroidManifest.xml` | Seluruh fitur inti, ikon, *font*, pencatatan waktu lokal, dan ekspor data berfungsi 100% normal tanpa jaringan, serta tidak terdapat izin `android.permission.INTERNET` pada manifest. |
