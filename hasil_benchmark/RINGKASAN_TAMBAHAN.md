# Hasil benchmark tambahan DAA

## Lingkungan

- Waktu keluaran matriks 2026-12-10 15:32:37 +0700 sampai 2026-12-10 16:44:47 +0700.
- Java 21.0.12, Oracle GraalVM 21.0.12+7.1, target kompilasi Java 17 dan heap JVM 4 GiB. Build Gradle 9.9.2 berhasil untuk installDist dan test, tanpa source pengujian Java.
- Node v26.13.1, V8 14.6.202.34-node.40, heap maksimum 4 GiB dan GC eksplisit sebelum pengukuran sekali jalan.
- AMD Ryzen 5 5600, 6 inti dan 12 prosesor logis. RAM terpasang 16 GiB, Node melaporkan 17.099.001.856 byte.
- Windows 10 Pro 22H2, build 19045.7058.
- MySQL 8.0.30 dan Connector/J 8.4.0. Jumlah baris sesuai catatan lama, yakni 1.000.011 mahasiswa, 1.000.001 dosen, dan 2.000.004 log presensi.
- A, B, dan C memakai DataLoader lama untuk mengambil NIM mahasiswa dengan seed 12321. Nama dan kelas dicocokkan dengan NIM tersebut. UID dan email berasal dari MySQL. Waktu masuk fixture A dan perubahan uji B bersifat sintetis.
- Setiap sel memakai dua proses Java atau Node terpisah. Skrip hasil lama memakai satu JVM untuk dua eksekusi. Perbandingan dengan NIM lama memakai peringkat yang dilaporkan.
- Pengurutan, gabung, penyaringan, dan render memakai satu pengamatan per kandidat per eksekusi. Pencarian memvalidasi kandidat sebelum mengukur sejumlah ulangan. Pasangan waktu di bawah adalah eksekusi 1 / 2 dalam milidetik.

## Matriks

| Bagian | N | Menu | Eksekusi 1 | Eksekusi 2 |
| --- | --- | --- | --- | --- |
| A | 10.000 | 13 | [1](mentah/mahasiswa_nim_browser_menu-13_N-10000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_browser_menu-13_N-10000_eksekusi-2.txt) |
| B | 10.000 | 14 | [1](mentah/mahasiswa_nim_menu-14_N-10000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_menu-14_N-10000_eksekusi-2.txt) |
| C | 10.000 | 15 | [1](mentah/mahasiswa_nim_menu-15_N-10000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_menu-15_N-10000_eksekusi-2.txt) |
| D1 UID | 10.000 | 3 | [1](mentah/mahasiswa_uid_rfid_menu-03_N-10000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-03_N-10000_eksekusi-2.txt) |
| D1 Email | 10.000 | 3 | [1](mentah/dosen_email_menu-03_N-10000_eksekusi-1.txt) | [2](mentah/dosen_email_menu-03_N-10000_eksekusi-2.txt) |
| D2 UID | 10.000 | 4 | [1](mentah/mahasiswa_uid_rfid_menu-04_N-10000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-04_N-10000_eksekusi-2.txt) |
| D2 Email | 10.000 | 4 | [1](mentah/dosen_email_menu-04_N-10000_eksekusi-1.txt) | [2](mentah/dosen_email_menu-04_N-10000_eksekusi-2.txt) |
| D3 UID | 10.000 | 9 | [1](mentah/mahasiswa_uid_rfid_menu-09_N-10000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-09_N-10000_eksekusi-2.txt) |
| A | 100.000 | 13 | [1](mentah/mahasiswa_nim_browser_menu-13_N-100000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_browser_menu-13_N-100000_eksekusi-2.txt) |
| B | 100.000 | 14 | [1](mentah/mahasiswa_nim_menu-14_N-100000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_menu-14_N-100000_eksekusi-2.txt) |
| C | 100.000 | 15 | [1](mentah/mahasiswa_nim_menu-15_N-100000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_menu-15_N-100000_eksekusi-2.txt) |
| D1 UID | 100.000 | 3 | [1](mentah/mahasiswa_uid_rfid_menu-03_N-100000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-03_N-100000_eksekusi-2.txt) |
| D1 Email | 100.000 | 3 | [1](mentah/dosen_email_menu-03_N-100000_eksekusi-1.txt) | [2](mentah/dosen_email_menu-03_N-100000_eksekusi-2.txt) |
| D2 UID | 100.000 | 4 | [1](mentah/mahasiswa_uid_rfid_menu-04_N-100000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-04_N-100000_eksekusi-2.txt) |
| D2 Email | 100.000 | 4 | [1](mentah/dosen_email_menu-04_N-100000_eksekusi-1.txt) | [2](mentah/dosen_email_menu-04_N-100000_eksekusi-2.txt) |
| D3 UID | 100.000 | 9 | [1](mentah/mahasiswa_uid_rfid_menu-09_N-100000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-09_N-100000_eksekusi-2.txt) |
| A | 1.000.000 | 13 | [1](mentah/mahasiswa_nim_browser_menu-13_N-1000000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_browser_menu-13_N-1000000_eksekusi-2.txt) |
| B | 1.000.000 | 14 | [1](mentah/mahasiswa_nim_menu-14_N-1000000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_menu-14_N-1000000_eksekusi-2.txt) |
| C | 1.000.000 | 15 | [1](mentah/mahasiswa_nim_menu-15_N-1000000_eksekusi-1.txt) | [2](mentah/mahasiswa_nim_menu-15_N-1000000_eksekusi-2.txt) |
| D1 UID | 1.000.000 | 3 | [1](mentah/mahasiswa_uid_rfid_menu-03_N-1000000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-03_N-1000000_eksekusi-2.txt) |
| D1 Email | 1.000.000 | 3 | [1](mentah/dosen_email_menu-03_N-1000000_eksekusi-1.txt) | [2](mentah/dosen_email_menu-03_N-1000000_eksekusi-2.txt) |
| D2 UID | 1.000.000 | 4 | [1](mentah/mahasiswa_uid_rfid_menu-04_N-1000000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-04_N-1000000_eksekusi-2.txt) |
| D2 Email | 1.000.000 | 4 | [1](mentah/dosen_email_menu-04_N-1000000_eksekusi-1.txt) | [2](mentah/dosen_email_menu-04_N-1000000_eksekusi-2.txt) |
| D3 UID | 1.000.000 | 9 | [1](mentah/mahasiswa_uid_rfid_menu-09_N-1000000_eksekusi-1.txt) | [2](mentah/mahasiswa_uid_rfid_menu-09_N-1000000_eksekusi-2.txt) |

