# Hasil benchmark DAA

## Lingkungan

- Mulai uji asap 2026-12-06 03:26:29 +07:00
- Mulai matriks 2026-12-06 03:30:17 +07:00
- Selesai 2026-12-06 03:53:57 +07:00
- Proyek menargetkan Java 17. JVM yang digunakan tercatat di bawah.
- Gradle 9.9.2, tugas :app:installDist, MySQL Connector/J 8.4.0.
- Heap JVM -Xmx4g. Jika ada percobaan ulang dengan -Xmx8g, nama berkas dan log mencatatnya.

````text
Zona waktu pencatatan = Asia/Bangkok (UTC+07:00)
Java (java -version)
java version "21.0.12" 2026-07-21 LTS
Java(TM) SE Runtime Environment Oracle GraalVM 21.0.12+7.1 (build 21.0.12+7-LTS-jvmci-23.1-b96)
Java HotSpot(TM) 64-Bit Server VM Oracle GraalVM 21.0.12+7.1 (build 21.0.12+7-LTS-jvmci-23.1-b96, mixed mode, sharing)
CPU = AMD Ryzen 5 5600 6-Core Processor              
Prosesor logis = 12
OS = Windows 10 Pro 22H2, build 19045.7058, AMD64
Core fisik = 6 (model CPU)
RAM fisik terpasang (KiB) = 16777216
SELECT VERSION() = 8.0.30
SELECT COUNT(*) FROM mahasiswa = 1000011
SELECT COUNT(*) FROM dosen = 1000001
SELECT COUNT(*) FROM log_presensi = 2000004
````

## Matriks yang dijalankan

Uji asap N = 1.000 menghasilkan 9 eksekusi berhasil dan 0 gagal. Berkas uji asap diawali nama asap_ di mentah/.
Pemeriksaan awal skrip keliru menandai status uji asap. Verifikasi ulang membaca berkas asli dan memastikan kesembilan menu menghasilkan tabel. Keluaran asli dipertahankan.

| Sumber | Menu | N permintaan | N eksekusi 2 | Eksekusi 1 | Eksekusi 2 | Berkas mentah |
|---|---|---:|---|---|---|---|
| mahasiswa.nim | 3 Sorting | 10.000 | 10.000 | berhasil | berhasil | [mahasiswa_nim_menu-03_N-10000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-03_N-10000_eksekusi-1.txt), [mahasiswa_nim_menu-03_N-10000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-03_N-10000_eksekusi-2.txt) |
| mahasiswa.nim | 4 Searching | 10.000 | 10.000 | berhasil | berhasil | [mahasiswa_nim_menu-04_N-10000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-04_N-10000_eksekusi-1.txt), [mahasiswa_nim_menu-04_N-10000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-04_N-10000_eksekusi-2.txt) |
| mahasiswa.nim | 5 MinMaks | 10.000 | 10.000 | berhasil | berhasil | [mahasiswa_nim_menu-05_N-10000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-05_N-10000_eksekusi-1.txt), [mahasiswa_nim_menu-05_N-10000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-05_N-10000_eksekusi-2.txt) |
| mahasiswa.nim | 7 Pencarian awalan | 10.000 | 10.000 | berhasil | berhasil | [mahasiswa_nim_menu-07_N-10000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-07_N-10000_eksekusi-1.txt), [mahasiswa_nim_menu-07_N-10000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-07_N-10000_eksekusi-2.txt) |
| mahasiswa.nim | 9 Deteksi duplikat | 10.000 | 10.000 | berhasil | berhasil | [mahasiswa_nim_menu-09_N-10000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-09_N-10000_eksekusi-1.txt), [mahasiswa_nim_menu-09_N-10000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-09_N-10000_eksekusi-2.txt) |
| mahasiswa.nim | 10 Sisip dan hapus | 10.000 | 10.000 | berhasil | berhasil | [mahasiswa_nim_menu-10_N-10000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-10_N-10000_eksekusi-1.txt), [mahasiswa_nim_menu-10_N-10000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-10_N-10000_eksekusi-2.txt) |
| mahasiswa.nim | 11 Gabung data baru | 10.000 | 10.000 | berhasil | berhasil | [mahasiswa_nim_menu-11_N-10000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-11_N-10000_eksekusi-1.txt), [mahasiswa_nim_menu-11_N-10000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-11_N-10000_eksekusi-2.txt) |
| log_presensi.waktu_masuk | 3 Sorting | 10.000 | 10.000 | berhasil | berhasil | [log_presensi_waktu_masuk_menu-03_N-10000_eksekusi-1.txt](mentah/log_presensi_waktu_masuk_menu-03_N-10000_eksekusi-1.txt), [log_presensi_waktu_masuk_menu-03_N-10000_eksekusi-2.txt](mentah/log_presensi_waktu_masuk_menu-03_N-10000_eksekusi-2.txt) |
| log_presensi.nim | 9 Deteksi duplikat | 10.000 | 10.000 | berhasil | berhasil | [log_presensi_nim_menu-09_N-10000_eksekusi-1.txt](mentah/log_presensi_nim_menu-09_N-10000_eksekusi-1.txt), [log_presensi_nim_menu-09_N-10000_eksekusi-2.txt](mentah/log_presensi_nim_menu-09_N-10000_eksekusi-2.txt) |
| log_presensi.nim x mahasiswa.nim | 8 Join | 10.000 | A = 10.000, B = 10.000 | berhasil | berhasil | [join_log_nim_mahasiswa_nim_menu-08_N-10000_eksekusi-1.txt](mentah/join_log_nim_mahasiswa_nim_menu-08_N-10000_eksekusi-1.txt), [join_log_nim_mahasiswa_nim_menu-08_N-10000_eksekusi-2.txt](mentah/join_log_nim_mahasiswa_nim_menu-08_N-10000_eksekusi-2.txt) |
| log_presensi.waktu_masuk | 12 Pindai kedaluwarsa | 10.000 | 10.000 | berhasil | berhasil | [log_presensi_waktu_masuk_menu-12_N-10000_eksekusi-1.txt](mentah/log_presensi_waktu_masuk_menu-12_N-10000_eksekusi-1.txt), [log_presensi_waktu_masuk_menu-12_N-10000_eksekusi-2.txt](mentah/log_presensi_waktu_masuk_menu-12_N-10000_eksekusi-2.txt) |
| mahasiswa.nim | 3 Sorting | 100.000 | 100.000 | berhasil | berhasil | [mahasiswa_nim_menu-03_N-100000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-03_N-100000_eksekusi-1.txt), [mahasiswa_nim_menu-03_N-100000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-03_N-100000_eksekusi-2.txt) |
| mahasiswa.nim | 4 Searching | 100.000 | 100.000 | berhasil | berhasil | [mahasiswa_nim_menu-04_N-100000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-04_N-100000_eksekusi-1.txt), [mahasiswa_nim_menu-04_N-100000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-04_N-100000_eksekusi-2.txt) |
| mahasiswa.nim | 5 MinMaks | 100.000 | 100.000 | berhasil | berhasil | [mahasiswa_nim_menu-05_N-100000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-05_N-100000_eksekusi-1.txt), [mahasiswa_nim_menu-05_N-100000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-05_N-100000_eksekusi-2.txt) |
| mahasiswa.nim | 7 Pencarian awalan | 100.000 | 100.000 | berhasil | berhasil | [mahasiswa_nim_menu-07_N-100000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-07_N-100000_eksekusi-1.txt), [mahasiswa_nim_menu-07_N-100000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-07_N-100000_eksekusi-2.txt) |
| mahasiswa.nim | 9 Deteksi duplikat | 100.000 | 100.000 | berhasil | berhasil | [mahasiswa_nim_menu-09_N-100000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-09_N-100000_eksekusi-1.txt), [mahasiswa_nim_menu-09_N-100000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-09_N-100000_eksekusi-2.txt) |
| mahasiswa.nim | 10 Sisip dan hapus | 100.000 | 100.000 | berhasil | berhasil | [mahasiswa_nim_menu-10_N-100000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-10_N-100000_eksekusi-1.txt), [mahasiswa_nim_menu-10_N-100000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-10_N-100000_eksekusi-2.txt) |
| mahasiswa.nim | 11 Gabung data baru | 100.000 | 100.000 | berhasil | berhasil | [mahasiswa_nim_menu-11_N-100000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-11_N-100000_eksekusi-1.txt), [mahasiswa_nim_menu-11_N-100000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-11_N-100000_eksekusi-2.txt) |
| log_presensi.waktu_masuk | 3 Sorting | 100.000 | 100.000 | berhasil | berhasil | [log_presensi_waktu_masuk_menu-03_N-100000_eksekusi-1.txt](mentah/log_presensi_waktu_masuk_menu-03_N-100000_eksekusi-1.txt), [log_presensi_waktu_masuk_menu-03_N-100000_eksekusi-2.txt](mentah/log_presensi_waktu_masuk_menu-03_N-100000_eksekusi-2.txt) |
| log_presensi.nim | 9 Deteksi duplikat | 100.000 | 100.000 | berhasil | berhasil | [log_presensi_nim_menu-09_N-100000_eksekusi-1.txt](mentah/log_presensi_nim_menu-09_N-100000_eksekusi-1.txt), [log_presensi_nim_menu-09_N-100000_eksekusi-2.txt](mentah/log_presensi_nim_menu-09_N-100000_eksekusi-2.txt) |
| log_presensi.nim x mahasiswa.nim | 8 Join | 100.000 | A = 100.000, B = 100.000 | berhasil | berhasil | [join_log_nim_mahasiswa_nim_menu-08_N-100000_eksekusi-1.txt](mentah/join_log_nim_mahasiswa_nim_menu-08_N-100000_eksekusi-1.txt), [join_log_nim_mahasiswa_nim_menu-08_N-100000_eksekusi-2.txt](mentah/join_log_nim_mahasiswa_nim_menu-08_N-100000_eksekusi-2.txt) |
| log_presensi.waktu_masuk | 12 Pindai kedaluwarsa | 100.000 | 100.000 | berhasil | berhasil | [log_presensi_waktu_masuk_menu-12_N-100000_eksekusi-1.txt](mentah/log_presensi_waktu_masuk_menu-12_N-100000_eksekusi-1.txt), [log_presensi_waktu_masuk_menu-12_N-100000_eksekusi-2.txt](mentah/log_presensi_waktu_masuk_menu-12_N-100000_eksekusi-2.txt) |
| mahasiswa.nim | 3 Sorting | 1.000.000 | 1.000.000 | berhasil | berhasil | [mahasiswa_nim_menu-03_N-1000000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-03_N-1000000_eksekusi-1.txt), [mahasiswa_nim_menu-03_N-1000000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-03_N-1000000_eksekusi-2.txt) |
| mahasiswa.nim | 4 Searching | 1.000.000 | 1.000.000 | berhasil | berhasil | [mahasiswa_nim_menu-04_N-1000000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-04_N-1000000_eksekusi-1.txt), [mahasiswa_nim_menu-04_N-1000000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-04_N-1000000_eksekusi-2.txt) |
| mahasiswa.nim | 5 MinMaks | 1.000.000 | 1.000.000 | berhasil | berhasil | [mahasiswa_nim_menu-05_N-1000000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-05_N-1000000_eksekusi-1.txt), [mahasiswa_nim_menu-05_N-1000000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-05_N-1000000_eksekusi-2.txt) |
| mahasiswa.nim | 7 Pencarian awalan | 1.000.000 | 1.000.000 | berhasil | berhasil | [mahasiswa_nim_menu-07_N-1000000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-07_N-1000000_eksekusi-1.txt), [mahasiswa_nim_menu-07_N-1000000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-07_N-1000000_eksekusi-2.txt) |
| mahasiswa.nim | 9 Deteksi duplikat | 1.000.000 | 1.000.000 | berhasil | berhasil | [mahasiswa_nim_menu-09_N-1000000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-09_N-1000000_eksekusi-1.txt), [mahasiswa_nim_menu-09_N-1000000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-09_N-1000000_eksekusi-2.txt) |
| mahasiswa.nim | 10 Sisip dan hapus | 1.000.000 | 1.000.000 | berhasil | berhasil | [mahasiswa_nim_menu-10_N-1000000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-10_N-1000000_eksekusi-1.txt), [mahasiswa_nim_menu-10_N-1000000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-10_N-1000000_eksekusi-2.txt) |
| mahasiswa.nim | 11 Gabung data baru | 1.000.000 | 1.000.000 | berhasil | berhasil | [mahasiswa_nim_menu-11_N-1000000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-11_N-1000000_eksekusi-1.txt), [mahasiswa_nim_menu-11_N-1000000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-11_N-1000000_eksekusi-2.txt) |
| log_presensi.waktu_masuk | 3 Sorting | 1.000.000 | 1.000.000 | berhasil | berhasil | [log_presensi_waktu_masuk_menu-03_N-1000000_eksekusi-1.txt](mentah/log_presensi_waktu_masuk_menu-03_N-1000000_eksekusi-1.txt), [log_presensi_waktu_masuk_menu-03_N-1000000_eksekusi-2.txt](mentah/log_presensi_waktu_masuk_menu-03_N-1000000_eksekusi-2.txt) |
| log_presensi.nim | 9 Deteksi duplikat | 1.000.000 | 1.000.000 | berhasil | berhasil | [log_presensi_nim_menu-09_N-1000000_eksekusi-1.txt](mentah/log_presensi_nim_menu-09_N-1000000_eksekusi-1.txt), [log_presensi_nim_menu-09_N-1000000_eksekusi-2.txt](mentah/log_presensi_nim_menu-09_N-1000000_eksekusi-2.txt) |
| log_presensi.nim x mahasiswa.nim | 8 Join | 1.000.000 | A = 1.000.000, B = 1.000.000 | berhasil | berhasil | [join_log_nim_mahasiswa_nim_menu-08_N-1000000_eksekusi-1.txt](mentah/join_log_nim_mahasiswa_nim_menu-08_N-1000000_eksekusi-1.txt), [join_log_nim_mahasiswa_nim_menu-08_N-1000000_eksekusi-2.txt](mentah/join_log_nim_mahasiswa_nim_menu-08_N-1000000_eksekusi-2.txt) |
| log_presensi.waktu_masuk | 12 Pindai kedaluwarsa | 1.000.000 | 1.000.000 | berhasil | berhasil | [log_presensi_waktu_masuk_menu-12_N-1000000_eksekusi-1.txt](mentah/log_presensi_waktu_masuk_menu-12_N-1000000_eksekusi-1.txt), [log_presensi_waktu_masuk_menu-12_N-1000000_eksekusi-2.txt](mentah/log_presensi_waktu_masuk_menu-12_N-1000000_eksekusi-2.txt) |

