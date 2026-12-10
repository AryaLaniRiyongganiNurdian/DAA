import java.sql.SQLException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.ToIntFunction;

final class BenchmarkKolom {
    private static final Comparator<String> TEKS = String.CASE_INSENSITIVE_ORDER;
    private static final Comparator<String> EMAIL = Comparator.nullsFirst(TEKS);
    private static final Comparator<String[]> BERDASAR_UID = (a, b) -> {
        int c = TEKS.compare(uid(a), uid(b));
        return c != 0 ? c : aplikasi.DataMemori.BERDASAR_NIM.compare(a, b);
    };
    private static final Comparator<String[]> BERDASAR_EMAIL = Comparator.comparing(b -> b[0], EMAIL);
    private static volatile long sink;

    private record Kartu(String uid, int urut) {}

    private BenchmarkKolom() {}

    static void jalankan(int menu, int n, boolean kartu) throws SQLException {
        String[][] data = kartu ? DataTambahan.uid(n) : DataTambahan.email(n);
        String info = (kartu ? "Tabel mahasiswa | Kolom uid_rfid" : "Tabel dosen | Kolom email")
                + " | N = " + Benchmark.angka(data.length) + " | Sumber MySQL (data tersimpan)";
        Comparator<String[]> cmp = kartu ? BERDASAR_UID : BERDASAR_EMAIL;
        switch (menu) {
            case 3 -> sorting(data, cmp, info, kartu);
            case 4 -> searching(data, cmp, info, kartu);
            case 9 -> duplikat(data, info);
            default -> throw new IllegalArgumentException("Pilih menu 3, 4 atau 9 untuk UID dan 3 atau 4 untuk email");
        }
    }

    private static String uid(String[] baris) {
        return baris[3] == null ? "" : baris[3];
    }

    private static void sorting(String[][] asli, Comparator<String[]> cmp, String info, boolean kartu) {
        System.out.println("BENCHMARK SORTING | " + info);
        if (kartu) System.out.println("UID kosong = " + Benchmark.angka(Arrays.stream(asli).filter(b -> uid(b).isEmpty()).count())
                + ". Pembanding menyamakan null dengan teks kosong dan memecah nilai sama dengan NIM.");
        TabelAscii tabel = new TabelAscii("Algoritma", "Paradigma", "Kompleksitas",
                "Space (teori)", "Waktu (ms)", "Memori Tambahan", "Validasi");
        for (int k = 0; k < Sorting.DAFTAR.length; k++) {
            String[] d = Sorting.DAFTAR[k];
            boolean estimasi = Sorting.kuadratik(k) && asli.length > Konfigurasi.BATAS_KUADRATIK;
            int ukuran = estimasi ? Konfigurasi.UKURAN_KALIBRASI : asli.length;
            String[][] salinan = Arrays.copyOf(asli, ukuran);
            if (!estimasi) System.gc();
            long m0 = Benchmark.memoriTerpakai();
            long t0 = System.nanoTime();
            UrutPembanding.jalankan(k, salinan, cmp);
            long t1 = System.nanoTime();
            long memori = Benchmark.memoriTerpakai() - m0;
            String[][] acuan = Arrays.copyOf(asli, ukuran);
            Arrays.sort(acuan, cmp);
            for (int i = 0; i < ukuran; i++) {
                if (cmp.compare(acuan[i], salinan[i]) != 0) {
                    throw new IllegalStateException("INVALID: " + d[0]);
                }
            }
            double rasio = (double) asli.length / ukuran;
            double waktu = Benchmark.msDari(t0, t1) * rasio * rasio;
            tabel.tambah(d[0], d[1], d[2], d[3],
                    estimasi ? "~" + Benchmark.ms(waktu) + " (estimasi)" : Benchmark.ms(waktu),
                    estimasi ? "-" : Benchmark.mb(memori), estimasi ? "SKIP" : "VALID");
        }
        tabel.cetak();
        System.out.println("Estimasi di atas N = 100.000 memakai sampel 10.000 x (N / 10.000)^2.");
        System.out.println("Memori tambahan dipengaruhi Garbage Collector.");
    }