Sebanyak 48 proses menghasilkan tabel lengkap. Estimasi dari sampel ditandai dan dikeluarkan dari pemilihan pemenang terukur.

## A. Algoritma browser

### A1. Pengurutan

| N | Algoritma | Waktu 1 / 2 (ms) | Tercepat pada eksekusi |
| --- | --- | --- | --- |
| 10.000 | Bubble Sort | 1.852,6910 / 1.975,5823 | - |
| 10.000 | Selection Sort | 1.660,2892 / 1.714,8681 | - |
| 10.000 | Insertion Sort | 1.047,4597 / 1.056,5860 | - |
| 10.000 | Quick Sort | 12,4279 / 9,3679 | - |
| 10.000 | Merge Sort array bantu | 363,3662 / 6,0957 | 2 |
| 10.000 | Merge Sort index.html | 7,4003 / 7,6552 | 1 |
| 100.000 | Bubble Sort | ~244.410,4100 (estimasi) / ~199.502,1600 (estimasi) | - |
| 100.000 | Selection Sort | ~191.842,3100 (estimasi) / ~167.817,9800 (estimasi) | - |
| 100.000 | Insertion Sort | ~120.169,6700 (estimasi) / ~106.567,5300 (estimasi) | - |
| 100.000 | Quick Sort | 192,7478 / 203,7422 | - |
| 100.000 | Merge Sort array bantu | 158,6578 / 142,6045 | 2 |
| 100.000 | Merge Sort index.html | 157,9998 / 145,7511 | 1 |
| 1.000.000 | Bubble Sort | ~21.305.503,0000 (estimasi) / ~22.117.092,0000 (estimasi) | - |
| 1.000.000 | Selection Sort | ~18.230.138,0000 (estimasi) / ~18.995.634,0000 (estimasi) | - |
| 1.000.000 | Insertion Sort | ~11.568.793,0000 (estimasi) / ~11.758.298,0000 (estimasi) | - |
| 1.000.000 | Quick Sort | 2.923,2960 / 3.094,0135 | - |
| 1.000.000 | Merge Sort array bantu | 2.085,4621 / 2.017,9932 | 2 |
| 1.000.000 | Merge Sort index.html | 1.866,7378 / 2.496,3249 | 1 |

Tiga kandidat kuadratik pada 100.000 dan 1.000.000 memakai waktu sampel 10.000 × (N / 10.000)².

### A2. Pencarian awalan

