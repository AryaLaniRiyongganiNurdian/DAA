<p align="center">
  <img width="360" height="339" alt="pngwing com" src="https://github.com/user-attachments/assets/124c3323-5f17-43e6-b871-f986033feba4">
</p>

# Kita Hadir

Kita Hadir adalah aplikasi presensi RFID (pembaca ESP32, servlet Java di Tomcat, MySQL) dari mata kuliah PBO dan Basis Data. Pada mata kuliah Desain dan Analisis Algoritma, aplikasi ini menjadi kasus nyata. Pengolahan data presensi di memori (pencarian, pengurutan, penggabungan, pengecekan duplikat) dibandingkan antarkandidat algoritma, lalu algoritma terbaik dipasang di aplikasi.

Urutan dokumen: layanan aplikasi, masalah dan algoritma kandidat, algoritma terpilih beserta bukti benchmark, lalu cara menjalankan.

## Isi repositori

| Folder | Isi |
| --- | --- |
| [PresensiRFID](PresensiRFID) | Aplikasi web Kita Hadir. Algoritma terpilih ada di `src/main/java/com/PresensiRFID/util`. |
| [BenchmarkDAA](BenchmarkDAA) | Program benchmark yang membandingkan algoritma kandidat. |
| [hasil_benchmark](hasil_benchmark) | [RINGKASAN.md](hasil_benchmark/RINGKASAN.md) (menu 1 sampai 12), [RINGKASAN_TAMBAHAN.md](hasil_benchmark/RINGKASAN_TAMBAHAN.md) (menu 13 sampai 16), dan keluaran asli di `mentah/`. |
| [DataBase](DataBase) | Skema MySQL dan skrip data uji. |

## 1. Layanan aplikasi

| Layanan | Fungsi | Masalah komputasional | Kode |
| --- | --- | --- | --- |
| Login dosen | Dosen masuk dengan email dan kata sandi (hash SHA-256). | Mencari satu dosen berdasarkan email. Data dosen diurutkan saat dimuat. | M1, M3 |
| Tap RFID | ESP32 mengirim UID dan ID ruangan. Tap pertama mencatat masuk, tap berikutnya di ruangan yang sama mencatat keluar, tap di ruangan lain ditolak selama kunjungan masih aktif. | Mencari pemilik UID dan posisi kunjungan aktif, lalu menyisip atau menghapus baris pada indeks terurut. ID log berikutnya dari ID terbesar. | M1, M6, M7, M9 |
| Input manual masuk dan keluar | Dosen mengisi NIM, ruangan, dan UID opsional untuk mencatat masuk atau keluar. | Mencari NIM, memeriksa UID yang dipakai mahasiswa lain, lalu menyisip atau menghapus baris terurut. | M1, M5, M6, M7 |
| Tautkan kartu | UID tap terbaru (paling lama 60 detik) ditautkan ke NIM. | Mencari NIM, memastikan UID belum dipakai, lalu mengganti baris di setiap salinan terurut. | M1, M5, M6, M7 |
| Dashboard dan daftar aktif | Menampilkan penghuni tiap ruangan lengkap dengan nama dan kelas. Daftar dapat dicari dan diurutkan di browser. | Mencocokkan setiap penghuni dengan data mahasiswa (join). | M4 |
| Tabel riwayat, mahasiswa, dan dosen | Pencarian awalan teks, pencarian ID log persis, pengurutan menurut kolom, dan halaman 20 baris. | Mencari kunci, mencari awalan, mengurutkan, dan menggabungkan log dengan nama mahasiswa dan ruangan. | M1, M2, M3, M4 |
| Impor CSV | Memasukkan banyak mahasiswa dari berkas `NIM,Nama,Kelas,UID`. | Mendeteksi NIM dan UID berulang dalam berkas, lalu menggabungkan banyak baris baru ke data terurut. | M1, M5, M8 |
| Ekspor CSV | Mengunduh peserta aktif satu ruangan dalam urutan NIM. | Mencocokkan peserta dengan identitas dari indeks yang sudah terurut. | M4 |
| Pembersih otomatis | Setiap 10 menit, kunjungan yang lebih dari 12 jam ditutup dan dipindahkan ke riwayat. | Menemukan semua kunjungan yang melewati batas waktu pada indeks terurut. | M11, M7 |

Layanan status dan catatan server (`GET /api/status`, `GET /api/catatan`) hanya membaca penghitung dan berkas teks, sehingga tidak memakai algoritma yang dibandingkan.

## 2. Masalah dan algoritma kandidat

Nomor M mengikuti komentar di kode sumber. Tidak ada masalah bernomor M10.

