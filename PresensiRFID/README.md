<p align="center">
  <img width="360" height="339" alt="pngwing com" src="https://github.com/user-attachments/assets/124c3323-5f17-43e6-b871-f986033feba4">
</p>

# Kita Hadir

Kita Hadir adalah aplikasi presensi RFID dengan pembaca ESP32, servlet Java di Tomcat, dan penyimpanan MySQL. Proyek ini menggunakan hasil `BenchmarkDAA` untuk memilih algoritma pengolahan data presensi di memori.

## Layanan aplikasi

| Layanan | Cara kerja |
| --- | --- |
| Login dosen | Cocokkan email dan hash kata sandi lewat `POST /api/login`. `GET /api/me` membaca sesi dan `POST /api/logout` mengakhirinya. |
| Tap RFID | ESP32 mengirim UID dan ID ruangan ke `POST /proses_rfid`. Tap pertama mencatat masuk, tap berikutnya di ruangan yang sama mencatat keluar, dan tap di ruangan lain ditolak selama kunjungan masih aktif. Kartu baru ditampung untuk penautan. |
| Input manual masuk dan keluar | Formulir mencari NIM persis untuk mengisi nama dan kelas yang sudah tersimpan. `POST /api/masuk` menerima identitas, ruangan, dan UID opsional. `POST /api/keluar` memindahkan kunjungan aktif ke riwayat berdasarkan NIM. |
| Tautkan kartu | Dosen mengambil UID tap terbaru yang berumur paling lama 60 detik melalui `GET /api/kartu`, lalu menautkannya ke NIM melalui `POST /api/kartu`. UID yang dipakai mahasiswa lain ditolak. |
| Dashboard dan daftar aktif | `GET /api/data` memperbarui penghuni per ruangan, total mahasiswa, dosen, riwayat, dan tap sejak aplikasi dinyalakan. Browser mengambil data setiap tiga detik saat sesi aktif. Daftar peserta tiap ruangan dapat dicari dan diurutkan di browser. |
| Tabel riwayat, mahasiswa, dan dosen | `GET /api/tabel` menyediakan pencarian awalan, pencarian ID log persis, pengurutan naik atau turun, serta navigasi halaman dengan maksimal 20 baris per halaman. |
| Impor CSV | `POST /api/impor` menerima berkas UTF-8 maksimal 2 MB, dengan header `NIM,Nama,Kelas,UID` dan kolom UID opsional. Untuk NIM berulang, identitas terakhir dan UID valid terakhir dipertimbangkan. UID kosong mempertahankan kartu lama. Konflik UID dilaporkan dan identitas tetap diproses. |
| Ekspor CSV | `GET /api/ekspor?ruangan=17` atau `?ruangan=LAB` mengunduh peserta aktif per ruangan dalam urutan NIM. Berkas UTF-8 bernama `data_hadir_<id_ruangan>.csv` tetap berisi header saat ruangan kosong. |
| Pembersih otomatis | Setiap 10 menit pembersih menutup kunjungan yang sudah berlangsung lebih dari 12 jam dan memasukkannya ke riwayat. |
| Status dan catatan server | `GET /api/status` memberikan total tap dan status pembersih. `GET /api/catatan` mengembalikan hingga 50 kejadian terakhir dari `catatan_presensi.txt`. Kedua endpoint memerlukan sesi dosen. |

## Pemilihan algoritma