| N | Skenario | Cocok | Sequential 1 / 2 (ms) | Perluas 1 / 2 (ms) | Dua batas 1 / 2 (ms) | Keunggulan rerata |
| --- | --- | --- | --- | --- | --- | --- |
| 10.000 | Awalan pendek (A9) | 133 | 0,3608 / 0,3893 | 0,0057 / 0,0056 | 0,0007 / 0,0007 | Dua batas 8,07× |
| 10.000 | Awalan panjang (A93243) | 1 | 0,3743 / 0,4123 | 0,0008 / 0,0008 | 0,0029 / 0,0007 | Perluas 2,25× |
| 10.000 | Awalan tidak ada (H3823191~) | 0 | 0,3183 / 0,3172 | 0,0006 / 0,0006 | 0,0004 / 0,0005 | Dua batas 1,33× |
| 100.000 | Awalan pendek (O3) | 460 | 26,0056 / 20,3633 | 0,0292 / 0,0205 | 0,0014 / 0,0024 | Dua batas 13,08× |
| 100.000 | Awalan panjang (O30156) | 2 | 23,4608 / 31,5353 | 0,0010 / 0,0014 | 0,0009 / 0,0011 | Dua batas 1,20× |
| 100.000 | Awalan tidak ada (V9925791~) | 0 | 19,2292 / 28,2082 | 0,0007 / 0,0008 | 0,0005 / 0,0006 | Dua batas 1,36× |
| 1.000.000 | Awalan pendek (S9) | 4.462 | 246,1197 / 251,3583 | 0,3609 / 0,3276 | 0,0057 / 0,0062 | Dua batas 57,86× |
| 1.000.000 | Awalan panjang (S95241) | 3 | 268,6446 / 268,0991 | 0,0019 / 0,0026 | 0,0011 / 0,0013 | Dua batas 1,87× |
| 1.000.000 | Awalan tidak ada (V9925953~) | 0 | 234,3746 / 256,6833 | 0,0008 / 0,0018 | 0,0008 / 0,0009 | Dua batas 1,53× |

Sequential Search dan Binary Search + perluas memakai 100 ulangan per eksekusi. Dua Binary Search memakai 100.000 ulangan. Semua kandidat memakai array terurut dan mengembalikan seluruh hasil. Kasus hasil sedikit atau nol sensitif terhadap pembulatan dan pemanasan.

Ketiga pola dan jumlah kecocokannya sama dengan menu 7 lama pada ketiga ukuran.

### A3. Render daftar ruangan

| N | Skenario dengan waktu masuk sintetis | Cocok | Waktu 1 / 2 (ms) | Di bawah 100 ms 1 / 2 |
| --- | --- | --- | --- | --- |
| 10.000 | Kolom sama (urut NIM, cari NIM) | 133 | 10,8253 / 8,7369 | Ya / Ya |
| 10.000 | Kolom berbeda (urut nama, cari NIM) | 133 | 12,9069 / 14,2256 | Ya / Ya |
| 100.000 | Kolom sama (urut NIM, cari NIM) | 460 | 122,8311 / 95,5282 | Tidak / Ya |
| 100.000 | Kolom berbeda (urut nama, cari NIM) | 460 | 197,0322 / 233,6950 | Tidak / Tidak |
| 1.000.000 | Kolom sama (urut NIM, cari NIM) | 4.462 | 2.603,7918 / 2.755,5106 | Tidak / Tidak |
| 1.000.000 | Kolom berbeda (urut nama, cari NIM) | 4.462 | 3.760,6343 / 4.153,0712 | Tidak / Tidak |

| Skenario | N terbesar di bawah 100 ms pada eksekusi 1 | Pada eksekusi 2 |
| --- | --- | --- |
| Kolom sama (urut NIM, cari NIM) | 10.000 | 100.000 |
| Kolom berbeda (urut nama, cari NIM) | 10.000 | 10.000 |

Pengamatan mencakup salin array, urut, cari, dan susun HTML pada satu render di Node. DOM, layout, paint, dan jaringan tidak diukur.

## B. Titik temu sisip satuan dan gabung batch

B1 hanya baris baru. B2 hanya baris diganti. B3 campuran, dengan satu tambahan baris baru pada k ganjil. Waktu mencakup data mentah dan satu cache NIM atau tiga cache NIM, nama, dan kelas. Sisip dan hapus masing-masing mengalokasikan array pada tiap pemanggilan yang berhasil.

