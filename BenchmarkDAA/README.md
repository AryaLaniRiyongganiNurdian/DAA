# Benchmark DAA Kita Hadir

Proyek Java ini membaca data MySQL melalui konfigurasi di [Konfigurasi.java](app/src/main/java/BenchmarkDAA/Konfigurasi.java). Hasil lama tersedia di [RINGKASAN.md](../hasil_benchmark/RINGKASAN.md). Benchmark tambahan memakai sumber MySQL yang sama. Java menargetkan versi 17 dan skrip benchmark browser dijalankan dengan Node.

Hasil pengukuran baru dan rekomendasi ambang batch tersedia di [bagian Benchmark tambahan di RINGKASAN.md](../hasil_benchmark/RINGKASAN.md#benchmark-tambahan).

## Jalankan menu

Dari folder BenchmarkDAA di PowerShell, gunakan Gradle Wrapper.

```powershell
.\gradlew.bat --console=plain :app:installDist
.\app\build\install\app\bin\app.bat
```

- Menu 13 menampilkan cara menjalankan benchmark browser melalui skrip pendamping.
- Menu 14 membandingkan sisip atau ganti satuan dengan gabung batch.
- Menu 15 membandingkan empat cara menyaring baris yang diganti.
- Pilih sumber UID mahasiswa atau email dosen untuk menu 3 dan 4. Menu 9 juga tersedia untuk UID mahasiswa.

## Jalankan matriks tambahan

Skrip pendamping mengeksekusi bagian A sampai D pada N = 10.000, 100.000, dan 1.000.000. Setiap eksekusi mulai dari proses Java atau Node baru. Kedua eksekusi Node untuk satu ukuran memakai ekspor NIM yang sama. Hasil ditulis ke folder `hasil_benchmark/mentah/` di sebelah folder BenchmarkDAA.

```powershell
.\jalankan-tambahan.ps1
```

Gunakan `-Bagian A` untuk menjalankan skrip browser saja atau `-Bagian B,C` untuk menjalankan pengujian koleksi Java. `-Node` menerima path ke `node.exe` jika Node tidak ada di PATH. `-Tujuan` dapat diarahkan ke folder keluaran baru. `-Lanjut` melewati nama berkas hasil yang sudah ada. Pada mesin yang melarang pemanggilan berkas PowerShell lokal, jalankan skrip dengan `powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\jalankan-tambahan.ps1` untuk sesi proses tersebut.

Bagian A memakai tiga skenario awalan menu 7. Waktu A3 mencakup logika dan pembuatan HTML dari `renderRuangan` dengan wadah HTML uji. Node tidak mengukur jaringan, DOM, layout, atau paint. NIM, nama, dan kelas berasal dari MySQL. Waktu masuk uji bersifat sintetis.

Bagian B membandingkan kedua jalur `DataMemori.Tabel.terapkan` pada k yang sama dengan memaksa pilihan cabangnya. Waktu mencakup array data mentah dan satu atau tiga cache. Bagian C menandai ekstrapolasi dari sampel. Bagian D memakai UID dan email yang tersimpan di MySQL. Nilai UID kosong tetap masuk dalam pengurutan dan dilewati dalam deteksi kartu duplikat batch.

Salinan algoritma aplikasi ada di [paket aplikasi](app/src/main/java/BenchmarkDAA/aplikasi/) dan [aplikasi.cjs](js/aplikasi.cjs). Kandidat pembanding dan pengukuran terpisah dari salinan tersebut.