Eksekusi matriks berhasil 66. Eksekusi matriks gagal 0.

## Hasil

### mahasiswa.nim · Menu 3 Sorting · N = 10.000

````text
BENCHMARK SORTING | Tabel mahasiswa | Kolom nim | N = 10.000

+----------------+------------------------+--------------+---------------+------------+-----------------+----------+
| Algoritma      | Paradigma              | Kompleksitas | Space (teori) | Waktu (ms) | Memori Tambahan | Validasi |
+----------------+------------------------+--------------+---------------+------------+-----------------+----------+
| Bubble Sort    | Brute Force            | O(n^2)       | O(1)          | 520,5652   | 0,00 MB         | VALID    |
| Selection Sort | Brute Force            | O(n^2)       | O(1)          | 164,0242   | 0,00 MB         | VALID    |
| Insertion Sort | Decrease by a Constant | O(n^2)       | O(1)          | 93,2528    | 0,00 MB         | VALID    |
| Merge Sort     | Divide and Conquer     | O(n log n)   | O(n)          | 1,8970     | 0,14 MB         | VALID    |
| Quick Sort     | Divide and Conquer     | O(n log n)   | O(log n)      | 1,9099     | 0,00 MB         | VALID    |
+----------------+------------------------+--------------+---------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime) sebelum dan sesudah sorting, bersifat estimasi karena dipengaruhi Garbage Collector.
````

### mahasiswa.nim · Menu 4 Searching · N = 10.000

````text
BENCHMARK SEARCHING | Tabel mahasiswa | Kolom nim | N = 10.000
Target Best    : G8314223
Target Average : A9324370
Target Worst   : ~TIDAK_ADA
Target Best Binary : D7117255

+-----------------------------+-------------------+-------------------------------+--------------+--------+----------------------+---------+----------+
| Skenario                    | Algoritma         | Paradigma                     | Kompleksitas | Indeks | Rata-rata Waktu (ms) | Ulangan | Validasi |
+-----------------------------+-------------------+-------------------------------+--------------+--------+----------------------+---------+----------+
| Best (indeks pertama)       | Sequential Search | Brute Force                   | O(n)         | 0      | 0,0000               | 100.000 | MATCH    |
| Best (indeks pertama)       | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 9.203  | 0,0001               | 100.000 | MATCH    |
| Best (indeks pertama)       | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 9.203  | 0,0001               | 100.000 | MATCH    |
| Average (acak)              | Sequential Search | Brute Force                   | O(n)         | 7.255  | 0,0608               | 100     | MATCH    |
| Average (acak)              | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 1.220  | 0,0001               | 100.000 | MATCH    |
| Average (acak)              | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 1.220  | 0,0001               | 100.000 | MATCH    |
| Worst (tidak ditemukan)     | Sequential Search | Brute Force                   | O(n)         | -1     | 0,0621               | 100     | MATCH    |
| Worst (tidak ditemukan)     | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | -1     | 0,0001               | 100.000 | MATCH    |
| Worst (tidak ditemukan)     | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | -1     | 0,0001               | 100.000 | MATCH    |
| Best Binary (elemen tengah) | Sequential Search | Brute Force                   | O(n)         | 879    | 0,0047               | 100     | MATCH    |
| Best Binary (elemen tengah) | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 4.999  | 0,0000               | 100.000 | MATCH    |
| Best Binary (elemen tengah) | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 4.999  | 0,0000               | 100.000 | MATCH    |
+-----------------------------+-------------------+-------------------------------+--------------+--------+----------------------+---------+----------+
Sequential Search berjalan pada array acak, Binary Search pada array hasil Merge Sort. Indeks -1 berarti tidak ditemukan.
Waktu adalah rata-rata dari sejumlah ulangan karena satu kali pencarian terlalu singkat untuk diukur.
````

### mahasiswa.nim · Menu 5 MinMaks · N = 10.000

````text
BENCHMARK MINMAKS | Tabel mahasiswa | Kolom nim | N = 10.000

