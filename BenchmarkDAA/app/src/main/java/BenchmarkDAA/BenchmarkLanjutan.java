import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntSupplier;

// Benchmark operasi pengganti SQL: pencarian awalan, join, duplikat, sisip, hapus, gabung batch, pindai kedaluwarsa.
public final class BenchmarkLanjutan {
    private static final String BF = "Brute Force";
    private static final String DK = "Divide and Conquer";
    private static final String DC1 = "Decrease by a Constant";
    private static final String DCF = "Decrease by a Constant Factor";

    private static volatile long sink;   // menampung hasil agar pemanggilan tidak dibuang JIT

    private BenchmarkLanjutan() {}

    // Satu calon algoritma. fn menerima dua larik masukan (larik kedua boleh null).
    private static final class Calon {
        final String nama;
        final String paradigma;
        final String kompleksitas;
        final boolean kuadratik;
        final BiFunction<String[], String[], Object> fn;

        Calon(String nama, String paradigma, String kompleksitas, boolean kuadratik,
              BiFunction<String[], String[], Object> fn) {
            this.nama = nama;
            this.paradigma = paradigma;
            this.kompleksitas = kompleksitas;
            this.kuadratik = kuadratik;
            this.fn = fn;
        }
    }

    private static Calon c(String nama, String paradigma, String kompleksitas, boolean kuadratik,
                           BiFunction<String[], String[], Object> fn) {
        return new Calon(nama, paradigma, kompleksitas, kuadratik, fn);
    }

    // Menjalankan semua calon satu kali pada masukan yang sama, membandingkan hasil dengan acuan independen.
    // Calon kuadratik pada N di atas batas tidak dijalankan, waktunya diestimasi dari sampel.
    private static void daftar(String judul, String info, Calon[] calon, String[] x, String[] y,
                               Object acuan, Function<Object, String> ringkas) {
        System.out.println();
        System.out.println(judul + " | " + info);
        TabelAscii tabel = new TabelAscii("Algoritma", "Paradigma", "Kompleksitas", "Hasil",
                "Waktu (ms)", "Memori Tambahan", "Validasi");
        boolean perluEstimasi = x.length > Konfigurasi.BATAS_KUADRATIK;
        if (y != null) {
            perluEstimasi = x.length > 0 && y.length > 0
                    && Math.max(x.length, y.length) > Konfigurasi.BATAS_KUADRATIK;
        }
        boolean adaEstimasi = false;
        for (Calon k : calon) {
            if (k.kuadratik && perluEstimasi) {
                System.out.print("  > " + k.nama + " (N > batas, dihitung estimasi) ... ");
                double est = estimasi(k, x, y);
                System.out.println("selesai");
                tabel.tambah(k.nama, k.paradigma, k.kompleksitas, "-", "~" + Benchmark.ms(est) + " (estimasi)", "-", "SKIP");
                adaEstimasi = true;
                continue;
            }
            System.out.print("  > " + k.nama + " ... ");
            System.gc();
            long m0 = Benchmark.memoriTerpakai();
            long t0 = System.nanoTime();
            Object hasil = k.fn.apply(x, y);
            long t1 = System.nanoTime();
            long m1 = Benchmark.memoriTerpakai();
            System.out.println("selesai");
            tabel.tambah(k.nama, k.paradigma, k.kompleksitas, ringkas.apply(hasil),
                    Benchmark.ms(Benchmark.msDari(t0, t1)), Benchmark.mb(m1 - m0),
                    Objects.deepEquals(hasil, acuan) ? "MATCH" : "MISMATCH");
        }
        System.out.println();
        tabel.cetak();
        if (adaEstimasi) {
            System.out.println("Estimasi = waktu sampel " + Benchmark.angka(Konfigurasi.UKURAN_KALIBRASI)
                    + " data x rasio ukuran (kuadrat untuk satu larik, hasil kali kedua rasio untuk join), karena N > "
                    + Benchmark.angka(Konfigurasi.BATAS_KUADRATIK) + ".");
        }
        System.out.println("Memori Tambahan = selisih memori terpakai (Runtime), estimasi karena dipengaruhi Garbage Collector."
                + " Validasi dibandingkan dengan hasil acuan yang dihitung terpisah.");
    }