| Kode | Masalah | Kandidat yang dibandingkan | Menu benchmark |
| --- | --- | --- | --- |
| M1 | Cari satu kunci (NIM, UID, email) | Sequential Search, Binary Search iteratif, Binary Search rekursif | 4 |
| M2 | Cari semua data berawalan tertentu | Sequential Search, Naive String Matching, Binary Search + perluas (iteratif dan rekursif), dua Binary Search | 7 |
| M3 | Urutkan data | Bubble Sort, Selection Sort, Insertion Sort, Merge Sort, Quick Sort | 3 |
| M4 | Cocokkan log atau kunjungan dengan identitas (join) | Exhaustive Search, Sequential Search per baris, Merge Sort + dua penunjuk, Merge Sort + Binary Search per baris | 8 |
| M5 | Cek duplikat | Satu kunci: kandidat M1. Batch: tiap pasangan, empat algoritma urut + cek tetangga, Binary Search + sisip terurut | 9 |
| M6 | Sisip satu baris ke array terurut | Cari linear + geser, Binary Search + geser, tambah di akhir lalu urut ulang (Merge Sort atau Quick Sort) | 10 |
| M7 | Hapus satu baris dari array terurut | Sequential Search + geser, Binary Search + geser | 10 |
| M8 | Gabungkan banyak data baru ke data terurut | Tambah semua lalu urut ulang, sisip satu per satu (linear atau Binary Search), urutkan data baru lalu gabung dua daftar terurut | 11, 14 |
| M9 | Cari ID terbesar | MinMaks Brute Force, MinMaks Divide and Conquer, Maximum Element Search | 5 |
| M11 | Temukan kunjungan yang melewati batas waktu | Sequential Search, MinMaks lalu pindai, Binary Search batas pada data terurut | 12 |

### Cara kerja kandidat

| Algoritma | Paradigma | Cara kerja singkat | Waktu | Ruang |
| --- | --- | --- | --- | --- |
| Sequential Search | Brute Force | Memeriksa elemen satu per satu dari awal sampai ketemu. | O(n) | O(1) |
| Binary Search iteratif | Decrease and Conquer | Pada array terurut, bandingkan dengan elemen tengah, buang separuh yang tidak mungkin, ulangi dengan loop. | O(log n) | O(1) |
| Binary Search rekursif | Decrease and Conquer | Sama dengan iteratif, tetapi memakai pemanggilan rekursif. | O(log n) | O(log n) |
| Binary Search + perluas | Decrease and Conquer | Temukan satu kecocokan, lalu melebar ke kiri dan kanan untuk mengumpulkan k kecocokan. | O(log n + k) | O(k) |
| Dua Binary Search | Decrease and Conquer | Satu pencarian untuk batas bawah dan satu untuk batas atas. Semua elemen di antaranya cocok. | O(log n) untuk batas, O(k) untuk menyalin | O(k) |
| Naive String Matching | Brute Force | Setiap elemen dicoba pada tiap posisi geser pola, dibandingkan karakter demi karakter. | O(n·L·p) | O(1) |
| Exhaustive Search | Brute Force | Mencoba semua pasangan data. | O(n²) atau O(n·m) untuk join | O(1) |
| Bubble Sort | Brute Force | Menukar pasangan bertetangga berulang kali sampai terurut. | O(n²) | O(1) |
| Selection Sort | Brute Force | Memilih elemen terkecil lalu menaruhnya di posisi berikutnya. | O(n²) | O(1) |
| Insertion Sort | Decrease and Conquer | Menyisipkan tiap elemen ke bagian yang sudah terurut. | O(n²), terbaik O(n) | O(1) |
| Merge Sort | Divide and Conquer | Bagi dua, urutkan tiap bagian, lalu gabungkan. Stabil. | O(n log n) di semua kasus | O(n) |
| Quick Sort | Divide and Conquer | Pilih pivot, partisi, urutkan kedua sisi. Tidak stabil. | O(n log n) rata-rata, O(n²) terburuk | O(log n) |
| MinMaks Brute Force | Brute Force | Membandingkan setiap elemen dengan min dan maks sementara (2n-2 perbandingan). | O(n) | O(1) |
| MinMaks Divide and Conquer | Divide and Conquer | Bagi dua, cari min dan maks tiap bagian, gabungkan (3n/2-2 perbandingan). | O(n) | O(log n) |
| Maximum Element Search | Brute Force | Satu lintasan untuk maks saja (n-1 perbandingan). | O(n) | O(1) |
| Gabung dua daftar terurut | Divide and Conquer (tahap gabung) | Dua penunjuk menyalin elemen terkecil secara bergantian. | O(n + m) | O(n + m) |
| Cari posisi + geser | Kombinasi | Cari posisi (linear O(n) atau Binary Search O(log n)), lalu geser elemen O(n). | O(n) per operasi | O(n), karena aplikasi membuat array baru |