| Masalah | Kandidat yang dibandingkan | Algoritma terpilih | Hasil benchmark | Alasan pemilihan |
| --- | --- | --- | --- | --- |
| **M1** Cari satu kunci | Sequential Search, Binary Search iteratif dan rekursif | Binary Search iteratif | 0,0001 ms dibandingkan 9,2 ms untuk Sequential Search pada 1 juta data, skenario kunci acak | Pencarian pada indeks terurut membutuhkan O(log n). Versi iteratif tidak memerlukan pemanggilan rekursif. |
| **M2** Cari awalan | Sequential Search, Naive String Matching, Binary Search iteratif atau rekursif lalu perluas kecocokan, dua Binary Search | Dua Binary Search untuk batas bawah dan batas atas | 0,0001 ms pada tiga skenario awalan di eksekusi kedua dengan 1 juta NIM | Penentuan kedua batas tetap O(log n) dalam jumlah baris. Penyalinan k baris yang cocok membutuhkan tambahan O(k). |
| **M3** Urutkan data | Bubble Sort, Selection Sort, Insertion Sort, Merge Sort, Quick Sort | Merge Sort | Quick Sort sekitar 22% lebih cepat pada 1 juta NIM, 421,8 ms dibandingkan 541,2 ms untuk Merge Sort | Merge Sort stabil dan menjamin O(n log n) pada kasus terburuk. Stabilitas menjaga urutan relatif baris yang bernilai sama. |
| **M4** Gabungkan log atau kunjungan dengan identitas | Exhaustive Search, Sequential Search per baris, Merge Sort + dua penunjuk, Merge Sort + Binary Search per baris | Merge Sort + Binary Search per baris | Sekitar 9 MB dibandingkan 18 MB untuk dua penunjuk | Indeks hasil Merge Sort bisa digunakan ulang. Untuk n baris dan m baris referensi, biayanya O(m log m) membangun indeks lalu O(n log m) untuk pencocokan. |
| **M5** Cek duplikat | Satu kunci memakai kandidat M1. Batch membandingkan tiap pasangan, empat algoritma urut dengan cek tetangga, dan Binary Search dengan sisip terurut | Binary Search untuk satu kunci. Merge Sort + cek tetangga untuk batch | Satu kunci memakai hasil M1. Pada batch 1 juta NIM, Merge Sort + cek tetangga 398,4 ms dan Quick Sort + cek tetangga 401,3 ms pada eksekusi kedua | Satu UID diperiksa dalam O(log n) pada indeks siap pakai. Untuk batch, pengurutan O(n log n) menempatkan kunci yang sama bersebelahan, lalu cukup dipindai dalam O(n). |
| **M6** Sisip pada array terurut | Cari linear + geser, Binary Search + geser, tambah di akhir lalu urut ulang dengan Merge Sort atau Quick Sort | Binary Search + geser | 20 ms, dibandingkan 131 ms untuk cari linear + geser dan 2.121 ms untuk tambah lalu Merge Sort ulang | Temukan posisi dalam O(log n), lalu salin dan geser O(n). |
| **M7** Hapus dari array terurut | Sequential Search + geser, Binary Search + geser | Binary Search + geser | 11 ms dibandingkan 108 ms untuk Sequential Search + geser | Temukan kunci dalam O(log n), lalu salin dan geser O(n). |
| **M8** Gabungkan data baru secara batch | Tambah semua lalu urut ulang, sisip satu per satu dengan pencarian linear atau Binary Search, urutkan data baru lalu gabung | Merge Sort data baru + gabung dua daftar terurut | 52 ms dibandingkan 927 ms untuk sisip satu per satu dengan Binary Search pada eksekusi kedua | Urutkan m baris baru dalam O(m log m) lalu gabungkan dengan n baris lama dalam O(n + m). Perkiraan titik temu di 1 juta data sekitar 25 sampai 50 baris. Kode memakai jalur batch mulai 32 perubahan. |
| **M9** Cari ID maksimum | MinMaks Brute Force, MinMaks Divide and Conquer, Maximum Element Search | Maximum Element Search | 9,9 ms dibandingkan 25,5 ms untuk MinMaks Divide and Conquer | Hanya ID terbesar yang dibutuhkan. Satu lintasan O(n) saat pemuatan log cukup untuk menentukan ID berikutnya. |
| **M11** Pindai kedaluwarsa | Sequential Search, dua metode MinMaks lalu pindai, Binary Search batas pada data terurut | Satu Binary Search batas pada indeks waktu masuk | 0,0001 ms dibandingkan sekitar 28 sampai 30 ms untuk Sequential Search pada skenario tanpa hasil kedaluwarsa | Setelah indeks siap, pencarian batas butuh O(log n). Aplikasi membentuk daftar k kunjungan yang melewati batas dalam O(k). |

## Letak algoritma di kode