| N | Cache | Skenario sintetis | k pertama 1 | k pertama 2 | k stabil dua eksekusi | Satuan k 32, 1 / 2 (ms) | Batch k 32, 1 / 2 (ms) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 10.000 | 1 | B1 | 1 | 1 | 50 | 0,5463 / 0,6729 | 0,6752 / 1,0918 |
| 10.000 | 1 | B2 | 75 | 500 | 500 | 0,7741 / 0,7716 | 2,9637 / 4,5903 |
| 10.000 | 1 | B3 | 200 | 500 | 500 | 0,3407 / 0,3366 | 3,0138 / 2,2240 |
| 10.000 | 3 | B1 | 50 | 50 | 50 | 0,5596 / 0,6505 | 0,6638 / 0,7360 |
| 10.000 | 3 | B2 | 100 | 75 | 200 | 1,1553 / 1,2022 | 3,9692 / 6,9022 |
| 10.000 | 3 | B3 | 200 | 200 | 200 | 0,7459 / 0,7969 | 4,6294 / 4,6255 |
| 100.000 | 1 | B1 | 50 | 75 | 75 | 5,0323 / 6,6103 | 8,7417 / 17,3362 |
| 100.000 | 1 | B2 | 200 | 200 | 200 | 4,6651 / 5,0759 | 29,4959 / 31,3005 |
| 100.000 | 1 | B3 | 200 | 500 | 500 | 2,9518 / 3,0081 | 26,6057 / 16,7898 |
| 100.000 | 3 | B1 | 100 | 75 | 200 | 5,3782 / 4,7484 | 15,7231 / 15,9469 |
| 100.000 | 3 | B2 | 200 | 200 | 200 | 12,5183 / 12,5502 | 72,1936 / 74,4702 |
| 100.000 | 3 | B3 | 500 | 500 | 500 | 10,3007 / 9,0034 | 92,6733 / 72,6851 |
| 1.000.000 | 1 | B1 | 32 | 32 | 32 | 148,0485 / 101,0469 | 95,6846 / 59,9035 |
| 1.000.000 | 1 | B2 | 100 | 100 | 100 | 107,4249 / 78,8196 | 369,1541 / 328,0365 |
| 1.000.000 | 1 | B3 | 200 | 200 | 200 | 86,4117 / 63,3126 | 379,0393 / 320,0496 |
| 1.000.000 | 3 | B1 | 50 | 50 | 50 | 173,9123 / 145,2203 | 208,3011 / 212,7039 |
| 1.000.000 | 3 | B2 | 200 | 100 | 200 | 281,5825 / 260,2528 | 907,6985 / 836,7616 |
| 1.000.000 | 3 | B3 | 200 | 200 | 200 | 227,3060 / 196,4064 | 897,5821 / 810,7982 |

**Rekomendasi ambang 500 perubahan**, 468 baris lebih tinggi dari 32. Ini nilai terkecil yang membuat batch menang pada kedua eksekusi untuk semua ukuran, skenario, jumlah cache, dan nilai k lebih besar yang diuji. Pada k = 32, batch menang 2 dari 36 pengukuran. Kemenangan pada titik temu pertama dapat berbalik pada k berikutnya.

| N pada sel pembatas | Cache | Skenario | Satuan di ambang 1 / 2 (ms) | Batch di ambang 1 / 2 (ms) |
| --- | --- | --- | --- | --- |
| 10.000 | 1 | B2 | 25,5985 / 25,9596 | 3,3073 / 4,4269 |
| 10.000 | 1 | B3 | 11,5088 / 15,1980 | 3,1605 / 2,7575 |
| 100.000 | 1 | B3 | 79,6263 / 94,1299 | 33,9454 / 42,8380 |
| 100.000 | 3 | B3 | 196,2246 / 191,5002 | 96,7185 / 92,0320 |

Semua nilai k, jumlah baris baru dan diganti, waktu, dan selisih memori tersedia di keluaran mentah menu 14.

## C. Penyaringan batch

| N | k | C1 Binary 1 / 2 (ms) | C2 Linear 1 / 2 (ms) | C3 Hapus 1 / 2 (ms) | C4 Dua penunjuk 1 / 2 (ms) | Tercepat terukur 1 / 2 |
| --- | --- | --- | --- | --- | --- | --- |
| 10.000 | 32 | 4,6263 / 5,0114 | 8,4866 / 20,8522 | 1,9277 / 1,9103 | 0,7633 / 1,0443 | C4 / C4 |
| 10.000 | 100 | 3,0539 / 3,8265 | 15,2744 / 22,7269 | 1,2092 / 1,7263 | 0,6625 / 0,8463 | C4 / C4 |
| 10.000 | 1.000 | 2,8519 / 2,6300 | 92,1388 / 53,8896 | 10,2910 / 9,7176 | 0,8959 / 0,6344 | C4 / C4 |
| 10.000 | 10.000 | 5,4984 / 2,7642 | 342,4003 / 325,1304 | 45,7527 / 40,4353 | 0,6769 / 0,5482 | C4 / C4 |
| 100.000 | 32 | 33,4766 / 29,7150 | 58,1015 / 50,0161 | 5,4374 / 5,4301 | 15,5410 / 13,0676 | C3 / C3 |
| 100.000 | 100 | 34,4694 / 22,8728 | 79,9747 / 76,0838 | 13,8069 / 11,5269 | 9,3354 / 9,3767 | C4 / C4 |
| 100.000 | 1.000 | 25,1941 / 21,5738 | 585,6655 / 552,0483 | 68,2138 / 61,7387 | 9,7803 / 7,5418 | C4 / C4 |
| 100.000 | 10.000 | 22,8611 / 27,2602 | 9.519,5983 / 9.227,5194 | 511,4491 / 481,4491 | 9,4868 / 6,3169 | C4 / C4 |
| 1.000.000 | 32 | 200,3871 / 190,3338 | ~628,7200 (estimasi) / ~624,3300 (estimasi) | ~177,1000 (estimasi) / ~191,2400 (estimasi) | 77,6255 / 73,6002 | C4 / C4 |
| 1.000.000 | 100 | 207,1604 / 205,9865 | ~526,0100 (estimasi) / ~572,3100 (estimasi) | ~74,3300 (estimasi) / ~69,8300 (estimasi) | 68,8890 / 69,1330 | C4 / C4 |
| 1.000.000 | 1.000 | 179,2100 / 179,5645 | ~4.395,1800 (estimasi) / ~4.883,0500 (estimasi) | ~1.101,9900 (estimasi) / ~1.103,0900 (estimasi) | 64,1131 / 64,0238 | C4 / C4 |
| 1.000.000 | 10.000 | 198,5654 / 203,0234 | ~62.417,6200 (estimasi) / ~70.805,9000 (estimasi) | ~7.459,0000 (estimasi) / ~7.495,0200 (estimasi) | 77,8150 / 75,6866 | C4 / C4 |