    private static double estimasi(Calon k, String[] x, String[] y) {
        int m = Math.min(Konfigurasi.UKURAN_KALIBRASI, x.length);
        String[] sx = Arrays.copyOf(x, m);
        String[] sy = (y == null) ? null : Arrays.copyOf(y, Math.min(Konfigurasi.UKURAN_KALIBRASI, y.length));
        long t0 = System.nanoTime();
        k.fn.apply(sx, sy);
        long t1 = System.nanoTime();
        double rx = (double) x.length / m;
        double ry = (sy == null) ? rx : (double) y.length / sy.length;
        return Benchmark.msDari(t0, t1) * rx * ry;
    }

    private static String ringkasAngka(Object o) {
        return Benchmark.angka((Long) o);
    }

    private static String ringkasLarik(Object o) {
        return Benchmark.angka(((String[]) o).length) + " elemen";
    }

    // ---------- Join ----------
    public static void join(String[] a, String[] b, String info) {
        HashSet<String> kunciB = new HashSet<>(Arrays.asList(b));
        long acuan = 0;
        for (String s : a) {
            if (kunciB.contains(s)) {
                acuan++;
            }
        }
        Calon[] calon = {
            c("Exhaustive Search (dua loop penuh)", BF, "O(n*m)", true, (p, q) -> Koleksi.joinExhaustive(p, q)),
            c("Sequential Search per baris", BF, "O(n*m)", true, (p, q) -> Koleksi.joinSequential(p, q)),
            c("Merge Sort + dua penunjuk", DK, "O(n log n + m log m)", false, (p, q) -> Koleksi.joinSortMerge(p, q)),
            c("Merge Sort + Binary Search per baris", DCF, "O(m log m + n log m)", false, (p, q) -> Koleksi.joinBinary(p, q))
        };
        daftar("BENCHMARK JOIN (A x B pada NIM)", info, calon, a, b, acuan, BenchmarkLanjutan::ringkasAngka);
        System.out.println("Waktu Merge Sort ikut dihitung pada dua algoritma terakhir karena pengurutan bagian dari operasi join.");
    }

    // ---------- Deteksi duplikat ----------
    public static void duplikat(String[] a, String info) {
        long acuan = a.length - new HashSet<>(Arrays.asList(a)).size();
        Calon[] calon = {
            c("Exhaustive Search (tiap pasangan)", BF, "O(n^2)", true, (p, q) -> Koleksi.dupExhaustive(p)),
            c("Bubble Sort + cek tetangga", BF, "O(n^2)", true, (p, q) -> Koleksi.dupUrut(p, 0)),
            c("Selection Sort + cek tetangga", BF, "O(n^2)", true, (p, q) -> Koleksi.dupUrut(p, 1)),
            c("Insertion Sort + cek tetangga", DC1, "O(n^2)", true, (p, q) -> Koleksi.dupUrut(p, 2)),
            c("Merge Sort + cek tetangga", DK, "O(n log n)", false, (p, q) -> Koleksi.dupUrut(p, 3)),
            c("Quick Sort + cek tetangga", DK, "O(n log n) rata-rata", false, (p, q) -> Koleksi.dupUrut(p, 4)),
            c("Binary Search sisip terurut", DCF, "O(n^2) karena geser", true, (p, q) -> Koleksi.dupBinarySisip(p))
        };
        daftar("BENCHMARK DETEKSI DUPLIKAT", info, calon, a, null, acuan, BenchmarkLanjutan::ringkasAngka);
    }