+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
| Metode                     | Paradigma          | Min      | Maks     | Perbandingan (aktual) | Perbandingan (teori) | Waktu rata-rata (ms) | Validasi |
+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
| MinMaks Brute Force        | Brute Force        | A0114585 | H3823191 | 19.998                | 19.998 (2n-2)        | 0,5777               | MATCH    |
| MinMaks Divide and Conquer | Divide and Conquer | A0114585 | H3823191 | 14.998                | 14.998 (3n/2-2)      | 0,4270               | MATCH    |
| Maximum Element Search     | Brute Force        | -        | H3823191 | 9.999                 | 9.999 (n-1)          | 0,2994               | MATCH    |
+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
Divide and Conquer menghemat 5.000 perbandingan (25,00%) dibanding Brute Force. Waktu rata-rata dari 5 ulangan.
````

### mahasiswa.nim · Menu 7 Pencarian awalan · N = 10.000

````text
BENCHMARK PENCARIAN AWALAN | Tabel mahasiswa | Kolom nim | N = 10.000

+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
| Skenario         | Pola      | Algoritma                                | Paradigma                     | Kompleksitas     | Jumlah cocok | Rata-rata Waktu (ms) | Ulangan | Validasi |
+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
| Awalan pendek    | A9        | Sequential Search                        | Brute Force                   | O(n*p)           | 133          | 0,0364               | 100     | MATCH    |
| Awalan pendek    | A9        | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 133          | 0,1388               | 100     | MATCH    |
| Awalan pendek    | A9        | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 133          | 0,0010               | 100     | MATCH    |
| Awalan pendek    | A9        | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 133          | 0,0010               | 100     | MATCH    |
| Awalan pendek    | A9        | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 133          | 0,0001               | 100.000 | MATCH    |
| Awalan panjang   | A93243    | Sequential Search                        | Brute Force                   | O(n*p)           | 1            | 0,0422               | 100     | MATCH    |
| Awalan panjang   | A93243    | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 1            | 0,1192               | 100     | MATCH    |
| Awalan panjang   | A93243    | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 1            | 0,0001               | 100     | MATCH    |
| Awalan panjang   | A93243    | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 1            | 0,0003               | 100     | MATCH    |
| Awalan panjang   | A93243    | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 1            | 0,0001               | 100.000 | MATCH    |
| Awalan tidak ada | H3823191~ | Sequential Search                        | Brute Force                   | O(n*p)           | 0            | 0,0383               | 100     | MATCH    |
| Awalan tidak ada | H3823191~ | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 0            | 0,0332               | 100     | MATCH    |
| Awalan tidak ada | H3823191~ | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 0            | 0,0002               | 100     | MATCH    |
| Awalan tidak ada | H3823191~ | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 0            | 0,0001               | 100     | MATCH    |
| Awalan tidak ada | H3823191~ | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 0            | 0,0001               | 100.000 | MATCH    |
+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
p = panjang pola, L = panjang elemen, k = jumlah hasil. Dua algoritma pertama berjalan pada array acak, yang lain pada array hasil Merge Sort. Binary Search + perluas bergantung pada k.
````

### mahasiswa.nim · Menu 9 Deteksi duplikat · N = 10.000

````text
BENCHMARK DETEKSI DUPLIKAT | Tabel mahasiswa | Kolom nim | N = 10.000

+-----------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
| Algoritma                         | Paradigma                     | Kompleksitas         | Hasil | Waktu (ms) | Memori Tambahan | Validasi |
+-----------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
| Exhaustive Search (tiap pasangan) | Brute Force                   | O(n^2)               | 0     | 167,9175   | 0,00 MB         | MATCH    |
| Bubble Sort + cek tetangga        | Brute Force                   | O(n^2)               | 0     | 470,1578   | 0,14 MB         | MATCH    |
| Selection Sort + cek tetangga     | Brute Force                   | O(n^2)               | 0     | 168,1857   | 0,14 MB         | MATCH    |
| Insertion Sort + cek tetangga     | Decrease by a Constant        | O(n^2)               | 0     | 80,2514    | 0,14 MB         | MATCH    |
| Merge Sort + cek tetangga         | Divide and Conquer            | O(n log n)           | 0     | 2,1106     | 0,14 MB         | MATCH    |
| Quick Sort + cek tetangga         | Divide and Conquer            | O(n log n) rata-rata | 0     | 1,9454     | 0,14 MB         | MATCH    |
| Binary Search sisip terurut       | Decrease by a Constant Factor | O(n^2) karena geser  | 0     | 14,0125    | 0,14 MB         | MATCH    |
+-----------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### mahasiswa.nim · Menu 10 Sisip dan hapus · N = 10.000

````text
BENCHMARK SISIP 10 DATA KE KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 10.000

+--------------------------------------+-------------------------------+----------------------+---------------+------------+-----------------+----------+
| Algoritma                            | Paradigma                     | Kompleksitas         | Hasil         | Waktu (ms) | Memori Tambahan | Validasi |
+--------------------------------------+-------------------------------+----------------------+---------------+------------+-----------------+----------+
| Insertion Sort (cari linear + geser) | Decrease by a Constant        | O(n) per sisip       | 10.010 elemen | 1,2355     | 0,14 MB         | MATCH    |
| Binary Search (cari posisi + geser)  | Decrease by a Constant Factor | O(n) per sisip       | 10.010 elemen | 0,7369     | 0,14 MB         | MATCH    |
| Tambah di akhir + Merge Sort ulang   | Divide and Conquer            | O(n log n) per sisip | 10.010 elemen | 8,5950     | 0,83 MB         | MATCH    |
| Tambah di akhir + Quick Sort ulang   | Divide and Conquer            | O(n log n) per sisip | 10.010 elemen | 7,1709     | 0,45 MB         | MATCH    |
+--------------------------------------+-------------------------------+----------------------+---------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.

BENCHMARK HAPUS 10 DATA DARI KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 10.000

+---------------------------+-------------------------------+----------------+--------------+------------+-----------------+----------+
| Algoritma                 | Paradigma                     | Kompleksitas   | Hasil        | Waktu (ms) | Memori Tambahan | Validasi |
+---------------------------+-------------------------------+----------------+--------------+------------+-----------------+----------+
| Sequential Search + geser | Brute Force                   | O(n) per hapus | 9.990 elemen | 1,0660     | 0,14 MB         | MATCH    |
| Binary Search + geser     | Decrease by a Constant Factor | O(n) per hapus | 9.990 elemen | 0,2897     | 0,14 MB         | MATCH    |
+---------------------------+-------------------------------+----------------+--------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
Waktu total untuk 10 operasi, sudah termasuk penyalinan array awal yang sama untuk semua calon.
````

### mahasiswa.nim · Menu 11 Gabung data baru · N = 10.000

````text
BENCHMARK GABUNG 1000 DATA BARU KE KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 10.000

+------------------------------------------+-------------------------------+----------------------+---------------+------------+-----------------+----------+
| Algoritma                                | Paradigma                     | Kompleksitas         | Hasil         | Waktu (ms) | Memori Tambahan | Validasi |
+------------------------------------------+-------------------------------+----------------------+---------------+------------+-----------------+----------+
| Tambah semua + Bubble Sort               | Brute Force                   | O(n^2)               | 11.000 elemen | 504,1808   | 0,15 MB         | MATCH    |
| Tambah semua + Selection Sort            | Brute Force                   | O(n^2)               | 11.000 elemen | 157,5874   | 0,15 MB         | MATCH    |
| Tambah semua + Insertion Sort            | Decrease by a Constant        | O(n*k)               | 11.000 elemen | 22,0141    | 0,15 MB         | MATCH    |
| Tambah semua + Merge Sort                | Divide and Conquer            | O(n log n)           | 11.000 elemen | 1,0558     | 0,15 MB         | MATCH    |
| Tambah semua + Quick Sort                | Divide and Conquer            | O(n log n) rata-rata | 11.000 elemen | 1,4089     | 0,21 MB         | MATCH    |
| Merge Sort data baru + gabung dua daftar | Divide and Conquer            | O(k log k + n)       | 11.000 elemen | 0,6178     | 0,11 MB         | MATCH    |
| Sisip satu per satu (Insertion Sort)     | Decrease by a Constant        | O(n*k)               | 11.000 elemen | 23,8092    | 0,15 MB         | MATCH    |
| Sisip satu per satu (Binary Search)      | Decrease by a Constant Factor | O(n*k)               | 11.000 elemen | 8,8277     | 0,15 MB         | MATCH    |
+------------------------------------------+-------------------------------+----------------------+---------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### log_presensi.waktu_masuk · Menu 3 Sorting · N = 10.000

````text
BENCHMARK SORTING | Tabel log_presensi | Kolom waktu_masuk | N = 10.000

+----------------+------------------------+--------------+---------------+------------+-----------------+----------+
| Algoritma      | Paradigma              | Kompleksitas | Space (teori) | Waktu (ms) | Memori Tambahan | Validasi |
+----------------+------------------------+--------------+---------------+------------+-----------------+----------+
| Bubble Sort    | Brute Force            | O(n^2)       | O(1)          | 500,8613   | 0,00 MB         | VALID    |
| Selection Sort | Brute Force            | O(n^2)       | O(1)          | 377,0059   | 0,00 MB         | VALID    |
| Insertion Sort | Decrease by a Constant | O(n^2)       | O(1)          | 154,0884   | 0,00 MB         | VALID    |
| Merge Sort     | Divide and Conquer     | O(n log n)   | O(n)          | 2,2111     | 0,15 MB         | VALID    |
| Quick Sort     | Divide and Conquer     | O(n log n)   | O(log n)      | 2,0191     | 0,00 MB         | VALID    |
+----------------+------------------------+--------------+---------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime) sebelum dan sesudah sorting, bersifat estimasi karena dipengaruhi Garbage Collector.
````