Jumlah kemenangan di 24 hasil per sel C3 2, C4 22. C4 berlaku untuk sumber yang terurut NIM. C2 dan C3 pada 1.000.000 memakai estimasi dari N sampel 10.000 dan k sampel maksimal 5.000, dengan pengali rasio N × rasio k. Penyusutan array pada C3 memengaruhi kesetaraan biaya sampel dengan data penuh.

## D. UID dan email

UID diambil dengan proyeksi aplikasi agar LIMIT mengakses baris mahasiswa, termasuk yang belum memiliki kartu. Pengurutan menganggap UID kosong sebagai teks kosong dan memakai NIM untuk memecah nilai sama. Email dibandingkan tanpa membedakan kapitalisasi. Data UID dan email berasal dari MySQL.

### D1. Pengurutan, menu 3

| N | Kolom | Algoritma | Waktu 1 / 2 (ms) |
| --- | --- | --- | --- |
| 10.000 | UID | Bubble Sort | 1.003,6469 / 1.033,5077 |
| 10.000 | UID | Selection Sort | 553,6355 / 567,8394 |
| 10.000 | UID | Insertion Sort | 385,9939 / 466,9528 |
| 10.000 | UID | Merge Sort | 4,8789 / 6,1914 |
| 10.000 | UID | Quick Sort | 5,5514 / 4,5153 |
| 10.000 | Email | Bubble Sort | 1.320,3465 / 1.229,4423 |
| 10.000 | Email | Selection Sort | 873,8950 / 874,4860 |
| 10.000 | Email | Insertion Sort | 378,0991 / 430,4013 |
| 10.000 | Email | Merge Sort | 5,2382 / 5,8686 |
| 10.000 | Email | Quick Sort | 8,2984 / 5,9467 |
| 100.000 | UID | Bubble Sort | 116.505,0531 / 124.681,1801 |
| 100.000 | UID | Selection Sort | 66.685,3284 / 71.001,0958 |
| 100.000 | UID | Insertion Sort | 30.664,1764 / 32.604,3835 |
| 100.000 | UID | Merge Sort | 55,9301 / 54,3888 |
| 100.000 | UID | Quick Sort | 51,7255 / 52,9624 |
| 100.000 | Email | Bubble Sort | 121.040,4433 / 117.707,6709 |
| 100.000 | Email | Selection Sort | 68.905,6430 / 67.640,5292 |
| 100.000 | Email | Insertion Sort | 26.118,3486 / 25.663,0140 |
| 100.000 | Email | Merge Sort | 53,3137 / 53,4999 |
| 100.000 | Email | Quick Sort | 56,4585 / 56,9191 |
| 1.000.000 | UID | Bubble Sort | ~12.837.901,0000 (estimasi) / ~13.117.143,0000 (estimasi) |
| 1.000.000 | UID | Selection Sort | ~6.943.537,0000 (estimasi) / ~7.061.622,0000 (estimasi) |
| 1.000.000 | UID | Insertion Sort | ~4.200.454,0000 (estimasi) / ~4.179.558,0000 (estimasi) |
| 1.000.000 | UID | Merge Sort | 884,1190 / 862,6539 |
| 1.000.000 | UID | Quick Sort | 977,4310 / 756,2451 |
| 1.000.000 | Email | Bubble Sort | ~13.407.250,0000 (estimasi) / ~13.082.498,0000 (estimasi) |
| 1.000.000 | Email | Selection Sort | ~5.534.756,0000 (estimasi) / ~5.542.811,0000 (estimasi) |
| 1.000.000 | Email | Insertion Sort | ~3.628.605,0000 (estimasi) / ~3.619.011,0000 (estimasi) |
| 1.000.000 | Email | Merge Sort | 891,9519 / 871,0934 |
| 1.000.000 | Email | Quick Sort | 1.020,1254 / 922,8642 |