    // ---------- Sisip dan hapus pada koleksi terurut ----------
    public static void sisipHapus(String[] asli, String info) {
        int n = asli.length;
        int k = Math.min(Konfigurasi.JUMLAH_SISIP, n);
        System.out.println();
        System.out.println("  > Menyiapkan array terurut (Merge Sort) ...");
        String[] urut = asli.clone();
        Sorting.mergeSort(urut);

        Random r = new Random(Konfigurasi.SEED);
        String[] baru = new String[k];
        String[] hapus = new String[k];
        for (int i = 0; i < k; i++) {
            baru[i] = urut[r.nextInt(n)] + "~" + i;
            hapus[i] = urut[r.nextInt(n)];
        }

        String[] acuanSisip = Arrays.copyOf(urut, n + k);
        System.arraycopy(baru, 0, acuanSisip, n, k);
        Arrays.sort(acuanSisip);
        List<String> daftarHapus = new ArrayList<>(Arrays.asList(urut));
        for (String x : hapus) {
            daftarHapus.remove(x);   // menghapus kemunculan pertama, sama dengan semua calon
        }
        String[] acuanHapus = daftarHapus.toArray(new String[0]);

        Calon[] sisip = {
            c("Insertion Sort (cari linear + geser)", DC1, "O(n) per sisip", false, (p, q) -> Koleksi.sisipLinear(p, baru)),
            c("Binary Search (cari posisi + geser)", DCF, "O(n) per sisip", false, (p, q) -> Koleksi.sisipBinary(p, baru)),
            c("Tambah di akhir + Merge Sort ulang", DK, "O(n log n) per sisip", false, (p, q) -> Koleksi.sisipUlang(p, baru, true)),
            c("Tambah di akhir + Quick Sort ulang", DK, "O(n log n) per sisip", false, (p, q) -> Koleksi.sisipUlang(p, baru, false))
        };
        daftar("BENCHMARK SISIP " + k + " DATA KE KOLEKSI TERURUT", info, sisip, urut, null, acuanSisip,
                BenchmarkLanjutan::ringkasLarik);

        Calon[] hapusCalon = {
            c("Sequential Search + geser", BF, "O(n) per hapus", false, (p, q) -> Koleksi.hapusLinear(p, hapus)),
            c("Binary Search + geser", DCF, "O(n) per hapus", false, (p, q) -> Koleksi.hapusBinary(p, hapus))
        };
        daftar("BENCHMARK HAPUS " + k + " DATA DARI KOLEKSI TERURUT", info, hapusCalon, urut, null, acuanHapus,
                BenchmarkLanjutan::ringkasLarik);
        System.out.println("Waktu total untuk " + k + " operasi, sudah termasuk penyalinan array awal yang sama untuk semua calon.");
    }

    // ---------- Gabung banyak data baru ----------
    public static void gabung(String[] asli, String info) {
        int n = asli.length;
        int k = Math.min(Konfigurasi.JUMLAH_GABUNG, n);
        System.out.println();
        System.out.println("  > Menyiapkan array terurut (Merge Sort) ...");
        String[] urut = asli.clone();
        Sorting.mergeSort(urut);

        Random r = new Random(Konfigurasi.SEED);
        String[] baru = new String[k];
        for (int i = 0; i < k; i++) {
            baru[i] = urut[r.nextInt(n)] + "~" + i;
        }
        String[] acuan = Arrays.copyOf(urut, n + k);
        System.arraycopy(baru, 0, acuan, n, k);
        Arrays.sort(acuan);

        Calon[] calon = {
            c("Tambah semua + Bubble Sort", BF, "O(n^2)", true, (p, q) -> Koleksi.gabungUlang(p, baru, 0)),
            c("Tambah semua + Selection Sort", BF, "O(n^2)", true, (p, q) -> Koleksi.gabungUlang(p, baru, 1)),
            c("Tambah semua + Insertion Sort", DC1, "O(n*k)", false, (p, q) -> Koleksi.gabungUlang(p, baru, 2)),
            c("Tambah semua + Merge Sort", DK, "O(n log n)", false, (p, q) -> Koleksi.gabungUlang(p, baru, 3)),
            c("Tambah semua + Quick Sort", DK, "O(n log n) rata-rata", false, (p, q) -> Koleksi.gabungUlang(p, baru, 4)),
            c("Merge Sort data baru + gabung dua daftar", DK, "O(k log k + n)", false, (p, q) -> Koleksi.gabungMerge(p, baru)),
            c("Sisip satu per satu (Insertion Sort)", DC1, "O(n*k)", false, (p, q) -> Koleksi.sisipLinear(p, baru)),
            c("Sisip satu per satu (Binary Search)", DCF, "O(n*k)", false, (p, q) -> Koleksi.sisipBinary(p, baru))
        };
        daftar("BENCHMARK GABUNG " + k + " DATA BARU KE KOLEKSI TERURUT", info, calon, urut, null, acuan,
                BenchmarkLanjutan::ringkasLarik);
    }

