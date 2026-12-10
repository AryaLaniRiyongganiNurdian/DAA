import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private static final Scanner IN = new Scanner(System.in);

    private static int sumber = 0;   // indeks di Konfigurasi.SUMBER
    private static int ukuran = 1;   // indeks di Konfigurasi.UKURAN_N

    // Data hasil fetch disimpan agar tidak perlu query ulang untuk pilihan yang sama
    private static String[] cache = null;
    private static int cacheSumber = -1;
    private static int cacheN = -1;

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            jalankanTambahan(args);
            return;
        }
        boolean lanjut = true;
        while (lanjut) {
            cetakMenu();
            int pilih = bacaAngka("Pilihan > ");
            switch (pilih) {
                case 1: pilihSumber(); break;
                case 2: pilihUkuran(); break;
                case 3: case 4: case 5: case 6: case 7: case 8: case 9: case 10: case 11: case 12:
                case 14: case 15:
                    jalankan(pilih); break;
                case 13: System.out.println("Benchmark browser berjalan di Node. Lihat README.md dan jalankan-tambahan.ps1."); break;
                case 0: lanjut = false; break;
                default: System.out.println("Pilihan tidak dikenal.");
            }
        }
        System.out.println("Selesai.");
    }

    private static void cetakMenu() {
        String[] s = Konfigurasi.SUMBER[sumber];
        System.out.println();
        System.out.println("=============== BENCHMARK DAA - PresensiRFID ===============");
        System.out.println("Sumber data : " + s[0] + " (tabel " + s[1] + ", kolom " + s[2] + ")");
        System.out.println("Ukuran N    : " + Benchmark.angka(Konfigurasi.UKURAN_N[ukuran]));
        System.out.println("------------------------------------------------------------");
        System.out.println("1. Pilih sumber tabel");
        System.out.println("2. Pilih ukuran sampel (N)");
        System.out.println("3. Benchmark Sorting (Bubble, Selection, Insertion, Merge, Quick)");
        System.out.println("4. Benchmark Searching (Sequential, Binary Iteratif, Binary Rekursif)");
        System.out.println("5. Benchmark MinMaks (Brute Force, Divide and Conquer, Maximum Element Search)");
        System.out.println("6. Uji khusus Insertion Sort Best Case (data terurut)");
        System.out.println("7. Benchmark Pencarian Awalan (Sequential, Naive String Matching, Binary Search)");
        System.out.println("8. Benchmark Join (Exhaustive, Sequential, Merge Sort, Binary Search) | log nim x mahasiswa nim");
        System.out.println("9. Benchmark Deteksi Duplikat (Exhaustive, 5 Sorting, Binary Search)");
        System.out.println("10. Benchmark Sisip dan Hapus pada koleksi terurut");
        System.out.println("11. Benchmark Gabung data baru ke koleksi terurut");
        System.out.println("12. Benchmark Pindai Kedaluwarsa (Sequential, MinMaks, Binary Search) | log waktu_masuk");
        System.out.println("13. Cara menjalankan benchmark browser (Node)");
        System.out.println("14. Benchmark titik temu sisip satuan dan gabung batch | mahasiswa nim");
        System.out.println("15. Benchmark penyaringan batch | mahasiswa nim");
        System.out.println("0. Keluar");
    }

    private static void pilihSumber() {
        for (int i = 0; i < Konfigurasi.SUMBER.length; i++) {
            String[] s = Konfigurasi.SUMBER[i];
            System.out.println((i + 1) + ". " + s[0] + " (tabel " + s[1] + ", kolom " + s[2] + ")");
        }
        int p = bacaAngka("Pilih sumber > ");
        if (p >= 1 && p <= Konfigurasi.SUMBER.length) {
            sumber = p - 1;
        } else {
            System.out.println("Pilihan tidak valid, sumber tidak diubah.");
        }
    }

    private static void pilihUkuran() {
        for (int i = 0; i < Konfigurasi.UKURAN_N.length; i++) {
            System.out.println((i + 1) + ". N = " + Benchmark.angka(Konfigurasi.UKURAN_N[i]));
        }
        int p = bacaAngka("Pilih ukuran > ");
        if (p >= 1 && p <= Konfigurasi.UKURAN_N.length) {
            ukuran = p - 1;
        } else {
            System.out.println("Pilihan tidak valid, ukuran tidak diubah.");
        }
    }

    private static void jalankan(int pilih) {
        try {
            int n = Konfigurasi.UKURAN_N[ukuran];
            if (pilih == 14 || pilih == 15) {
                jalankanBatch(pilih, n);
                return;
            }
            if ((sumber == Konfigurasi.SUMBER_UID || sumber == Konfigurasi.SUMBER_EMAIL)
                    && pilih != 8 && pilih != 12) {
                boolean kartu = sumber == Konfigurasi.SUMBER_UID;
                if (pilih == 3 || pilih == 4 || (pilih == 9 && kartu)) {
                    BenchmarkKolom.jalankan(pilih, n, kartu);
                } else {
                    System.out.println("Sumber ini mendukung menu 3 dan 4, serta menu 9 untuk UID.");
                }
                return;
            }
            if (pilih == 6) {
                System.out.println("1. N = 1.000.000");
                System.out.println("2. N = 2.000.000");
                int p = bacaAngka("Pilih ukuran > ");
                if (p != 1 && p != 2) {
                    System.out.println("Pilihan tidak valid.");
                    return;
                }
                n = (p == 1) ? 1000000 : 2000000;
            }

            // Join dan pindai kedaluwarsa memakai sumber tetap, menu lain memakai sumber pilihan pengguna
            int idxSumber = sumber;
            if (pilih == 8) {
                idxSumber = Konfigurasi.SUMBER_NIM_RIWAYAT;
            } else if (pilih == 12) {
                idxSumber = Konfigurasi.SUMBER_WAKTU_MASUK;
            }

            String[] data = ambilData(idxSumber, n);
            if (data.length == 0) {
                System.out.println("Tabel tidak berisi data.");
                return;
            }

            String[] s = Konfigurasi.SUMBER[idxSumber];
            String info = "Tabel " + s[1] + " | Kolom " + s[2] + " | N = " + Benchmark.angka(data.length);
            switch (pilih) {
                case 3: Benchmark.sorting(data, info); break;
                case 4: Benchmark.searching(data, info); break;
                case 5: Benchmark.minMaks(data, info); break;
                case 6: Benchmark.insertionBestCase(data, info); break;
                case 7: BenchmarkLanjutan.awalan(data, info); break;
                case 8: {
                    int idxMahasiswa = Konfigurasi.SUMBER_NIM_MAHASISWA;
                    String[] b = ambilData(idxMahasiswa, n);
                    String[] mahasiswa = Konfigurasi.SUMBER[idxMahasiswa];
                    BenchmarkLanjutan.join(data, b, "A: " + s[1] + "." + s[2] + " N = " + Benchmark.angka(data.length)
                            + " | B: " + mahasiswa[1] + "." + mahasiswa[2] + " N = " + Benchmark.angka(b.length));
                    break;
                }
                case 9: BenchmarkLanjutan.duplikat(data, info); break;
                case 10: BenchmarkLanjutan.sisipHapus(data, info); break;
                case 11: BenchmarkLanjutan.gabung(data, info); break;
                case 12: BenchmarkLanjutan.pindai(data, info); break;
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil data dari database: " + e.getMessage());
        } catch (OutOfMemoryError e) {
            cache = null;
            System.out.println("Memori JVM tidak cukup. Jalankan ulang dengan opsi -Xmx lebih besar, misalnya -Xmx4g.");
        }
    }

    private static void jalankanTambahan(String[] args) throws Exception {
        if ((args.length != 3 && args.length != 4) || !args[0].equals("--tambahan")) {
            throw new IllegalArgumentException("Gunakan --tambahan 14|15|3-uid|4-uid|9-uid|3-email|4-email N"
                    + " atau --tambahan ekspor N BERKAS");
        }
        int n = Integer.parseInt(args[2]);
        if (n <= 0) throw new IllegalArgumentException("N harus positif");
        if (args[1].equals("ekspor") && args.length == 4) {
            DataTambahan.eksporBrowser(n, Path.of(args[3]));
            return;
        }
        if (args.length != 3) throw new IllegalArgumentException("Ekspor browser memerlukan satu berkas tujuan");
        switch (args[1]) {
            case "14", "15" -> jalankanBatch(Integer.parseInt(args[1]), n);
            case "3-uid", "4-uid", "9-uid", "3-email", "4-email" ->
                    BenchmarkKolom.jalankan(args[1].charAt(0) - '0', n, args[1].endsWith("-uid"));
            default -> throw new IllegalArgumentException("Pilihan tambahan tidak dikenal");
        }
    }

    private static void jalankanBatch(int menu, int n) throws SQLException {
        String[][] data = DataTambahan.mahasiswa(n);
        if (menu == 14) {
            BenchmarkBatch.titikTemu(data);
        } else {
            BenchmarkBatch.penyaringan(data);
        }
    }

    private static String[] ambilData(int s, int n) throws SQLException {
        if (cache != null && cacheSumber == s && cacheN == n) {
            return cache;
        }
        cache = null;
        String[] cfg = Konfigurasi.SUMBER[s];
        System.out.println("Memuat " + Benchmark.angka(n) + " baris dari tabel " + cfg[1]
                + " (kolom " + cfg[2] + ") ...");
        long t0 = System.nanoTime();
        String[] hasil = DataLoader.muat(cfg[1], cfg[2], n);
        double detik = (System.nanoTime() - t0) / 1_000_000_000.0;
        System.out.println("Dimuat " + Benchmark.angka(hasil.length) + " baris dalam "
                + String.format("%.2f", detik) + " detik (urutan diacak dengan seed tetap).");
        if (hasil.length < n) {
            System.out.println("Peringatan: tabel hanya memiliki " + Benchmark.angka(hasil.length)
                    + " baris, N yang dipakai menyesuaikan.");
        }
        cache = hasil;
        cacheSumber = s;
        cacheN = n;
        return cache;
    }

    private static int bacaAngka(String prompt) {
        System.out.print(prompt);
        String teks = IN.nextLine().trim();
        try {
            return Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