| N | Kolom | Tercepat 1 | Tercepat 2 | NIM lama 1 · 2 |
| --- | --- | --- | --- | --- |
| 10.000 | UID | Merge Sort | Quick Sort | Quick Sort · Merge Sort |
| 10.000 | Email | Merge Sort | Merge Sort | Quick Sort · Merge Sort |
| 100.000 | UID | Quick Sort | Quick Sort | Merge Sort · Merge Sort |
| 100.000 | Email | Merge Sort | Merge Sort | Merge Sort · Merge Sort |
| 1.000.000 | UID | Merge Sort | Quick Sort | Quick Sort · Quick Sort |
| 1.000.000 | Email | Merge Sort | Merge Sort | Quick Sort · Quick Sort |

### D2. Pencarian satu kunci, menu 4

| N | Kolom | Skenario | Sequential 1 / 2 (ms) | Iteratif 1 / 2 (ms) | Rekursif 1 / 2 (ms) | Tercepat 1 · 2 |
| --- | --- | --- | --- | --- | --- | --- |
| 10.000 | UID | Best (awal) | 0,0000 / 0,0000 | 0,0002 / 0,0002 | 0,0002 / 0,0002 | Sequential Search · Sequential Search |
| 10.000 | UID | Average (acak) | 0,0920 / 0,1507 | 0,0001 / 0,0001 | 0,0001 / 0,0001 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 10.000 | UID | Worst (tidak ditemukan) | 0,4729 / 0,7602 | 0,0006 / 0,0002 | 0,0002 / 0,0002 | Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 10.000 | UID | Best Binary (tengah) | 0,2357 / 0,2804 | 0,0000 / 0,0000 | 0,0000 / 0,0000 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 10.000 | Email | Best (awal) | 0,0001 / 0,0001 | 0,0004 / 0,0004 | 0,0003 / 0,0004 | Sequential Search · Sequential Search |
| 10.000 | Email | Average (acak) | 0,2054 / 0,2377 | 0,0002 / 0,0003 | 0,0002 / 0,0004 | Binary Iteratif / Binary Rekursif · Binary Iteratif |
| 10.000 | Email | Worst (tidak ditemukan) | 0,4407 / 0,3568 | 0,0002 / 0,0002 | 0,0003 / 0,0004 | Binary Iteratif · Binary Iteratif |
| 10.000 | Email | Best Binary (tengah) | 0,0198 / 0,0348 | 0,0000 / 0,0001 | 0,0000 / 0,0001 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 100.000 | UID | Best (awal) | 0,0000 / 0,0000 | 0,0002 / 0,0002 | 0,0001 / 0,0002 | Sequential Search · Sequential Search |
| 100.000 | UID | Average (acak) | 0,4406 / 0,4431 | 0,0001 / 0,0001 | 0,0001 / 0,0001 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 100.000 | UID | Worst (tidak ditemukan) | 3,0459 / 2,3942 | 0,0001 / 0,0001 | 0,0002 / 0,0001 | Binary Iteratif · Binary Iteratif / Binary Rekursif |
| 100.000 | UID | Best Binary (tengah) | 1,2923 / 1,3166 | 0,0000 / 0,0000 | 0,0000 / 0,0000 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 100.000 | Email | Best (awal) | 0,0000 / 0,0000 | 0,0003 / 0,0003 | 0,0002 / 0,0002 | Sequential Search · Sequential Search |
| 100.000 | Email | Average (acak) | 0,4222 / 0,4100 | 0,0002 / 0,0002 | 0,0002 / 0,0002 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 100.000 | Email | Worst (tidak ditemukan) | 2,0989 / 1,9292 | 0,0002 / 0,0002 | 0,0002 / 0,0002 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 100.000 | Email | Best Binary (tengah) | 0,9646 / 0,9769 | 0,0000 / 0,0000 | 0,0000 / 0,0000 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 1.000.000 | UID | Best (awal) | 0,0000 / 0,0000 | 0,0003 / 0,0002 | 0,0003 / 0,0003 | Sequential Search · Sequential Search |
| 1.000.000 | UID | Average (acak) | 14,2112 / 14,4415 | 0,0001 / 0,0001 | 0,0001 / 0,0001 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 1.000.000 | UID | Worst (tidak ditemukan) | 38,3943 / 39,1766 | 0,0002 / 0,0002 | 0,0003 / 0,0003 | Binary Iteratif · Binary Iteratif |
| 1.000.000 | UID | Best Binary (tengah) | 28,1365 / 30,0564 | 0,0000 / 0,0000 | 0,0000 / 0,0000 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |
| 1.000.000 | Email | Best (awal) | 0,0001 / 0,0001 | 0,0002 / 0,0002 | 0,0003 / 0,0003 | Sequential Search · Sequential Search |
| 1.000.000 | Email | Average (acak) | 12,4529 / 12,0871 | 0,0001 / 0,0001 | 0,0002 / 0,0002 | Binary Iteratif · Binary Iteratif |
| 1.000.000 | Email | Worst (tidak ditemukan) | 35,2040 / 35,2947 | 0,0002 / 0,0003 | 0,0004 / 0,0003 | Binary Iteratif · Binary Iteratif / Binary Rekursif |
| 1.000.000 | Email | Best Binary (tengah) | 26,5706 / 26,9096 | 0,0000 / 0,0000 | 0,0000 / 0,0000 | Binary Iteratif / Binary Rekursif · Binary Iteratif / Binary Rekursif |