### log_presensi.nim · Menu 9 Deteksi duplikat · N = 10.000

````text
BENCHMARK DETEKSI DUPLIKAT | Tabel log_presensi | Kolom nim | N = 10.000

+-----------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
| Algoritma                         | Paradigma                     | Kompleksitas         | Hasil | Waktu (ms) | Memori Tambahan | Validasi |
+-----------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
| Exhaustive Search (tiap pasangan) | Brute Force                   | O(n^2)               | 5.694 | 108,7912   | 0,10 MB         | MATCH    |
| Bubble Sort + cek tetangga        | Brute Force                   | O(n^2)               | 5.694 | 542,1907   | 0,14 MB         | MATCH    |
| Selection Sort + cek tetangga     | Brute Force                   | O(n^2)               | 5.694 | 262,3609   | 0,14 MB         | MATCH    |
| Insertion Sort + cek tetangga     | Decrease by a Constant        | O(n^2)               | 5.694 | 97,5076    | 0,14 MB         | MATCH    |
| Merge Sort + cek tetangga         | Divide and Conquer            | O(n log n)           | 5.694 | 2,1095     | 0,14 MB         | MATCH    |
| Quick Sort + cek tetangga         | Divide and Conquer            | O(n log n) rata-rata | 5.694 | 2,5079     | 0,20 MB         | MATCH    |
| Binary Search sisip terurut       | Decrease by a Constant Factor | O(n^2) karena geser  | 5.694 | 11,9367    | 0,14 MB         | MATCH    |
+-----------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### log_presensi.nim x mahasiswa.nim · Menu 8 Join · N = 10.000

````text
BENCHMARK JOIN (A x B pada NIM) | A: log_presensi.nim N = 10.000 | B: mahasiswa.nim N = 10.000

+--------------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
| Algoritma                            | Paradigma                     | Kompleksitas         | Hasil | Waktu (ms) | Memori Tambahan | Validasi |
+--------------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
| Exhaustive Search (dua loop penuh)   | Brute Force                   | O(n*m)               | 302   | 308,3243   | 0,24 MB         | MATCH    |
| Sequential Search per baris          | Brute Force                   | O(n*m)               | 302   | 352,9675   | 0,11 MB         | MATCH    |
| Merge Sort + dua penunjuk            | Divide and Conquer            | O(n log n + m log m) | 302   | 4,3860     | 0,19 MB         | MATCH    |
| Merge Sort + Binary Search per baris | Decrease by a Constant Factor | O(m log m + n log m) | 302   | 2,9467     | 0,15 MB         | MATCH    |
+--------------------------------------+-------------------------------+----------------------+-------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
Waktu Merge Sort ikut dihitung pada dua algoritma terakhir karena pengurutan bagian dari operasi join.
````

### log_presensi.waktu_masuk · Menu 12 Pindai kedaluwarsa · N = 10.000

````text
BENCHMARK PINDAI KEDALUWARSA | Tabel log_presensi | Kolom waktu_masuk | N = 10.000

+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
| Skenario                    | Batas waktu         | Algoritma                             | Paradigma                     | Kompleksitas   | Jumlah kedaluwarsa | Rata-rata Waktu (ms) | Ulangan | Validasi |
+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
| Target 30% data kedaluwarsa | 2025-07-21 09:12:09 | Sequential Search                     | Brute Force                   | O(n)           | 3.000              | 0,0825               | 100     | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-21 09:12:09 | MinMaks Brute Force + pindai          | Brute Force                   | O(n) lalu O(n) | 3.000              | 0,2102               | 5       | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-21 09:12:09 | MinMaks Divide and Conquer + pindai   | Divide and Conquer            | O(n) lalu O(n) | 3.000              | 0,3423               | 5       | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-21 09:12:09 | Binary Search batas pada data terurut | Decrease by a Constant Factor | O(log n)       | 3.000              | 0,0001               | 100.000 | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:07:55 | Sequential Search                     | Brute Force                   | O(n)           | 0                  | 0,0801               | 100     | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:07:55 | MinMaks Brute Force + pindai          | Brute Force                   | O(n) lalu O(n) | 0                  | 0,1304               | 5       | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:07:55 | MinMaks Divide and Conquer + pindai   | Divide and Conquer            | O(n) lalu O(n) | 0                  | 0,2158               | 5       | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:07:55 | Binary Search batas pada data terurut | Decrease by a Constant Factor | O(log n)       | 0                  | 0,0001               | 100.000 | MATCH    |
+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
Tiga algoritma pertama berjalan pada array acak, Binary Search pada array terurut menurut waktu. MinMaks mencari data tertua dahulu: jika belum melewati batas, pindai berhenti.
````

### mahasiswa.nim · Menu 3 Sorting · N = 100.000

````text
BENCHMARK SORTING | Tabel mahasiswa | Kolom nim | N = 100.000

+----------------+------------------------+--------------+---------------+-------------+-----------------+----------+
| Algoritma      | Paradigma              | Kompleksitas | Space (teori) | Waktu (ms)  | Memori Tambahan | Validasi |
+----------------+------------------------+--------------+---------------+-------------+-----------------+----------+
| Bubble Sort    | Brute Force            | O(n^2)       | O(1)          | 63.477,0909 | 0,20 MB         | VALID    |
| Selection Sort | Brute Force            | O(n^2)       | O(1)          | 22.385,3741 | 0,20 MB         | VALID    |
| Insertion Sort | Decrease by a Constant | O(n^2)       | O(1)          | 13.931,3749 | 0,10 MB         | VALID    |
| Merge Sort     | Divide and Conquer     | O(n log n)   | O(n)          | 21,5434     | 0,56 MB         | VALID    |
| Quick Sort     | Divide and Conquer     | O(n log n)   | O(log n)      | 24,1147     | 0,00 MB         | VALID    |
+----------------+------------------------+--------------+---------------+-------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime) sebelum dan sesudah sorting, bersifat estimasi karena dipengaruhi Garbage Collector.
````

### mahasiswa.nim · Menu 4 Searching · N = 100.000

````text
BENCHMARK SEARCHING | Tabel mahasiswa | Kolom nim | N = 100.000
Target Best    : L1322774
Target Average : O3015636
Target Worst   : ~TIDAK_ADA
Target Best Binary : K9916004

+-----------------------------+-------------------+-------------------------------+--------------+--------+----------------------+---------+----------+
| Skenario                    | Algoritma         | Paradigma                     | Kompleksitas | Indeks | Rata-rata Waktu (ms) | Ulangan | Validasi |
+-----------------------------+-------------------+-------------------------------+--------------+--------+----------------------+---------+----------+
| Best (indeks pertama)       | Sequential Search | Brute Force                   | O(n)         | 0      | 0,0000               | 100.000 | MATCH    |
| Best (indeks pertama)       | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 50.619 | 0,0001               | 100.000 | MATCH    |
| Best (indeks pertama)       | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 50.619 | 0,0001               | 100.000 | MATCH    |
| Average (acak)              | Sequential Search | Brute Force                   | O(n)         | 27.255 | 0,1791               | 100     | MATCH    |
| Average (acak)              | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 64.949 | 0,0000               | 100.000 | MATCH    |
| Average (acak)              | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 64.949 | 0,0001               | 100.000 | MATCH    |
| Worst (tidak ditemukan)     | Sequential Search | Brute Force                   | O(n)         | -1     | 0,2549               | 100     | MATCH    |
| Worst (tidak ditemukan)     | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | -1     | 0,0000               | 100.000 | MATCH    |
| Worst (tidak ditemukan)     | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | -1     | 0,0000               | 100.000 | MATCH    |
| Best Binary (elemen tengah) | Sequential Search | Brute Force                   | O(n)         | 16.745 | 0,0958               | 100     | MATCH    |
| Best Binary (elemen tengah) | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 49.999 | 0,0000               | 100.000 | MATCH    |
| Best Binary (elemen tengah) | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 49.999 | 0,0000               | 100.000 | MATCH    |
+-----------------------------+-------------------+-------------------------------+--------------+--------+----------------------+---------+----------+
Sequential Search berjalan pada array acak, Binary Search pada array hasil Merge Sort. Indeks -1 berarti tidak ditemukan.
Waktu adalah rata-rata dari sejumlah ulangan karena satu kali pencarian terlalu singkat untuk diukur.
````

### mahasiswa.nim · Menu 5 MinMaks · N = 100.000

````text
BENCHMARK MINMAKS | Tabel mahasiswa | Kolom nim | N = 100.000

+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
| Metode                     | Paradigma          | Min      | Maks     | Perbandingan (aktual) | Perbandingan (teori) | Waktu rata-rata (ms) | Validasi |
+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
| MinMaks Brute Force        | Brute Force        | A0114210 | V9925791 | 199.998               | 199.998 (2n-2)       | 1,2183               | MATCH    |
| MinMaks Divide and Conquer | Divide and Conquer | A0114210 | V9925791 | 149.998               | 149.998 (3n/2-2)     | 1,2573               | MATCH    |
| Maximum Element Search     | Brute Force        | -        | V9925791 | 99.999                | 99.999 (n-1)         | 0,6097               | MATCH    |
+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
Divide and Conquer menghemat 50.000 perbandingan (25,00%) dibanding Brute Force. Waktu rata-rata dari 5 ulangan.
````