    // ---------- Pencarian awalan ----------
    public static void awalan(String[] asli, String info) {
        int n = asli.length;
        System.out.println();
        System.out.println("BENCHMARK PENCARIAN AWALAN | " + info);
        System.out.println("  > Menyiapkan array terurut (Merge Sort) untuk Binary Search ...");
        String[] urut = asli.clone();
        Sorting.mergeSort(urut);

        String contoh = asli[new Random(Konfigurasi.SEED).nextInt(n)];
        int p = contoh.length();
        int pendek = p == 0 ? 0 : Math.max(1, p / 3);
        int panjang = p == 0 ? 0 : Math.max(1, 3 * p / 4);
        String[] namaSkenario = {"Awalan pendek", "Awalan panjang", "Awalan tidak ada"};
        String[] pola = {contoh.substring(0, pendek), contoh.substring(0, panjang), urut[n - 1] + "~"};
        String[] nama = {"Sequential Search", "Naive String Matching", "Binary Search iteratif + perluas",
            "Binary Search rekursif + perluas", "Dua Binary Search (batas bawah dan atas)"};
        String[] paradigma = {BF, BF, DCF, DCF, DCF};
        String[] kompleksitas = {"O(n*p)", "O(n*L*p)", "O(p*(log n + k))", "O(p*(log n + k))", "O(p*log n)"};
        int[] ulang = {Konfigurasi.ULANG_LAMBAT, Konfigurasi.ULANG_LAMBAT, Konfigurasi.ULANG_LAMBAT,
            Konfigurasi.ULANG_LAMBAT, Konfigurasi.ULANG_CEPAT};

        TabelAscii tabel = new TabelAscii("Skenario", "Pola", "Algoritma", "Paradigma", "Kompleksitas",
                "Jumlah cocok", "Rata-rata Waktu (ms)", "Ulangan", "Validasi");
        for (int s = 0; s < pola.length; s++) {
            int[] hasil = new int[nama.length];
            boolean sama = true;
            for (int a = 0; a < nama.length; a++) {
                hasil[a] = jalanAwalan(a, asli, urut, pola[s]);
                sama &= hasil[a] == hasil[0];
            }
            for (int a = 0; a < nama.length; a++) {
                int kode = a;
                String prefiks = pola[s];
                double rata = ukurRataRata(() -> jalanAwalan(kode, asli, urut, prefiks), ulang[a]);
                tabel.tambah(namaSkenario[s], pola[s], nama[a], paradigma[a], kompleksitas[a],
                        Benchmark.angka(hasil[a]), Benchmark.ms(rata), Benchmark.angka(ulang[a]),
                        sama ? "MATCH" : "MISMATCH");
            }
        }
        System.out.println();
        tabel.cetak();
        System.out.println("p = panjang pola, L = panjang elemen, k = jumlah hasil. Dua algoritma pertama berjalan pada array acak,"
                + " yang lain pada array hasil Merge Sort. Binary Search + perluas bergantung pada k.");
    }