| Layanan atau operasi | Berkas dan method |
| --- | --- |
| Login dosen (M1) | [LoginServlet.java](src/main/java/com/PresensiRFID/controller/LoginServlet.java) `doPost` dan [DataMemori.java](src/main/java/com/PresensiRFID/util/DataMemori.java) `cariEmail`. |
| Tap RFID (M1, M6, M7) | [AbsensiServlet.java](src/main/java/com/PresensiRFID/controller/AbsensiServlet.java) `proses` memanggil `DataMemori.cariUid` dan [Penyimpanan.java](src/main/java/com/PresensiRFID/util/Penyimpanan.java) `posisi`. `doPost` menerapkan `terapMasuk` atau `terapKeluar` setelah commit. |
| Masuk dan keluar manual (M1, M5, M6, M7) | [PresensiServlet.java](src/main/java/com/PresensiRFID/controller/PresensiServlet.java) `prosesMasuk` dan `prosesKeluar` memakai `DataMemori.cariNim`, `Penyimpanan.posisi`, dan `DataMemori.cariUid` bila UID diisi untuk masuk. |
| Penautan kartu (M1, M5, M6, M7) | [KartuServlet.java](src/main/java/com/PresensiRFID/controller/KartuServlet.java) `doPost` mencari NIM dan pemilik UID, lalu memakai `DataMemori.Tabel.ganti` untuk memperbarui salinan terurut. |
| Tabel mahasiswa, dosen, dan riwayat (M1, M2, M3) | [TabelServlet.java](src/main/java/com/PresensiRFID/controller/TabelServlet.java) `cariNimPersis` memakai `Searching.binaryIteratif`. `cariData` memakai `Searching.binary` untuk batas hasil, lalu `Sorting.mergeSort` jika hasil perlu diurutkan menurut kolom lain. |
| Dashboard dan ekspor (M4) | [DataServlet.java](src/main/java/com/PresensiRFID/controller/DataServlet.java) `doGet` mencocokkan penghuni dengan NIM dari indeks mahasiswa. [BerkasServlet.java](src/main/java/com/PresensiRFID/controller/BerkasServlet.java) `ekspor` melakukan pencocokan yang sama untuk peserta dari indeks aktif menurut NIM. |
| Daftar aktif di browser | [index.html](src/main/webapp/index.html) `renderRuangan` memakai `mergeSort` saat ada pilihan urut. Untuk pencarian, `binarySearchSemua` mencari satu kecocokan lalu memperluas rentang jika kolom cari sama dengan kolom urut. `sequentialSearch` memindai daftar jika kolomnya berbeda atau urutan belum dipilih. |
| Riwayat dan ID log (M4, M9) | [DataMemori.java](src/main/java/com/PresensiRFID/util/DataMemori.java) `Tabel.baca` menghitung maksimum dengan `Math.max` saat membaca baris, lalu `gabungLog` mencari pasangan mahasiswa dan ruangan pada indeks terurut. `Penyimpanan.tulisKeluar` memakai maksimum tersimpan + 1. |
| Impor CSV (M5, M8) | [BerkasServlet.java](src/main/java/com/PresensiRFID/controller/BerkasServlet.java) `kelompokNim` dan `periksaKartu` mengurutkan dan memeriksa kunci yang bertetangga. `simpanMahasiswa` menyiapkan perubahan untuk `DataMemori.Tabel.terapkan` setelah commit. |
| Pemuatan awal dan cache (M3, M6, M7, M8) | `Penyimpanan.siap` mengurutkan indeks aktif per ruangan. `DataMemori.Tabel.terurut` mengurutkan salinan saat suatu kunci dan arah pertama kali diminta. [Koleksi.java](src/main/java/com/PresensiRFID/util/Koleksi.java) `sisip`, `hapus`, dan `gabung` memperbarui array terurut. |
| Pencarian dan pengurutan dasar (M1, M2, M3, M11) | [Searching.java](src/main/java/com/PresensiRFID/util/Searching.java) `binaryIteratif`, `binary`, dan `batasBawah`. [Sorting.java](src/main/java/com/PresensiRFID/util/Sorting.java) `mergeSort`. |
| Pembersihan otomatis (M11, M7) | [PembersihPresensi.java](src/main/java/com/PresensiRFID/util/PembersihPresensi.java) `bersihkan` memanggil `Penyimpanan.kedaluwarsa`, yang memakai `Searching.batasBawah`. `keluarkan` menerapkan `Penyimpanan.terapKeluar` setelah commit. |

## Arsitektur