Binary Search dan Sequential Search pada skenario awal memakai 100.000 ulangan. Sequential Search pada skenario lainnya memakai 100 ulangan. Waktu UID di sini juga berlaku untuk cek satu kunci pada D3. Target UID kosong dilewati seperti pada aplikasi.

### D3. Deteksi duplikat batch UID, menu 9

| N sebelum membuang UID kosong | Algoritma | Waktu 1 / 2 (ms) | Duplikat 1 / 2 |
| --- | --- | --- | --- |
| 10.000 | Exhaustive Search (tiap pasangan) | 400,1190 / 290,9187 | 0 / 0 |
| 10.000 | Bubble Sort + cek tetangga | 790,6273 / 623,9382 | 0 / 0 |
| 10.000 | Selection Sort + cek tetangga | 289,6306 / 244,9916 | 0 / 0 |
| 10.000 | Insertion Sort + cek tetangga | 208,7196 / 163,7396 | 0 / 0 |
| 10.000 | Merge Sort + cek tetangga | 6,1319 / 6,0401 | 0 / 0 |
| 10.000 | Quick Sort + cek tetangga | 7,5481 / 5,7962 | 0 / 0 |
| 10.000 | Binary Search sisip terurut | 48,7492 / 38,8838 | 0 / 0 |
| 10.000 | Merge Sort + cek tetangga (aplikasi) | 25,7261 / 16,8145 | 0 / 0 |
| 100.000 | Exhaustive Search (tiap pasangan) | 21.979,5982 / 23.140,8926 | 0 / 0 |
| 100.000 | Bubble Sort + cek tetangga | 60.514,3192 / 78.834,0195 | 0 / 0 |
| 100.000 | Selection Sort + cek tetangga | 25.272,2092 / 62.754,5404 | 0 / 0 |
| 100.000 | Insertion Sort + cek tetangga | 15.610,4932 / 20.284,8754 | 0 / 0 |
| 100.000 | Merge Sort + cek tetangga | 45,0265 / 61,9406 | 0 / 0 |
| 100.000 | Quick Sort + cek tetangga | 28,8354 / 51,2207 | 0 / 0 |
| 100.000 | Binary Search sisip terurut | 200,1251 / 228,6112 | 0 / 0 |
| 100.000 | Merge Sort + cek tetangga (aplikasi) | 114,2385 / 143,1450 | 0 / 0 |
| 1.000.000 | Exhaustive Search (tiap pasangan) | ~2.612.126,2906 (estimasi) / ~2.638.005,1294 (estimasi) | - / - |
| 1.000.000 | Bubble Sort + cek tetangga | ~5.959.983,7985 (estimasi) / ~6.047.906,5439 (estimasi) | - / - |
| 1.000.000 | Selection Sort + cek tetangga | ~2.792.009,6745 (estimasi) / ~2.793.812,6582 (estimasi) | - / - |
| 1.000.000 | Insertion Sort + cek tetangga | ~1.591.429,5454 (estimasi) / ~1.604.040,0802 (estimasi) | - / - |
| 1.000.000 | Merge Sort + cek tetangga | 447,3455 / 453,0668 | 0 / 0 |
| 1.000.000 | Quick Sort + cek tetangga | 452,1938 / 481,3027 | 0 / 0 |
| 1.000.000 | Binary Search sisip terurut | ~198.471,2425 (estimasi) / ~159.376,7966 (estimasi) | - / - |
| 1.000.000 | Merge Sort + cek tetangga (aplikasi) | 883,9776 / 851,5174 | 0 / 0 |