    private static void searching(String[][] asli, Comparator<String[]> cmp, String info, boolean kartu) {
        System.out.println("BENCHMARK SEARCHING | " + info);
        Function<String[], String> kunci = kartu ? BenchmarkKolom::uid : b -> b[0];
        Comparator<String> cmpKunci = kartu ? TEKS : EMAIL;
        String[][] urut = asli.clone();
        aplikasi.Sorting.mergeSort(urut, cmp);
        int n = asli.length;
        int pertama = 0;
        int acak = new Random(Konfigurasi.SEED).nextInt(n);
        int tengah = (n - 1) >>> 1;
        if (kartu) {
            // UID kosong berada di indeks, tetapi DataMemori.cariUid menolaknya sebagai target.
            pertama = uidTerisi(asli, pertama);
            acak = uidTerisi(asli, acak);
            tengah = uidTerisi(urut, tengah);
        }
        String[] target = {kunci.apply(asli[pertama]), kunci.apply(asli[acak]), "~TIDAK_ADA", kunci.apply(urut[tengah])};
        String[] skenario = {"Best (awal)", "Average (acak)", "Worst (tidak ditemukan)", "Best Binary (tengah)"};
        TabelAscii tabel = new TabelAscii("Skenario", "Algoritma", "Kompleksitas", "Indeks",
                "Rata-rata Waktu (ms)", "Ulangan", "Validasi");

        for (int i = 0; i < target.length; i++) {
            String t = target[i];
            ToIntFunction<String[]> banding = b -> cmpKunci.compare(kunci.apply(b), t);
            IntSupplier seq = () -> sequential(asli, banding);
            IntSupplier bin = () -> aplikasi.Searching.binaryIteratif(urut, banding);
            IntSupplier rek = () -> rekursif(urut, banding, 0, n - 1);
            int s = seq.getAsInt();
            int b = bin.getAsInt();
            int r = rek.getAsInt();
            if ((s < 0) != (b < 0) || b != r || (s >= 0 && (banding.applyAsInt(asli[s]) != 0
                    || banding.applyAsInt(urut[b]) != 0))) {
                throw new IllegalStateException("MISMATCH: " + skenario[i]);
            }
            int ulangSeq = i == 0 ? Konfigurasi.ULANG_CEPAT : Konfigurasi.ULANG_LAMBAT;
            double wSeq = rata(seq, ulangSeq);
            double wBin = rata(bin, Konfigurasi.ULANG_CEPAT);
            double wRek = rata(rek, Konfigurasi.ULANG_CEPAT);
            tabel.tambah(skenario[i], "Sequential Search", "O(n)", Benchmark.angka(s),
                    Benchmark.ms(wSeq), Benchmark.angka(ulangSeq), "MATCH");
            tabel.tambah(skenario[i], "Binary Iteratif", "O(log n)", Benchmark.angka(b),
                    Benchmark.ms(wBin), Benchmark.angka(Konfigurasi.ULANG_CEPAT), "MATCH");
            tabel.tambah(skenario[i], "Binary Rekursif", "O(log n)", Benchmark.angka(r),
                    Benchmark.ms(wRek), Benchmark.angka(Konfigurasi.ULANG_CEPAT), "MATCH");
        }
        tabel.cetak();
        if (kartu) System.out.println("Jika target dari posisi awal, acak, atau tengah kosong, ambil UID terisi berikutnya.");
        System.out.println("Sequential Search memakai array acak. Pencarian biner memakai array hasil Merge Sort.");
        if (kartu) System.out.println("Untuk cek satu UID, indeks yang dikembalikan memberi baris pemilik pada data dengan UID unik.");
    }

    private static int uidTerisi(String[][] data, int mulai) {
        for (int i = 0; i < data.length; i++) {
            int indeks = (mulai + i) % data.length;
            if (!uid(data[indeks]).isEmpty()) return indeks;
        }
        throw new IllegalStateException("Tidak ada UID terisi di sampel");
    }

    private static int sequential(String[][] a, ToIntFunction<String[]> banding) {
        for (int i = 0; i < a.length; i++) {
            if (banding.applyAsInt(a[i]) == 0) return i;
        }
        return -1;
    }

    private static int rekursif(String[][] a, ToIntFunction<String[]> banding, int kiri, int kanan) {
        if (kiri > kanan) return -1;
        int tengah = (kiri + kanan) >>> 1;
        int c = banding.applyAsInt(a[tengah]);
        if (c == 0) return tengah;
        return c < 0 ? rekursif(a, banding, tengah + 1, kanan) : rekursif(a, banding, kiri, tengah - 1);
    }

    private static double rata(IntSupplier operasi, int ulang) {
        long jumlah = 0;
        long t0 = System.nanoTime();
        for (int i = 0; i < ulang; i++) jumlah += operasi.getAsInt();
        long t1 = System.nanoTime();
        sink = jumlah;
        return Benchmark.msDari(t0, t1) / ulang;
    }

    private static void duplikat(String[][] data, String info) {
        Kartu[] kartu = new Kartu[data.length];
        int terisi = 0;
        for (int i = 0; i < data.length; i++) {
            String uid = uid(data[i]);
            if (!uid.isEmpty()) kartu[terisi++] = new Kartu(uid, i);
        }
        Kartu[] berkas = Arrays.copyOf(kartu, terisi);
        String[] uidMenu = Arrays.stream(berkas).map(b -> b.uid().toUpperCase(Locale.ROOT)).toArray(String[]::new);
        String sumber = info + " | UID terisi = " + Benchmark.angka(terisi);
        BenchmarkLanjutan.duplikat(uidMenu, sumber);

        System.out.println("BENCHMARK DETEKSI DUPLIKAT UID APLIKASI | " + sumber);
        Kartu[] salinan = berkas.clone();
        Comparator<Kartu> cmp = Comparator.comparing(Kartu::uid, TEKS).thenComparingInt(Kartu::urut);
        System.gc();
        long memori = Benchmark.memoriTerpakai();
        long mula = System.nanoTime();
        aplikasi.Sorting.mergeSort(salinan, cmp);
        int duplikat = 0;
        for (int i = 1; i < salinan.length; i++) {
            if (TEKS.compare(salinan[i - 1].uid(), salinan[i].uid()) == 0) duplikat++;
        }
        long akhir = System.nanoTime();
        long tambahan = Benchmark.memoriTerpakai() - memori;
        long acuan = uidMenu.length - Arrays.stream(uidMenu).distinct().count();
        if (duplikat != acuan) throw new IllegalStateException("MISMATCH: duplikat UID aplikasi");
        TabelAscii tabel = new TabelAscii("Algoritma", "Kompleksitas", "Hasil", "Waktu (ms)", "Memori Tambahan", "Validasi");
        tabel.tambah("Merge Sort + cek tetangga (aplikasi)", "O(n log n)", Benchmark.angka(duplikat),
                Benchmark.ms(Benchmark.msDari(mula, akhir)), Benchmark.mb(tambahan), "MATCH");
        tabel.cetak();
        System.out.println("UID kosong dilewati seperti pada kandidat kartu impor. Sampel tabel mahasiswa memiliki batasan UID unik.");
    }
}