- **Penyimpanan.** MySQL menyimpan data persisten. Setelah data dimuat, aplikasi memakai memori sebagai sumber untuk pencarian, pengurutan, join, cek duplikat, sisip, hapus, gabung, pencarian maksimum, dan pemilihan kunjungan kedaluwarsa. Saat aplikasi mulai, pemuat latar membaca mahasiswa, dosen, dan log. Indeks presensi aktif dibentuk saat `Penyimpanan.siap` pertama kali berhasil.
- **Penulisan.** Aplikasi menjalankan `INSERT`, `UPDATE`, atau `DELETE` biasa di MySQL, melakukan commit, lalu menerapkan perubahan ke memori. Pembaruan satu UID lewat `KartuServlet` memakai auto-commit sebelum mengganti baris di cache. Jika penulisan MySQL gagal sebelum commit, perubahan data itu tidak diterapkan ke memori.
- **Penguncian dan waktu.** `Penyimpanan.KUNCI` adalah `ReentrantLock` yang memastikan penulis bergiliran, menggantikan `SELECT ... FOR UPDATE`. `Penyimpanan.siap` mengambil jam MySQL sekali per masa jalan aplikasi. Waktu berikutnya dihitung dari selisih `System.nanoTime()`.
- **Cache terurut.** `DataMemori.Tabel.terurut` menyimpan salinan untuk setiap kunci dan arah urut. Presensi aktif memiliki dua indeks per ruangan, menurut NIM dan waktu masuk. Jalur impor batch menyaring baris lama yang diganti sebelum menggabungkan hasil. Perubahan nama lewat masuk manual atau impor mengosongkan cache riwayat agar dimuat kembali dengan nama terbaru.
- **Keterbatasan.** Perubahan SQL langsung di luar aplikasi tidak menyegarkan cache. Restart Tomcat untuk memuat ulang seluruh data. Pada 1 juta mahasiswa, tap pertama setelah aplikasi menyala dapat menunggu sekitar 0,5 detik bila indeks UID belum dibuat, karena indeks harus diurutkan sekali sebelum dipakai ulang.

## Ringkasan hasil benchmark

Pada data terurut, Binary Search mempercepat pencarian satu kunci, pencarian batas awalan, dan penentuan batas waktu. Merge Sort dipakai untuk stabilitas dan jaminan kasus terburuk. Penggabungan batch membatasi penyalinan dan pergeseran berulang pada impor. Pengukuran dilakukan pada ukuran 10 ribu, 100 ribu, dan 1 juta data. [Ringkasan pengujian](../hasil_benchmark/RINGKASAN.md)

- **Anomali JIT.** Pada menu 11 dengan 1 juta data, sisip satu per satu dengan Binary Search tercatat 68,9 ms pada eksekusi pertama dan 926,9 ms pada eksekusi kedua. Pada menu 10 dengan 100 ribu data, sisip dengan Binary Search tercatat 4,77 ms dan 0,34 ms. Perkiraan titik temu 25 sampai 50 baris diturunkan dari angka benchmark dan dapat bergeser antareksekusi.
- **Memori.** Kolom memori tambahan mengukur selisih memori terpakai dan dipengaruhi Garbage Collector (GC). Angka 9 MB dan 18 MB pada join merupakan estimasi dari pengukuran tersebut.
- **Ekstrapolasi.** Angka untuk kandidat kuadratik pada N = 1 juta adalah ekstrapolasi dari sampel 10 ribu. Tabel hasil mentah menandainya sebagai estimasi.

## Cara menjalankan

Langkah MySQL, Tomcat, dan ESP32 mengikuti README lama. Salinan kerja ini berisi aplikasi web dan Gradle Wrapper. Siapkan `DataBase/` untuk skema dan skrip, `deploy/tomcat/server.example.xml` untuk konfigurasi Tomcat, serta `Arduino/PresensiRFID/` untuk firmware dari distribusi lengkap proyek. Jalankan perintah berawalan `DataBase/` dari direktori yang memuat folder tersebut.

### Siapkan MySQL dan build WAR

1. Jalankan MySQL lokal. Untuk database baru, jalankan `mysql --host=127.0.0.1 --user=root --execute="source DataBase/Query.sql"`. Tambahkan `-p` jika akun MySQL memakai kata sandi. `Query.sql` menghapus dan membuat ulang enam tabel di `db_absensi`. Untuk database yang sudah dipakai, lanjutkan ke deploy WAR.
2. Buat akun dosen dengan `python DataBase/buat_akun_dosen.py`. Masukkan NIP, nama, email, dan kata sandi minimal 12 karakter. Skrip memakai hash SHA-256 yang dibaca saat login.
3. Gunakan JDK 21. Dari folder `PresensiRFID`, jalankan `.\gradlew.bat build test` di Windows dengan wrapper proyek (Gradle 9.6.1). Hasilnya ada di `build/libs/PresensiRFID.war`. Nama WAR menentukan context path `/PresensiRFID`.
4. MySQL bawaan berada di `localhost:3306/db_absensi`. Atur `KITAHADIR_DB_URL`, `KITAHADIR_DB_USER`, dan `KITAHADIR_DB_PASSWORD` pada lingkungan proses Tomcat jika instance berbeda. Contoh URL uji `jdbc:mysql://127.0.0.1:43306/db_absensi?useSSL=false&characterEncoding=UTF-8`. [Db.java](src/main/java/com/PresensiRFID/util/Db.java)