### mahasiswa.nim · Menu 7 Pencarian awalan · N = 100.000

````text
BENCHMARK PENCARIAN AWALAN | Tabel mahasiswa | Kolom nim | N = 100.000

+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
| Skenario         | Pola      | Algoritma                                | Paradigma                     | Kompleksitas     | Jumlah cocok | Rata-rata Waktu (ms) | Ulangan | Validasi |
+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
| Awalan pendek    | O3        | Sequential Search                        | Brute Force                   | O(n*p)           | 460          | 0,4190               | 100     | MATCH    |
| Awalan pendek    | O3        | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 460          | 1,5997               | 100     | MATCH    |
| Awalan pendek    | O3        | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 460          | 0,0013               | 100     | MATCH    |
| Awalan pendek    | O3        | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 460          | 0,0014               | 100     | MATCH    |
| Awalan pendek    | O3        | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 460          | 0,0001               | 100.000 | MATCH    |
| Awalan panjang   | O30156    | Sequential Search                        | Brute Force                   | O(n*p)           | 2            | 0,4042               | 100     | MATCH    |
| Awalan panjang   | O30156    | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 2            | 0,8729               | 100     | MATCH    |
| Awalan panjang   | O30156    | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 2            | 0,0001               | 100     | MATCH    |
| Awalan panjang   | O30156    | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 2            | 0,0004               | 100     | MATCH    |
| Awalan panjang   | O30156    | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 2            | 0,0001               | 100.000 | MATCH    |
| Awalan tidak ada | V9925791~ | Sequential Search                        | Brute Force                   | O(n*p)           | 0            | 0,2707               | 100     | MATCH    |
| Awalan tidak ada | V9925791~ | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 0            | 0,2655               | 100     | MATCH    |
| Awalan tidak ada | V9925791~ | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 0            | 0,0001               | 100     | MATCH    |
| Awalan tidak ada | V9925791~ | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 0            | 0,0002               | 100     | MATCH    |
| Awalan tidak ada | V9925791~ | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 0            | 0,0001               | 100.000 | MATCH    |
+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
p = panjang pola, L = panjang elemen, k = jumlah hasil. Dua algoritma pertama berjalan pada array acak, yang lain pada array hasil Merge Sort. Binary Search + perluas bergantung pada k.
````

### mahasiswa.nim · Menu 9 Deteksi duplikat · N = 100.000

````text
BENCHMARK DETEKSI DUPLIKAT | Tabel mahasiswa | Kolom nim | N = 100.000

+-----------------------------------+-------------------------------+----------------------+-------+-------------+-----------------+----------+
| Algoritma                         | Paradigma                     | Kompleksitas         | Hasil | Waktu (ms)  | Memori Tambahan | Validasi |
+-----------------------------------+-------------------------------+----------------------+-------+-------------+-----------------+----------+
| Exhaustive Search (tiap pasangan) | Brute Force                   | O(n^2)               | 0     | 18.460,9729 | 0,20 MB         | MATCH    |
| Bubble Sort + cek tetangga        | Brute Force                   | O(n^2)               | 0     | 57.690,8232 | 0,76 MB         | MATCH    |
| Selection Sort + cek tetangga     | Brute Force                   | O(n^2)               | 0     | 22.549,3830 | 0,66 MB         | MATCH    |
| Insertion Sort + cek tetangga     | Decrease by a Constant        | O(n^2)               | 0     | 12.348,2756 | 0,66 MB         | MATCH    |
| Merge Sort + cek tetangga         | Divide and Conquer            | O(n log n)           | 0     | 21,2095     | 0,95 MB         | MATCH    |
| Quick Sort + cek tetangga         | Divide and Conquer            | O(n log n) rata-rata | 0     | 23,1740     | 0,66 MB         | MATCH    |
| Binary Search sisip terurut       | Decrease by a Constant Factor | O(n^2) karena geser  | 0     | 216,0612    | 0,56 MB         | MATCH    |
+-----------------------------------+-------------------------------+----------------------+-------+-------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### mahasiswa.nim · Menu 10 Sisip dan hapus · N = 100.000

````text
BENCHMARK SISIP 10 DATA KE KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 100.000

+--------------------------------------+-------------------------------+----------------------+----------------+------------+-----------------+----------+
| Algoritma                            | Paradigma                     | Kompleksitas         | Hasil          | Waktu (ms) | Memori Tambahan | Validasi |
+--------------------------------------+-------------------------------+----------------------+----------------+------------+-----------------+----------+
| Insertion Sort (cari linear + geser) | Decrease by a Constant        | O(n) per sisip       | 100.010 elemen | 3,6876     | 0,59 MB         | MATCH    |
| Binary Search (cari posisi + geser)  | Decrease by a Constant Factor | O(n) per sisip       | 100.010 elemen | 0,3445     | 0,59 MB         | MATCH    |
| Tambah di akhir + Merge Sort ulang   | Divide and Conquer            | O(n log n) per sisip | 100.010 elemen | 82,0913    | 8,49 MB         | MATCH    |
| Tambah di akhir + Quick Sort ulang   | Divide and Conquer            | O(n log n) per sisip | 100.010 elemen | 82,8713    | 4,49 MB         | MATCH    |
+--------------------------------------+-------------------------------+----------------------+----------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.

BENCHMARK HAPUS 10 DATA DARI KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 100.000

+---------------------------+-------------------------------+----------------+---------------+------------+-----------------+----------+
| Algoritma                 | Paradigma                     | Kompleksitas   | Hasil         | Waktu (ms) | Memori Tambahan | Validasi |
+---------------------------+-------------------------------+----------------+---------------+------------+-----------------+----------+
| Sequential Search + geser | Brute Force                   | O(n) per hapus | 99.990 elemen | 2,0067     | 0,96 MB         | MATCH    |
| Binary Search + geser     | Decrease by a Constant Factor | O(n) per hapus | 99.990 elemen | 1,2708     | 0,96 MB         | MATCH    |
+---------------------------+-------------------------------+----------------+---------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
Waktu total untuk 10 operasi, sudah termasuk penyalinan array awal yang sama untuk semua calon.
````

### mahasiswa.nim · Menu 11 Gabung data baru · N = 100.000

````text
BENCHMARK GABUNG 1000 DATA BARU KE KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 100.000

+------------------------------------------+-------------------------------+----------------------+----------------+-------------+-----------------+----------+
| Algoritma                                | Paradigma                     | Kompleksitas         | Hasil          | Waktu (ms)  | Memori Tambahan | Validasi |
+------------------------------------------+-------------------------------+----------------------+----------------+-------------+-----------------+----------+
| Tambah semua + Bubble Sort               | Brute Force                   | O(n^2)               | 101.000 elemen | 63.669,9278 | 0,84 MB         | MATCH    |
| Tambah semua + Selection Sort            | Brute Force                   | O(n^2)               | 101.000 elemen | 20.411,9471 | 0,72 MB         | MATCH    |
| Tambah semua + Insertion Sort            | Decrease by a Constant        | O(n*k)               | 101.000 elemen | 255,2084    | 0,60 MB         | MATCH    |
| Tambah semua + Merge Sort                | Divide and Conquer            | O(n log n)           | 101.000 elemen | 8,3396      | 0,99 MB         | MATCH    |
| Tambah semua + Quick Sort                | Divide and Conquer            | O(n log n) rata-rata | 101.000 elemen | 16,4262     | 0,72 MB         | MATCH    |
| Merge Sort data baru + gabung dua daftar | Divide and Conquer            | O(k log k + n)       | 101.000 elemen | 1,4986      | 0,61 MB         | MATCH    |
| Sisip satu per satu (Insertion Sort)     | Decrease by a Constant        | O(n*k)               | 101.000 elemen | 266,6898    | 0,60 MB         | MATCH    |
| Sisip satu per satu (Binary Search)      | Decrease by a Constant Factor | O(n*k)               | 101.000 elemen | 11,8777     | 0,60 MB         | MATCH    |
+------------------------------------------+-------------------------------+----------------------+----------------+-------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### log_presensi.waktu_masuk · Menu 3 Sorting · N = 100.000

````text
BENCHMARK SORTING | Tabel log_presensi | Kolom waktu_masuk | N = 100.000

+----------------+------------------------+--------------+---------------+-------------+-----------------+----------+
| Algoritma      | Paradigma              | Kompleksitas | Space (teori) | Waktu (ms)  | Memori Tambahan | Validasi |
+----------------+------------------------+--------------+---------------+-------------+-----------------+----------+
| Bubble Sort    | Brute Force            | O(n^2)       | O(1)          | 64.377,2769 | 0,36 MB         | VALID    |
| Selection Sort | Brute Force            | O(n^2)       | O(1)          | 35.190,1894 | 0,18 MB         | VALID    |
| Insertion Sort | Decrease by a Constant | O(n^2)       | O(1)          | 21.462,4723 | 0,18 MB         | VALID    |
| Merge Sort     | Divide and Conquer     | O(n log n)   | O(n)          | 21,6046     | 0,72 MB         | VALID    |
| Quick Sort     | Divide and Conquer     | O(n log n)   | O(log n)      | 21,6326     | 0,00 MB         | VALID    |
+----------------+------------------------+--------------+---------------+-------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime) sebelum dan sesudah sorting, bersifat estimasi karena dipengaruhi Garbage Collector.
````