| N | Menu 9 UID tercepat 1 | Menu 9 UID tercepat 2 | NIM lama 1 · 2 |
| --- | --- | --- | --- |
| 10.000 | Merge Sort + cek tetangga | Quick Sort + cek tetangga | Merge Sort + cek tetangga · Quick Sort + cek tetangga |
| 100.000 | Quick Sort + cek tetangga | Quick Sort + cek tetangga | Quick Sort + cek tetangga · Merge Sort + cek tetangga |
| 1.000.000 | Merge Sort + cek tetangga | Merge Sort + cek tetangga | Merge Sort + cek tetangga · Merge Sort + cek tetangga |

Menu 9 memakai larik UID terisi. Salinan aplikasi memakai record UID dan urutan masukan. Waktunya ditampilkan pada baris tersendiri. MySQL membatasi UID agar unik sehingga sampel ini tidak memiliki benturan UID yang tersimpan.

| N awal | UID terisi eksekusi 1 / 2 |
| --- | --- |
| 10.000 | 9.721 / 9.721 |
| 100.000 | 97.044 / 97.044 |
| 1.000.000 | 970.059 / 970.059 |

## Anomali dan keterbatasan

- Eksekusi kedua awal menu 9 pada 100.000 baris UID merekam 748.968,7072 ms untuk Selection Sort + cek tetangga. Windows mencatat peristiwa tidur dan bangun selama pengukuran tersebut. Seluruh eksekusi kedua diulang dalam proses baru. Log terdampak disimpan terpisah dan dikeluarkan dari tabel hasil. [Log terdampak](mentah/mahasiswa_uid_rfid_menu-09_N-100000_eksekusi-2_terganggu-sistem.txt)
- JIT dan GC dapat memengaruhi variasi waktu. Pemantauan jstat pada eksekusi pertama B di 1 juta baris memperlihatkan G1 Humongous Allocation ketika array besar dialokasikan. Kolom waktu mencakup jeda yang terjadi di dalam operasi. Data GC yang dilihat bersifat kumulatif dan tidak mengaitkan setiap jeda dengan sel tertentu.
- Memori tambahan adalah selisih heap yang bisa turun selama GC. Ukuran ini tidak mengukur puncak atau total alokasi.
- Ringkasan lama menandai rasio minimal 5× dengan selisih minimal 1 ms. Tabel ini juga memuat variasi mulai 2× dengan selisih minimal 1 ms, atau 0,001 ms untuk pencarian berulang. Pergantian pemenang yang lebih kecil terlihat pada tabel tiap bagian.

| Bagian | N | Sel | Waktu 1 / 2 (ms) | Rasio terbesar / terkecil |
| --- | --- | --- | --- | --- |
| A1 | 10.000 | Merge Sort array bantu | 363,3662 / 6,0957 | 59,6× |
| A2 | 10.000 | Awalan panjang / Dua Binary Search | 0,0029 / 0,0007 | 4,1× |
| A2 | 1.000.000 | Awalan tidak ada / Binary Search + perluas (index.html) | 0,0008 / 0,0018 | 2,2× |
| B2 | 10.000 | 1 cache, k 16, jalur batch | 2,0888 / 4,7858 | 2,3× |
| B2 | 10.000 | 1 cache, k 75, jalur batch | 2,0125 / 4,0806 | 2,0× |
| B2 | 10.000 | 1 cache, k 200, jalur batch | 2,5403 / 5,7298 | 2,3× |
| B3 | 10.000 | 1 cache, k 25, jalur batch | 3,9933 / 1,6996 | 2,3× |
| B2 | 10.000 | 3 cache, k 5, jalur batch | 3,0054 / 6,8611 | 2,3× |
| B2 | 10.000 | 3 cache, k 75, jalur satuan | 3,1200 / 6,6124 | 2,1× |
| B2 | 10.000 | 3 cache, k 200, jalur satuan | 8,4030 / 17,4738 | 2,1× |
| B3 | 10.000 | 3 cache, k 2, jalur batch | 10,3917 / 3,0761 | 3,4× |
| B1 | 100.000 | 1 cache, k 25, jalur batch | 7,3968 / 17,1067 | 2,3× |
| B1 | 100.000 | 1 cache, k 50, jalur batch | 5,1637 / 11,4905 | 2,2× |
| B3 | 100.000 | 3 cache, k 25, jalur batch | 103,2509 / 28,3935 | 3,6× |
| B1 | 1.000.000 | 1 cache, k 200, jalur satuan | 1.920,4774 / 593,8141 | 3,2× |
| B1 | 1.000.000 | 1 cache, k 500, jalur batch | 147,9187 / 63,5948 | 2,3× |
| B2 | 1.000.000 | 1 cache, k 1, jalur satuan | 21,6181 / 6,7145 | 3,2× |
| C | 10.000 | k 32 / C2 Sequential Search per baris | 8,4866 / 20,8522 | 2,5× |
| D3 UID | 100.000 | Selection Sort + cek tetangga | 25.272,2092 / 62.754,5404 | 2,5× |