    private static int jalanAwalan(int kode, String[] asli, String[] urut, String pola) {
        switch (kode) {
            case 0: return Prefiks.sequential(asli, pola);
            case 1: return Prefiks.naive(asli, pola);
            case 2: return Prefiks.binaryPerluas(urut, pola);
            case 3: return Prefiks.binaryPerluasRekursif(urut, pola);
            default: return Prefiks.binaryDuaBatas(urut, pola);
        }
    }

    // ---------- Pindai kedaluwarsa ----------
    public static void pindai(String[] asli, String info) {
        int n = asli.length;
        System.out.println();
        System.out.println("BENCHMARK PINDAI KEDALUWARSA | " + info);
        System.out.println("  > Menyiapkan array terurut (Merge Sort) untuk Binary Search ...");
        String[] urut = asli.clone();
        Sorting.mergeSort(urut);

        String[] namaSkenario = {"Target 30% data kedaluwarsa", "Tidak ada yang kedaluwarsa"};
        String[] batas = {urut[(int) (0.3 * n)], urut[0]};
        String[] nama = {"Sequential Search", "MinMaks Brute Force + pindai", "MinMaks Divide and Conquer + pindai",
            "Binary Search batas pada data terurut"};
        String[] paradigma = {BF, BF, DK, DCF};
        String[] kompleksitas = {"O(n)", "O(n) lalu O(n)", "O(n) lalu O(n)", "O(log n)"};
        int[] ulang = {Konfigurasi.ULANG_LAMBAT, Konfigurasi.ULANG_MINMAKS, Konfigurasi.ULANG_MINMAKS,
            Konfigurasi.ULANG_CEPAT};

        TabelAscii tabel = new TabelAscii("Skenario", "Batas waktu", "Algoritma", "Paradigma", "Kompleksitas",
                "Jumlah kedaluwarsa", "Rata-rata Waktu (ms)", "Ulangan", "Validasi");
        for (int s = 0; s < batas.length; s++) {
            int[] hasil = new int[nama.length];
            boolean sama = true;
            for (int a = 0; a < nama.length; a++) {
                hasil[a] = jalanPindai(a, asli, urut, batas[s]);
                sama &= hasil[a] == hasil[0];
            }
            for (int a = 0; a < nama.length; a++) {
                int kode = a;
                String batasWaktu = batas[s];
                double rata = ukurRataRata(() -> jalanPindai(kode, asli, urut, batasWaktu), ulang[a]);
                tabel.tambah(namaSkenario[s], batas[s], nama[a], paradigma[a], kompleksitas[a],
                        Benchmark.angka(hasil[a]), Benchmark.ms(rata), Benchmark.angka(ulang[a]),
                        sama ? "MATCH" : "MISMATCH");
            }
        }
        System.out.println();
        tabel.cetak();
        System.out.println("Tiga algoritma pertama berjalan pada array acak, Binary Search pada array terurut menurut waktu."
                + " MinMaks mencari data tertua dahulu: jika belum melewati batas, pindai berhenti.");
    }

    private static int jalanPindai(int kode, String[] asli, String[] urut, String batas) {
        switch (kode) {
            case 0: return Koleksi.pindaiSequential(asli, batas);
            case 1: return Koleksi.pindaiMinMaks(asli, batas, false);
            case 2: return Koleksi.pindaiMinMaks(asli, batas, true);
            default: return Koleksi.pindaiBinary(urut, batas);
        }
    }

    private static double ukurRataRata(IntSupplier operasi, int ulang) {
        long jumlah = 0;
        long t0 = System.nanoTime();
        for (int i = 0; i < ulang; i++) {
            jumlah += operasi.getAsInt();
        }
        long t1 = System.nanoTime();
        sink = jumlah;
        return Benchmark.msDari(t0, t1) / ulang;
    }
}