### log_presensi.nim · Menu 9 Deteksi duplikat · N = 100.000

````text
BENCHMARK DETEKSI DUPLIKAT | Tabel log_presensi | Kolom nim | N = 100.000

+-----------------------------------+-------------------------------+----------------------+--------+-------------+-----------------+----------+
| Algoritma                         | Paradigma                     | Kompleksitas         | Hasil  | Waktu (ms)  | Memori Tambahan | Validasi |
+-----------------------------------+-------------------------------+----------------------+--------+-------------+-----------------+----------+
| Exhaustive Search (tiap pasangan) | Brute Force                   | O(n^2)               | 56.954 | 11.664,1450 | 0,38 MB         | MATCH    |
| Bubble Sort + cek tetangga        | Brute Force                   | O(n^2)               | 56.954 | 57.583,9548 | 0,76 MB         | MATCH    |
| Selection Sort + cek tetangga     | Brute Force                   | O(n^2)               | 56.954 | 36.363,6478 | 0,66 MB         | MATCH    |
| Insertion Sort + cek tetangga     | Decrease by a Constant        | O(n^2)               | 56.954 | 9.499,2685  | 0,66 MB         | MATCH    |
| Merge Sort + cek tetangga         | Divide and Conquer            | O(n log n)           | 56.954 | 22,0823     | 0,95 MB         | MATCH    |
| Quick Sort + cek tetangga         | Divide and Conquer            | O(n log n) rata-rata | 56.954 | 23,1691     | 0,66 MB         | MATCH    |
| Binary Search sisip terurut       | Decrease by a Constant Factor | O(n^2) karena geser  | 56.954 | 71,4494     | 0,56 MB         | MATCH    |
+-----------------------------------+-------------------------------+----------------------+--------+-------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### log_presensi.nim x mahasiswa.nim · Menu 8 Join · N = 100.000

````text
BENCHMARK JOIN (A x B pada NIM) | A: log_presensi.nim N = 100.000 | B: mahasiswa.nim N = 100.000

+--------------------------------------+-------------------------------+----------------------+-------+-------------+-----------------+----------+
| Algoritma                            | Paradigma                     | Kompleksitas         | Hasil | Waktu (ms)  | Memori Tambahan | Validasi |
+--------------------------------------+-------------------------------+----------------------+-------+-------------+-----------------+----------+
| Exhaustive Search (dua loop penuh)   | Brute Force                   | O(n*m)               | 9.963 | 40.414,1559 | 0,79 MB         | MATCH    |
| Sequential Search per baris          | Brute Force                   | O(n*m)               | 9.963 | 42.655,2779 | 0,59 MB         | MATCH    |
| Merge Sort + dua penunjuk            | Divide and Conquer            | O(n log n + m log m) | 9.963 | 47,6351     | 1,88 MB         | MATCH    |
| Merge Sort + Binary Search per baris | Decrease by a Constant Factor | O(m log m + n log m) | 9.963 | 39,4227     | 1,11 MB         | MATCH    |
+--------------------------------------+-------------------------------+----------------------+-------+-------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
Waktu Merge Sort ikut dihitung pada dua algoritma terakhir karena pengurutan bagian dari operasi join.
````

### log_presensi.waktu_masuk · Menu 12 Pindai kedaluwarsa · N = 100.000

````text
BENCHMARK PINDAI KEDALUWARSA | Tabel log_presensi | Kolom waktu_masuk | N = 100.000

+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
| Skenario                    | Batas waktu         | Algoritma                             | Paradigma                     | Kompleksitas   | Jumlah kedaluwarsa | Rata-rata Waktu (ms) | Ulangan | Validasi |
+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
| Target 30% data kedaluwarsa | 2025-07-21 08:36:58 | Sequential Search                     | Brute Force                   | O(n)           | 30.000             | 0,8348               | 100     | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-21 08:36:58 | MinMaks Brute Force + pindai          | Brute Force                   | O(n) lalu O(n) | 30.000             | 2,4398               | 5       | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-21 08:36:58 | MinMaks Divide and Conquer + pindai   | Divide and Conquer            | O(n) lalu O(n) | 30.000             | 2,5610               | 5       | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-21 08:36:58 | Binary Search batas pada data terurut | Decrease by a Constant Factor | O(log n)       | 30.000             | 0,0001               | 100.000 | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:02:37 | Sequential Search                     | Brute Force                   | O(n)           | 0                  | 0,8278               | 100     | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:02:37 | MinMaks Brute Force + pindai          | Brute Force                   | O(n) lalu O(n) | 0                  | 1,5043               | 5       | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:02:37 | MinMaks Divide and Conquer + pindai   | Divide and Conquer            | O(n) lalu O(n) | 0                  | 1,8039               | 5       | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:02:37 | Binary Search batas pada data terurut | Decrease by a Constant Factor | O(log n)       | 0                  | 0,0001               | 100.000 | MATCH    |
+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
Tiga algoritma pertama berjalan pada array acak, Binary Search pada array terurut menurut waktu. MinMaks mencari data tertua dahulu: jika belum melewati batas, pindai berhenti.
````

### mahasiswa.nim · Menu 3 Sorting · N = 1.000.000

````text
BENCHMARK SORTING | Tabel mahasiswa | Kolom nim | N = 1.000.000

+----------------+------------------------+--------------+---------------+----------------------------+-----------------+----------+
| Algoritma      | Paradigma              | Kompleksitas | Space (teori) | Waktu (ms)                 | Memori Tambahan | Validasi |
+----------------+------------------------+--------------+---------------+----------------------------+-----------------+----------+
| Bubble Sort    | Brute Force            | O(n^2)       | O(1)          | ~6.841.840,0000 (estimasi) | -               | SKIP     |
| Selection Sort | Brute Force            | O(n^2)       | O(1)          | ~2.918.231,0000 (estimasi) | -               | SKIP     |
| Insertion Sort | Decrease by a Constant | O(n^2)       | O(1)          | ~1.638.806,0000 (estimasi) | -               | SKIP     |
| Merge Sort     | Divide and Conquer     | O(n log n)   | O(n)          | 541,2358                   | 4,00 MB         | VALID    |
| Quick Sort     | Divide and Conquer     | O(n log n)   | O(log n)      | 421,7645                   | 0,00 MB         | VALID    |
+----------------+------------------------+--------------+---------------+----------------------------+-----------------+----------+
Estimasi = waktu sampel 10.000 data x (N / 10.000)^2, karena N > 100.000.
Memori Tambahan = selisih memori terpakai (Runtime) sebelum dan sesudah sorting, bersifat estimasi karena dipengaruhi Garbage Collector.
````

### mahasiswa.nim · Menu 4 Searching · N = 1.000.000

````text
BENCHMARK SEARCHING | Tabel mahasiswa | Kolom nim | N = 1.000.000
Target Best    : V4723355
Target Average : S9524186
Target Worst   : ~TIDAK_ADA
Target Best Binary : K9916861

+-----------------------------+-------------------+-------------------------------+--------------+---------+----------------------+---------+----------+
| Skenario                    | Algoritma         | Paradigma                     | Kompleksitas | Indeks  | Rata-rata Waktu (ms) | Ulangan | Validasi |
+-----------------------------+-------------------+-------------------------------+--------------+---------+----------------------+---------+----------+
| Best (indeks pertama)       | Sequential Search | Brute Force                   | O(n)         | 0       | 0,0000               | 100.000 | MATCH    |
| Best (indeks pertama)       | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 975.909 | 0,0001               | 100.000 | MATCH    |
| Best (indeks pertama)       | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 975.909 | 0,0001               | 100.000 | MATCH    |
| Average (acak)              | Sequential Search | Brute Force                   | O(n)         | 427.255 | 9,2017               | 100     | MATCH    |
| Average (acak)              | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 861.491 | 0,0001               | 100.000 | MATCH    |
| Average (acak)              | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 861.491 | 0,0001               | 100.000 | MATCH    |
| Worst (tidak ditemukan)     | Sequential Search | Brute Force                   | O(n)         | -1      | 7,9778               | 100     | MATCH    |
| Worst (tidak ditemukan)     | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | -1      | 0,0000               | 100.000 | MATCH    |
| Worst (tidak ditemukan)     | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | -1      | 0,0000               | 100.000 | MATCH    |
| Best Binary (elemen tengah) | Sequential Search | Brute Force                   | O(n)         | 172.497 | 1,5495               | 100     | MATCH    |
| Best Binary (elemen tengah) | Binary Iteratif   | Decrease by a Constant Factor | O(log n)     | 499.999 | 0,0000               | 100.000 | MATCH    |
| Best Binary (elemen tengah) | Binary Rekursif   | Decrease by a Constant Factor | O(log n)     | 499.999 | 0,0000               | 100.000 | MATCH    |
+-----------------------------+-------------------+-------------------------------+--------------+---------+----------------------+---------+----------+
Sequential Search berjalan pada array acak, Binary Search pada array hasil Merge Sort. Indeks -1 berarti tidak ditemukan.
Waktu adalah rata-rata dari sejumlah ulangan karena satu kali pencarian terlalu singkat untuk diukur.
````