#### Seed pengujian

`DataBase/impor.bat` menjalankan `Query.sql` di sebelahnya dan lalu memuat empat berkas seed. Jalankan pada instance MySQL uji yang terpisah. Tetapkan `KITAHADIR_MYSQL_PORT` secara eksplisit, gunakan `KITAHADIR_SEED_DIR` jika seed ada di folder lain, dan periksa `Instance MySQL` sebelum mengetik `YA`. Skrip impor dan skrip akun mendukung `KITAHADIR_MYSQL_EXE`, `KITAHADIR_MYSQL_LOGIN_PATH`, serta pengaturan host, port, dan user lewat `KITAHADIR_MYSQL_HOST`, `KITAHADIR_MYSQL_PORT`, dan `KITAHADIR_MYSQL_USER`.

Untuk membuat seed kecil, jalankan `python DataBase/generate_seed.py 100 10 "folder-seed"` lalu `python DataBase/generate_log.py "folder-seed/seed_mahasiswa.sql" "folder-seed" 200`.

### Pasang WAR di Tomcat 11

1. Jalankan `ipconfig` dan catat IPv4 adapter yang satu jaringan dengan ESP32. Contoh berikut menggunakan `192.168.1.10`.
2. Gunakan `deploy/tomcat/server.example.xml` sebagai `%CATALINA_BASE%\conf\server.xml` pada instance khusus Kita Hadir. Untuk instance baru, salin dulu folder `conf` bawaan Tomcat. Cadangkan konfigurasi lama jika sudah ada. Ganti alamat listener ESP32 dengan IPv4 LAN, pertahankan `127.0.0.1:8081` sebagai origin web, lalu salin `PresensiRFID.war` ke `%CATALINA_BASE%\webapps-kitahadir`.
3. Pada Windows Firewall, izinkan TCP `8080` dari subnet ESP32 pada profil Private. Port LAN digunakan dalam jaringan lokal. Jika port reader diubah, samakan properti JVM `-Dkitahadir.reader.port=<port>` di `CATALINA_OPTS`, pengaturan firewall, dan `READER_BASE_URL`.
4. Isi token reader dan mulai Tomcat dari sesi PowerShell yang sama. Contoh berikut memakai `CATALINA_HOME` sebagai lokasi konfigurasi dan WAR saat `CATALINA_BASE` kosong.

   ```powershell
   $env:CATALINA_HOME = 'C:\path\ke\apache-tomcat-11'
   $env:KITAHADIR_READER_TOKEN = '<TOKEN_READER_ACAK>'
   & "$env:CATALINA_HOME\bin\catalina.bat" run
   ```

### Siapkan firmware ESP32

Gunakan Arduino ESP32 core 3.3.12 serta library `MFRC522` dan `LiquidCrystal_I2C`. Di `Arduino/PresensiRFID`, salin `ReaderConfig.example.h` menjadi `ReaderConfig.h`. Isi `WIFI_SSID`, `WIFI_PASSWORD`, dan `READER_BASE_URL` sesuai jaringan LAN. Samakan `READER_TOKEN` dengan `KITAHADIR_READER_TOKEN` di Tomcat. Buka `PresensiRFID.ino`, kompilasi, dan unggah.

Contoh `READER_BASE_URL` adalah `http://192.168.1.10:8080/PresensiRFID/`. Reader memakai ID ruangan `17` dan `LAB` dengan jeda 2,5 detik per kartu. Reader mengirim `POST /PresensiRFID/proses_rfid` beserta `X-Reader-Token` dan data formulir `uid` serta `id_ruangan`. Listener web pada port `8081` mengembalikan HTTP 404 untuk endpoint tap.

### Demo dashboard

Buka `http://127.0.0.1:8081/PresensiRFID/` dari PC server. Untuk demo dari luar LAN, jalankan `cloudflared tunnel --url http://127.0.0.1:8081` di terminal lain dan tambahkan `/PresensiRFID/` pada URL sementara yang ditampilkan. Login, tap kartu yang sudah tertaut, lalu periksa daftar aktif. Tap lagi setelah jeda dan periksa Riwayat. Untuk kartu baru, buka penautan dalam 60 detik setelah tap.