## 3. Algoritma terpilih

Ukuran data N = 1.000.000 dan dua eksekusi, ditulis sebagai eksekusi 1 / eksekusi 2. Sumber lengkap ada di [RINGKASAN.md](hasil_benchmark/RINGKASAN.md) dan [RINGKASAN_TAMBAHAN.md](hasil_benchmark/RINGKASAN_TAMBAHAN.md).

| Kode | Algoritma terpilih | Waktu / ruang | Bukti benchmark | Alasan |
| --- | --- | --- | --- | --- |
| M1 | Binary Search iteratif | O(log n) / O(1) | 0,0001 / 0,0001 ms. Sequential Search 9,08 / 9,20 ms. | Data sudah terurut dan dicari pada setiap tap. Iteratif secepat rekursif tanpa tumpukan rekursi. |
| M2 | Dua Binary Search | O(log n + k) / O(k) | 0,0002 / 0,0001 ms. Sequential Search 19,9 / 11,7 ms. Naive String Matching 61,6 / 34,2 ms. | Biaya penentuan batas tidak bergantung pada jumlah kecocokan. |
| M3 | Merge Sort | O(n log n) / O(n) | Merge Sort 482,9 / 541,2 ms. Quick Sort 450,3 / 421,8 ms, lebih cepat 7 sampai 22%. Pada N = 10.000 Bubble Sort 520,6 ms, Insertion Sort 93,3 ms, Merge Sort 1,9 ms. | Merge Sort stabil dan kasus terburuknya terjamin O(n log n). Selisih dengan Quick Sort relatif kecil. |
| M4 | Merge Sort + Binary Search per baris | O(m log m + n log m) / O(m) | 984,1 / 898,8 ms. Merge Sort + dua penunjuk 883,2 / 823,6 ms (sekitar 10% lebih cepat). Exhaustive dan Sequential per baris estimasi lebih dari satu jam. | Indeks mahasiswa terurut sudah ada di memori dan dipakai ulang, sehingga log tidak perlu diurutkan lagi. Memori tambahan 9 MB dibandingkan 17 sampai 18 MB (estimasi). |
| M5 | Satu kunci: Binary Search. Batch: Merge Sort + cek tetangga | Batch O(n log n) / O(n) | Merge Sort 409,4 / 398,4 ms. Quick Sort 435,1 / 401,3 ms. Kandidat kuadratik estimasi di atas 100.000 ms. | Setelah diurutkan, kunci yang sama bersebelahan sehingga cukup satu pindaian O(n). |
| M6 | Binary Search + geser | O(n) / O(n) | 19,6 / 20,1 ms untuk 10 sisip. Cari linear + geser 121,1 / 131,2 ms. Tambah + Merge Sort ulang 1.741 / 2.121 ms. | Posisi ditemukan dalam O(log n), tidak perlu mengurutkan ulang seluruh data. |
| M7 | Binary Search + geser | O(n) / O(n) | 11,5 / 11,3 ms untuk 10 hapus. Sequential Search + geser 136,0 / 108,0 ms. | Kunci ditemukan dalam O(log n), lalu hanya digeser. |
| M8 | Merge Sort data baru + gabung dua daftar terurut | O(m log m + n + m) / O(n + m) | 1.000 data baru: 48,6 / 52,0 ms. Sisip satu per satu dengan Binary Search 68,9 / 926,9 ms. Insertion Sort 14.652 / 15.275 ms. | Menyalin dan menggeser array cukup sekali. Menu 14 menunjukkan jalur batch menang pada semua ukuran mulai 500 perubahan, sehingga `AMBANG_BATCH` bernilai 500. |
| M9 | Maximum Element Search | O(n) / O(1) | 14,3 / 9,9 ms. MinMaks Divide and Conquer 33,8 / 25,5 ms. MinMaks Brute Force 28,3 / 14,9 ms. | Hanya nilai maksimum yang dibutuhkan, dihitung sekali saat log dimuat. |
| M11 | Satu Binary Search batas | O(log n) lalu O(k) / O(k) | 0,0001 ms. Sequential Search 27,8 sampai 36,9 ms. MinMaks lalu pindai 41,6 sampai 91,3 ms. | Indeks waktu masuk sudah terurut, sehingga hanya batas yang dicari. Daftar k kunjungan dibentuk dalam O(k). |

## 4. Catatan pengukuran