### mahasiswa.nim · Menu 5 MinMaks · N = 1.000.000

````text
BENCHMARK MINMAKS | Tabel mahasiswa | Kolom nim | N = 1.000.000

+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
| Metode                     | Paradigma          | Min      | Maks     | Perbandingan (aktual) | Perbandingan (teori) | Waktu rata-rata (ms) | Validasi |
+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
| MinMaks Brute Force        | Brute Force        | A0114107 | V9925953 | 1.999.998             | 1.999.998 (2n-2)     | 14,9324              | MATCH    |
| MinMaks Divide and Conquer | Divide and Conquer | A0114107 | V9925953 | 1.499.998             | 1.499.998 (3n/2-2)   | 25,4680              | MATCH    |
| Maximum Element Search     | Brute Force        | -        | V9925953 | 999.999               | 999.999 (n-1)        | 9,8677               | MATCH    |
+----------------------------+--------------------+----------+----------+-----------------------+----------------------+----------------------+----------+
Divide and Conquer menghemat 500.000 perbandingan (25,00%) dibanding Brute Force. Waktu rata-rata dari 5 ulangan.
````

### mahasiswa.nim · Menu 7 Pencarian awalan · N = 1.000.000

````text
BENCHMARK PENCARIAN AWALAN | Tabel mahasiswa | Kolom nim | N = 1.000.000

+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
| Skenario         | Pola      | Algoritma                                | Paradigma                     | Kompleksitas     | Jumlah cocok | Rata-rata Waktu (ms) | Ulangan | Validasi |
+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
| Awalan pendek    | S9        | Sequential Search                        | Brute Force                   | O(n*p)           | 4.462        | 11,7192              | 100     | MATCH    |
| Awalan pendek    | S9        | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 4.462        | 34,1656              | 100     | MATCH    |
| Awalan pendek    | S9        | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 4.462        | 0,0238               | 100     | MATCH    |
| Awalan pendek    | S9        | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 4.462        | 0,0217               | 100     | MATCH    |
| Awalan pendek    | S9        | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 4.462        | 0,0001               | 100.000 | MATCH    |
| Awalan panjang   | S95241    | Sequential Search                        | Brute Force                   | O(n*p)           | 3            | 12,1738              | 100     | MATCH    |
| Awalan panjang   | S95241    | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 3            | 23,9509              | 100     | MATCH    |
| Awalan panjang   | S95241    | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 3            | 0,0001               | 100     | MATCH    |
| Awalan panjang   | S95241    | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 3            | 0,0003               | 100     | MATCH    |
| Awalan panjang   | S95241    | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 3            | 0,0001               | 100.000 | MATCH    |
| Awalan tidak ada | V9925953~ | Sequential Search                        | Brute Force                   | O(n*p)           | 0            | 9,0606               | 100     | MATCH    |
| Awalan tidak ada | V9925953~ | Naive String Matching                    | Brute Force                   | O(n*L*p)         | 0            | 9,9398               | 100     | MATCH    |
| Awalan tidak ada | V9925953~ | Binary Search iteratif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 0            | 0,0001               | 100     | MATCH    |
| Awalan tidak ada | V9925953~ | Binary Search rekursif + perluas         | Decrease by a Constant Factor | O(p*(log n + k)) | 0            | 0,0002               | 100     | MATCH    |
| Awalan tidak ada | V9925953~ | Dua Binary Search (batas bawah dan atas) | Decrease by a Constant Factor | O(p*log n)       | 0            | 0,0001               | 100.000 | MATCH    |
+------------------+-----------+------------------------------------------+-------------------------------+------------------+--------------+----------------------+---------+----------+
p = panjang pola, L = panjang elemen, k = jumlah hasil. Dua algoritma pertama berjalan pada array acak, yang lain pada array hasil Merge Sort. Binary Search + perluas bergantung pada k.
````

### mahasiswa.nim · Menu 9 Deteksi duplikat · N = 1.000.000

````text
BENCHMARK DETEKSI DUPLIKAT | Tabel mahasiswa | Kolom nim | N = 1.000.000

+-----------------------------------+-------------------------------+----------------------+-------+----------------------------+-----------------+----------+
| Algoritma                         | Paradigma                     | Kompleksitas         | Hasil | Waktu (ms)                 | Memori Tambahan | Validasi |
+-----------------------------------+-------------------------------+----------------------+-------+----------------------------+-----------------+----------+
| Exhaustive Search (tiap pasangan) | Brute Force                   | O(n^2)               | -     | ~1.691.399,0000 (estimasi) | -               | SKIP     |
| Bubble Sort + cek tetangga        | Brute Force                   | O(n^2)               | -     | ~5.157.028,0000 (estimasi) | -               | SKIP     |
| Selection Sort + cek tetangga     | Brute Force                   | O(n^2)               | -     | ~1.872.116,0000 (estimasi) | -               | SKIP     |
| Insertion Sort + cek tetangga     | Decrease by a Constant        | O(n^2)               | -     | ~1.034.230,0000 (estimasi) | -               | SKIP     |
| Merge Sort + cek tetangga         | Divide and Conquer            | O(n log n)           | 0     | 398,3774                   | 8,00 MB         | MATCH    |
| Quick Sort + cek tetangga         | Divide and Conquer            | O(n log n) rata-rata | 0     | 401,2946                   | 4,00 MB         | MATCH    |
| Binary Search sisip terurut       | Decrease by a Constant Factor | O(n^2) karena geser  | -     | ~120.160,0000 (estimasi)   | -               | SKIP     |
+-----------------------------------+-------------------------------+----------------------+-------+----------------------------+-----------------+----------+
Estimasi = waktu sampel 10.000 data x rasio ukuran (kuadrat untuk satu larik, hasil kali kedua rasio untuk join), karena N > 100.000.
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### mahasiswa.nim · Menu 10 Sisip dan hapus · N = 1.000.000

````text
BENCHMARK SISIP 10 DATA KE KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 1.000.000

+--------------------------------------+-------------------------------+----------------------+------------------+------------+-----------------+----------+
| Algoritma                            | Paradigma                     | Kompleksitas         | Hasil            | Waktu (ms) | Memori Tambahan | Validasi |
+--------------------------------------+-------------------------------+----------------------+------------------+------------+-----------------+----------+
| Insertion Sort (cari linear + geser) | Decrease by a Constant        | O(n) per sisip       | 1.000.010 elemen | 131,2131   | 4,00 MB         | MATCH    |
| Binary Search (cari posisi + geser)  | Decrease by a Constant Factor | O(n) per sisip       | 1.000.010 elemen | 20,0928    | 4,70 MB         | MATCH    |
| Tambah di akhir + Merge Sort ulang   | Divide and Conquer            | O(n log n) per sisip | 1.000.010 elemen | 2.121,1601 | 52,00 MB        | MATCH    |
| Tambah di akhir + Quick Sort ulang   | Divide and Conquer            | O(n log n) per sisip | 1.000.010 elemen | 1.874,3740 | 44,00 MB        | MATCH    |
+--------------------------------------+-------------------------------+----------------------+------------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.

BENCHMARK HAPUS 10 DATA DARI KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 1.000.000

+---------------------------+-------------------------------+----------------+----------------+------------+-----------------+----------+
| Algoritma                 | Paradigma                     | Kompleksitas   | Hasil          | Waktu (ms) | Memori Tambahan | Validasi |
+---------------------------+-------------------------------+----------------+----------------+------------+-----------------+----------+
| Sequential Search + geser | Brute Force                   | O(n) per hapus | 999.990 elemen | 108,0463   | 8,00 MB         | MATCH    |
| Binary Search + geser     | Decrease by a Constant Factor | O(n) per hapus | 999.990 elemen | 11,3488    | 8,00 MB         | MATCH    |
+---------------------------+-------------------------------+----------------+----------------+------------+-----------------+----------+
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
Waktu total untuk 10 operasi, sudah termasuk penyalinan array awal yang sama untuk semua calon.
````

### mahasiswa.nim · Menu 11 Gabung data baru · N = 1.000.000

````text
BENCHMARK GABUNG 1000 DATA BARU KE KOLEKSI TERURUT | Tabel mahasiswa | Kolom nim | N = 1.000.000

+------------------------------------------+-------------------------------+----------------------+------------------+----------------------------+-----------------+----------+
| Algoritma                                | Paradigma                     | Kompleksitas         | Hasil            | Waktu (ms)                 | Memori Tambahan | Validasi |
+------------------------------------------+-------------------------------+----------------------+------------------+----------------------------+-----------------+----------+
| Tambah semua + Bubble Sort               | Brute Force                   | O(n^2)               | -                | ~9.792.578,0000 (estimasi) | -               | SKIP     |
| Tambah semua + Selection Sort            | Brute Force                   | O(n^2)               | -                | ~4.285.100,0000 (estimasi) | -               | SKIP     |
| Tambah semua + Insertion Sort            | Decrease by a Constant        | O(n*k)               | 1.001.000 elemen | 15.275,1606                | 4,30 MB         | MATCH    |
| Tambah semua + Merge Sort                | Divide and Conquer            | O(n log n)           | 1.001.000 elemen | 299,5873                   | 8,00 MB         | MATCH    |
| Tambah semua + Quick Sort                | Divide and Conquer            | O(n log n) rata-rata | 1.001.000 elemen | 277,2548                   | 4,00 MB         | MATCH    |
| Merge Sort data baru + gabung dua daftar | Divide and Conquer            | O(k log k + n)       | 1.001.000 elemen | 51,9645                    | 5,00 MB         | MATCH    |
| Sisip satu per satu (Insertion Sort)     | Decrease by a Constant        | O(n*k)               | 1.001.000 elemen | 15.412,8022                | 6,00 MB         | MATCH    |
| Sisip satu per satu (Binary Search)      | Decrease by a Constant Factor | O(n*k)               | 1.001.000 elemen | 926,9020                   | 4,00 MB         | MATCH    |
+------------------------------------------+-------------------------------+----------------------+------------------+----------------------------+-----------------+----------+
Estimasi = waktu sampel 10.000 data x rasio ukuran (kuadrat untuk satu larik, hasil kali kedua rasio untuk join), karena N > 100.000.
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### log_presensi.waktu_masuk · Menu 3 Sorting · N = 1.000.000

````text
BENCHMARK SORTING | Tabel log_presensi | Kolom waktu_masuk | N = 1.000.000

+----------------+------------------------+--------------+---------------+----------------------------+-----------------+----------+
| Algoritma      | Paradigma              | Kompleksitas | Space (teori) | Waktu (ms)                 | Memori Tambahan | Validasi |
+----------------+------------------------+--------------+---------------+----------------------------+-----------------+----------+
| Bubble Sort    | Brute Force            | O(n^2)       | O(1)          | ~5.471.613,0000 (estimasi) | -               | SKIP     |
| Selection Sort | Brute Force            | O(n^2)       | O(1)          | ~4.231.513,0000 (estimasi) | -               | SKIP     |
| Insertion Sort | Decrease by a Constant | O(n^2)       | O(1)          | ~2.181.835,0000 (estimasi) | -               | SKIP     |
| Merge Sort     | Divide and Conquer     | O(n log n)   | O(n)          | 480,5943                   | 4,00 MB         | VALID    |
| Quick Sort     | Divide and Conquer     | O(n log n)   | O(log n)      | 473,5462                   | 0,00 MB         | VALID    |
+----------------+------------------------+--------------+---------------+----------------------------+-----------------+----------+
Estimasi = waktu sampel 10.000 data x (N / 10.000)^2, karena N > 100.000.
Memori Tambahan = selisih memori terpakai (Runtime) sebelum dan sesudah sorting, bersifat estimasi karena dipengaruhi Garbage Collector.
````

### log_presensi.nim · Menu 9 Deteksi duplikat · N = 1.000.000

````text
BENCHMARK DETEKSI DUPLIKAT | Tabel log_presensi | Kolom nim | N = 1.000.000

+-----------------------------------+-------------------------------+----------------------+---------+----------------------------+-----------------+----------+
| Algoritma                         | Paradigma                     | Kompleksitas         | Hasil   | Waktu (ms)                 | Memori Tambahan | Validasi |
+-----------------------------------+-------------------------------+----------------------+---------+----------------------------+-----------------+----------+
| Exhaustive Search (tiap pasangan) | Brute Force                   | O(n^2)               | -       | ~2.150.320,0000 (estimasi) | -               | SKIP     |
| Bubble Sort + cek tetangga        | Brute Force                   | O(n^2)               | -       | ~5.937.949,0000 (estimasi) | -               | SKIP     |
| Selection Sort + cek tetangga     | Brute Force                   | O(n^2)               | -       | ~2.126.240,0000 (estimasi) | -               | SKIP     |
| Insertion Sort + cek tetangga     | Decrease by a Constant        | O(n^2)               | -       | ~1.044.715,0000 (estimasi) | -               | SKIP     |
| Merge Sort + cek tetangga         | Divide and Conquer            | O(n log n)           | 567.937 | 410,1336                   | 9,00 MB         | MATCH    |
| Quick Sort + cek tetangga         | Divide and Conquer            | O(n log n) rata-rata | 567.937 | 419,6463                   | 5,00 MB         | MATCH    |
| Binary Search sisip terurut       | Decrease by a Constant Factor | O(n^2) karena geser  | -       | ~158.659,0000 (estimasi)   | -               | SKIP     |
+-----------------------------------+-------------------------------+----------------------+---------+----------------------------+-----------------+----------+
Estimasi = waktu sampel 10.000 data x rasio ukuran (kuadrat untuk satu larik, hasil kali kedua rasio untuk join), karena N > 100.000.
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
````

### log_presensi.nim x mahasiswa.nim · Menu 8 Join · N = 1.000.000

````text
BENCHMARK JOIN (A x B pada NIM) | A: log_presensi.nim N = 1.000.000 | B: mahasiswa.nim N = 1.000.000

+--------------------------------------+-------------------------------+----------------------+---------+----------------------------+-----------------+----------+
| Algoritma                            | Paradigma                     | Kompleksitas         | Hasil   | Waktu (ms)                 | Memori Tambahan | Validasi |
+--------------------------------------+-------------------------------+----------------------+---------+----------------------------+-----------------+----------+
| Exhaustive Search (dua loop penuh)   | Brute Force                   | O(n*m)               | -       | ~4.280.812,0000 (estimasi) | -               | SKIP     |
| Sequential Search per baris          | Brute Force                   | O(n*m)               | -       | ~4.853.732,0000 (estimasi) | -               | SKIP     |
| Merge Sort + dua penunjuk            | Divide and Conquer            | O(n log n + m log m) | 999.984 | 823,6088                   | 18,00 MB        | MATCH    |
| Merge Sort + Binary Search per baris | Decrease by a Constant Factor | O(m log m + n log m) | 999.984 | 898,7918                   | 9,00 MB         | MATCH    |
+--------------------------------------+-------------------------------+----------------------+---------+----------------------------+-----------------+----------+
Estimasi = waktu sampel 10.000 data x rasio ukuran (kuadrat untuk satu larik, hasil kali kedua rasio untuk join), karena N > 100.000.
Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector. Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.
Waktu Merge Sort ikut dihitung pada dua algoritma terakhir karena pengurutan bagian dari operasi join.
````

### log_presensi.waktu_masuk · Menu 12 Pindai kedaluwarsa · N = 1.000.000

````text
BENCHMARK PINDAI KEDALUWARSA | Tabel log_presensi | Kolom waktu_masuk | N = 1.000.000

+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
| Skenario                    | Batas waktu         | Algoritma                             | Paradigma                     | Kompleksitas   | Jumlah kedaluwarsa | Rata-rata Waktu (ms) | Ulangan | Validasi |
+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
| Target 30% data kedaluwarsa | 2025-07-19 16:35:14 | Sequential Search                     | Brute Force                   | O(n)           | 300.000            | 27,8258              | 100     | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-19 16:35:14 | MinMaks Brute Force + pindai          | Brute Force                   | O(n) lalu O(n) | 300.000            | 74,6649              | 5       | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-19 16:35:14 | MinMaks Divide and Conquer + pindai   | Divide and Conquer            | O(n) lalu O(n) | 300.000            | 69,0838              | 5       | MATCH    |
| Target 30% data kedaluwarsa | 2025-07-19 16:35:14 | Binary Search batas pada data terurut | Decrease by a Constant Factor | O(log n)       | 300.000            | 0,0001               | 100.000 | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:01:02 | Sequential Search                     | Brute Force                   | O(n)           | 0                  | 30,1950              | 100     | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:01:02 | MinMaks Brute Force + pindai          | Brute Force                   | O(n) lalu O(n) | 0                  | 46,8277              | 5       | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:01:02 | MinMaks Divide and Conquer + pindai   | Divide and Conquer            | O(n) lalu O(n) | 0                  | 41,5504              | 5       | MATCH    |
| Tidak ada yang kedaluwarsa  | 2025-01-01 07:01:02 | Binary Search batas pada data terurut | Decrease by a Constant Factor | O(log n)       | 0                  | 0,0001               | 100.000 | MATCH    |
+-----------------------------+---------------------+---------------------------------------+-------------------------------+----------------+--------------------+----------------------+---------+----------+
Tiga algoritma pertama berjalan pada array acak, Binary Search pada array terurut menurut waktu. MinMaks mencari data tertua dahulu: jika belum melewati batas, pindai berhenti.
````

## Anomali

Jumlah kata MISMATCH di seluruh berkas mentah (termasuk uji asap) = 0.

Selisih waktu ditandai apabila dua waktu berbeda sedikitnya 5 kali lipat dan sedikitnya 1 ms. Nilai di bawah disalin dari tabel.

- [mahasiswa_nim_menu-10_N-100000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-10_N-100000_eksekusi-1.txt) / [mahasiswa_nim_menu-10_N-100000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-10_N-100000_eksekusi-2.txt) BENCHMARK SISIP 10 DATA KE KOLEKSI TERURUT / Binary Search (cari posisi + geser) (ms) `4,7655` / `0,3445`.
- [mahasiswa_nim_menu-11_N-1000000_eksekusi-1.txt](mentah/mahasiswa_nim_menu-11_N-1000000_eksekusi-1.txt) / [mahasiswa_nim_menu-11_N-1000000_eksekusi-2.txt](mentah/mahasiswa_nim_menu-11_N-1000000_eksekusi-2.txt) BENCHMARK GABUNG 1000 DATA BARU KE KOLEKSI TERURUT / Sisip satu per satu (Binary Search) (ms) `68,9432` / `926,9020`.