- **Lingkungan.** AMD Ryzen 5 5600, RAM 16 GB, Windows 10, Java 21 (GraalVM, target kompilasi Java 17), MySQL 8.0.30. Data uji berisi 1.000.011 mahasiswa, 1.000.001 dosen, dan 2.000.004 log presensi.
- **Ukuran dan skenario.** N = 10.000, 100.000, dan 1.000.000, dua eksekusi per ukuran. Pencarian diuji pada skenario best, average, dan worst.
- **Ketepatan.** Setiap algoritma dibandingkan dengan hasil acuan (kolom Validasi MATCH atau VALID di berkas hasil).
- **Estimasi.** Angka bertanda "(estimasi)" untuk kandidat kuadratik pada N = 1 juta diekstrapolasi dari sampel 10.000 dan tidak dipakai untuk menentukan pemenang.
- **Anomali JIT.** Pada M8, sisip satu per satu dengan Binary Search tercatat 68,9 ms di eksekusi 1 dan 926,9 ms di eksekusi 2 pada data yang sama. Karena itu kedua angka ditampilkan.
- **Memori.** Kolom memori tambahan adalah selisih memori terpakai dan dipengaruhi Garbage Collector, jadi hanya perkiraan.
- **Algoritma di browser.** Daftar aktif memakai Merge Sort, Binary Search, dan Sequential Search di `index.html`. Pengukurannya ada di menu 13 pada [RINGKASAN_TAMBAHAN.md](hasil_benchmark/RINGKASAN_TAMBAHAN.md).

## 5. Letak algoritma di kode

| Algoritma | Berkas |
| --- | --- |
| Binary Search iteratif, dua Binary Search, Binary Search batas | [Searching.java](PresensiRFID/src/main/java/com/PresensiRFID/util/Searching.java) |
| Merge Sort | [Sorting.java](PresensiRFID/src/main/java/com/PresensiRFID/util/Sorting.java) |
| Sisip, hapus, dan gabung pada array terurut | [Koleksi.java](PresensiRFID/src/main/java/com/PresensiRFID/util/Koleksi.java) |
| Cache terurut, join log, ID terbesar, ambang batch | [DataMemori.java](PresensiRFID/src/main/java/com/PresensiRFID/util/DataMemori.java) |
| Indeks kunjungan aktif dan pencarian kedaluwarsa | [Penyimpanan.java](PresensiRFID/src/main/java/com/PresensiRFID/util/Penyimpanan.java) |
| Cek duplikat impor CSV | [BerkasServlet.java](PresensiRFID/src/main/java/com/PresensiRFID/controller/BerkasServlet.java) |
| Kandidat pembanding dan pengukuran | [BenchmarkDAA](BenchmarkDAA/app/src/main/java/BenchmarkDAA) |

## 6. Cara menjalankan

**Database.** Jalankan MySQL lokal, lalu `mysql --host=127.0.0.1 --user=root --execute="source DataBase/Query.sql"` (tambahkan `-p` jika memakai kata sandi). Perintah ini membuat ulang enam tabel di `db_absensi`. Buat akun dosen dengan `python DataBase/buat_akun_dosen.py`. Untuk data uji, jalankan `python DataBase/generate_seed.py 100 10 "folder-seed"` lalu `python DataBase/generate_log.py "folder-seed/seed_mahasiswa.sql" "folder-seed" 200`, kemudian impor dengan `DataBase/impor.bat`.

**Aplikasi.** Gunakan JDK 21. Dari folder `PresensiRFID`:

```powershell
.\gradlew.bat build
```

Hasilnya `build/libs/PresensiRFID.war`, dipasang di Tomcat 11 dengan context path `/PresensiRFID`. Atur `KITAHADIR_DB_URL`, `KITAHADIR_DB_USER`, dan `KITAHADIR_DB_PASSWORD` jika MySQL tidak berada di `localhost:3306/db_absensi`. Endpoint tap (`/proses_rfid`) menolak permintaan tanpa header `X-Reader-Token` yang sama dengan `KITAHADIR_READER_TOKEN`.

**Benchmark.** Dari folder `BenchmarkDAA`:

```powershell
.\gradlew.bat --console=plain :app:installDist
.\app\build\install\app\bin\app.bat
```

Pilih menu 1 sampai 16. Konfigurasi koneksi MySQL ada di [Konfigurasi.java](BenchmarkDAA/app/src/main/java/BenchmarkDAA/Konfigurasi.java). Matriks lengkap (N = 10.000 sampai 1.000.000) dijalankan dengan `.\jalankan-tambahan.ps1`. Rincian ada di [BenchmarkDAA/README.md](BenchmarkDAA/README.md).
