import aplikasi.DataMemori;
import aplikasi.DataMemori.Tabel;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

final class BenchmarkBatch {
    private static final int[] K_BATCH = {1, 2, 5, 10, 16, 25, 32, 50, 75, 100, 200, 500, 1000, 5000, 10000};
    private static final int[] K_SARING = {32, 100, 1000, 10000};
    private static final Comparator<String[]> NIM = DataMemori.BERDASAR_NIM;
    private static final String[] KUNCI = {"nim", "nama", "kelas"};
    private static final Map<String, Comparator<String[]>> PEMBANDING = Map.of(
            "nim", NIM,
            "nama", pembanding(1),
            "kelas", pembanding(2));

    private record Perubahan(String[][] lama, String[][] baru) {}
    private record Ukur<T>(T hasil, double ms, long byteTambahan) {}

    private BenchmarkBatch() {}

    static void titikTemu(String[][] sumber) {
        Map<String, String[][]> indeks = new HashMap<>();
        for (String kunci : KUNCI) {
            String[][] urut = sumber.clone();
            aplikasi.Sorting.mergeSort(urut, PEMBANDING.get(kunci));
            indeks.put(kunci, urut);
        }
        Set<String> nim = new HashSet<>();
        for (String[] baris : sumber) nim.add(baris[0]);
        System.out.println("BENCHMARK TITIK TEMU | Tabel mahasiswa | Kolom nim | N = " + Benchmark.angka(sumber.length));
        System.out.println("Satu pengukuran per sel. Biaya mencakup array data mentah dan semua cache yang ditentukan.");
        System.out.println("Perubahan uji sintetis dan memakai seed tetap. Pada k ganjil, campuran menambah satu baris lebih banyak.");
        System.out.println("Sisip dan hapus masing-masing mengalokasikan array baru pada setiap pemanggilan yang berhasil.");

        for (int jumlah : new int[]{1, 3}) {
            for (int skenario = 1; skenario <= 3; skenario++) {
                ujiTitikTemu(sumber, indeks, nim, jumlah, skenario);
            }
        }
    }

    private static void ujiTitikTemu(String[][] sumber, Map<String, String[][]> indeks,
                                    Set<String> nim, int cache, int skenario) {
        System.out.printf("%nBENCHMARK B%d | %d cache | N = %s%n",
                skenario, cache, Benchmark.angka(sumber.length));
        TabelAscii tabel = new TabelAscii("k", "Baru", "Diganti", "Satuan (ms)", "Batch (ms)",
                "Memori Satuan", "Memori Batch", "Tercepat", "Validasi");
        int pertama = -1;
        for (int k : K_BATCH) {
            if (k > sumber.length / 2) break;
            int ganti = skenario == 1 ? 0 : skenario == 2 ? k : k / 2;
            Perubahan perubahan = buatPerubahan(sumber, nim, k, ganti);
            Tabel satuan = tabel(sumber, indeks, cache, false);
            Tabel batch = tabel(sumber, indeks, cache, true);

            Ukur<Tabel> satu = ukur(() -> terapkan(satuan, perubahan));
            Ukur<Tabel> gabung = ukur(() -> terapkan(batch, perubahan));
            boolean batchMenang = gabung.ms() < satu.ms();
            if (batchMenang && pertama < 0) pertama = k;
            validasi(sumber, indeks, perubahan, cache, satu.hasil(), gabung.hasil());
            tabel.tambah(Benchmark.angka(k), Benchmark.angka(k - ganti), Benchmark.angka(ganti),
                    Benchmark.ms(satu.ms()), Benchmark.ms(gabung.ms()), Benchmark.mb(satu.byteTambahan()),
                    Benchmark.mb(gabung.byteTambahan()), batchMenang ? "Batch" : "Satuan", "MATCH");
        }
        tabel.cetak();
        System.out.println("Titik temu terukur pertama = " + (pertama < 0 ? "tidak ditemukan" : Benchmark.angka(pertama)));
    }

    private static Tabel tabel(String[][] sumber, Map<String, String[][]> indeks, int jumlah, boolean batch) {
        Tabel tabel = new Tabel(sumber, batch);
        for (int i = 0; i < jumlah; i++) {
            String kunci = KUNCI[i];
            tabel.pasangCache(kunci, indeks.get(kunci), PEMBANDING.get(kunci));
        }
        return tabel;
    }

    private static Tabel terapkan(Tabel tabel, Perubahan perubahan) {
        tabel.terapkan(perubahan.lama(), perubahan.baru());
        return tabel;
    }

    private static Perubahan buatPerubahan(String[][] sumber, Set<String> nim, int k, int jumlahGanti) {
        Random acak = new Random(Konfigurasi.SEED);
        String[][] lama = pilih(sumber, jumlahGanti, acak);
        String[][] baru = new String[k][];
        for (int i = 0; i < jumlahGanti; i++) {
            String[] awal = lama[i];
            String[] isi = sumber[acak.nextInt(sumber.length)];
            baru[i] = new String[]{awal[0], isi[1], isi[2], awal[3]};
        }
        Set<String> tambahan = new HashSet<>();
        for (int i = jumlahGanti; i < k; i++) {
            String[] contoh = sumber[acak.nextInt(sumber.length)];
            String kunci;
            do {
                String induk = contoh[0].substring(0, Math.min(14, contoh[0].length()));
                kunci = induk + (100000 + acak.nextInt(900000));
            } while (nim.contains(kunci) || !tambahan.add(kunci));
            baru[i] = new String[]{kunci, contoh[1], contoh[2], null};
        }
        return new Perubahan(lama, baru);
    }

    private static String[][] pilih(String[][] sumber, int jumlah, Random acak) {
        String[][] pilihan = new String[jumlah][];
        Set<Integer> terpilih = new HashSet<>();
        for (int i = 0; i < jumlah; i++) {
            int posisi;
            do {
                posisi = acak.nextInt(sumber.length);
            } while (!terpilih.add(posisi));
            pilihan[i] = sumber[posisi];
        }
        Arrays.sort(pilihan, NIM);
        return pilihan;
    }

    private static void validasi(String[][] sumber, Map<String, String[][]> indeks, Perubahan perubahan,
                                 int cache, Tabel satuan, Tabel batch) {
        Map<String, String[]> pengganti = new HashMap<>();
        for (int i = 0; i < perubahan.lama().length; i++) {
            pengganti.put(perubahan.lama()[i][0], perubahan.baru()[i]);
        }
        String[][] acuan = hasilAcuan(sumber, perubahan, pengganti);
        cocok(acuan, satuan.data(), "data mentah satuan");

        String[][] urutBatch = batch.data().clone();
        Arrays.sort(urutBatch, NIM);
        for (int i = 0; i < cache; i++) {
            String kunci = KUNCI[i];
            String[][] acuanCache = hasilAcuan(indeks.get(kunci), perubahan, pengganti);
            Arrays.sort(acuanCache, PEMBANDING.get(kunci));
            cocok(acuanCache, satuan.cache(kunci), "cache " + kunci + " satuan");
            cocok(acuanCache, batch.cache(kunci), "cache " + kunci + " batch");
            if (i == 0) cocok(acuanCache, urutBatch, "data mentah batch");
        }
    }

    private static String[][] hasilAcuan(String[][] sumber, Perubahan perubahan, Map<String, String[]> pengganti) {
        int ganti = perubahan.lama().length;
        String[][] hasil = Arrays.copyOf(sumber, sumber.length + perubahan.baru().length - ganti);
        for (int i = 0; i < sumber.length; i++) {
            hasil[i] = pengganti.getOrDefault(sumber[i][0], sumber[i]);
        }
        System.arraycopy(perubahan.baru(), ganti, hasil, sumber.length, perubahan.baru().length - ganti);
        return hasil;
    }

    static void penyaringan(String[][] asli) {
        String[][] urut = asli.clone();
        aplikasi.Sorting.mergeSort(urut, NIM);
        System.out.println("BENCHMARK PENYARINGAN BATCH | Tabel mahasiswa | Kolom nim | N = " + Benchmark.angka(asli.length));
        System.out.println("Keempat kandidat menerima sumber terurut NIM supaya perbandingan memakai masukan yang sama.");
        TabelAscii tabel = new TabelAscii("k", "Algoritma", "Kompleksitas", "Hasil", "Waktu (ms)",
                "Memori Tambahan", "Tercepat Terukur", "Validasi");
        for (int k : K_SARING) {
            if (k <= urut.length) ujiSaring(asli, urut, k, tabel);
        }
        tabel.cetak();
        System.out.println("Estimasi C2/C3 pada N > 100.000 = waktu sampel x rasio N x rasio k.");
        System.out.println("Sampel memakai 10.000 baris dan paling banyak 5.000 NIM hapus, semuanya ada pada sampel.");
    }

    private static void ujiSaring(String[][] asli, String[][] sumber, int k, TabelAscii tabel) {
        String[][] lama = pilih(sumber, k, new Random(Konfigurasi.SEED));
        String[][] acuan = acuanSaring(sumber, lama);
        boolean estimasi = sumber.length > Konfigurasi.BATAS_KUADRATIK;
        String[][] sampel = estimasi ? Arrays.copyOf(asli, Konfigurasi.UKURAN_KALIBRASI) : sumber;
        if (estimasi) Arrays.sort(sampel, NIM);
        int kSampel = estimasi ? Math.min(k, sampel.length / 2) : k;
        String[][] hapusSampel = estimasi ? pilih(sampel, kSampel, new Random(Konfigurasi.SEED)) : lama;
        String[][] acuanSampel = estimasi ? acuanSaring(sampel, hapusSampel) : acuan;
        double faktor = (double) sumber.length / sampel.length * ((double) k / kSampel);

        var c1 = ukur(() -> DataMemori.saring(sumber, lama));
        var c2 = ukur(() -> saringLinear(sampel, hapusSampel));
        var c3 = ukur(() -> hapusSatuan(sampel, hapusSampel));
        var c4 = ukur(() -> duaPenunjuk(sumber, lama));
        String[] nama = {"C1 Binary Search per baris", "C2 Sequential Search per baris",
                "C3 Hapus satu per satu", "C4 Dua penunjuk"};
        String[] kompleksitas = {"O(n log k)", "O(n*k)", "O(k*n)", "O(n + k)"};
        var hasil = java.util.List.of(c1, c2, c3, c4);

        int terbaik = 0;
        for (int i = 0; i < hasil.size(); i++) {
            boolean taksiran = estimasi && (i == 1 || i == 2);
            cocok(taksiran ? acuanSampel : acuan, hasil.get(i).hasil(), nama[i]);
            if (!taksiran && hasil.get(i).ms() < hasil.get(terbaik).ms()) terbaik = i;
        }
        for (int i = 0; i < hasil.size(); i++) {
            var h = hasil.get(i);
            boolean taksiran = estimasi && (i == 1 || i == 2);
            tabel.tambah(Benchmark.angka(k), nama[i], kompleksitas[i], taksiran ? "-" : Benchmark.angka(h.hasil().length),
                    taksiran ? "~" + Benchmark.ms(h.ms() * faktor) + " (estimasi)" : Benchmark.ms(h.ms()),
                    taksiran ? "-" : Benchmark.mb(h.byteTambahan()), i == terbaik ? "Ya" : "-",
                    taksiran ? "SKIP (sampel MATCH)" : "MATCH");
        }
    }

    private static String[][] acuanSaring(String[][] sumber, String[][] lama) {
        Set<String> dibuang = new HashSet<>();
        for (String[] baris : lama) dibuang.add(baris[0]);
        return Arrays.stream(sumber).filter(b -> !dibuang.contains(b[0])).toArray(String[][]::new);
    }

    private static String[][] saringLinear(String[][] sumber, String[][] lama) {
        String[][] hasil = new String[sumber.length][];
        int n = 0;
        for (String[] baris : sumber) {
            boolean buang = false;
            for (String[] target : lama) {
                if (NIM.compare(baris, target) == 0) {
                    buang = true;
                    break;
                }
            }
            if (!buang) hasil[n++] = baris;
        }
        return Arrays.copyOf(hasil, n);
    }

    private static String[][] hapusSatuan(String[][] sumber, String[][] lama) {
        String[][] hasil = sumber;
        for (String[] baris : lama) hasil = aplikasi.Koleksi.hapus(hasil, baris, NIM);
        return hasil;
    }

    private static String[][] duaPenunjuk(String[][] sumber, String[][] lama) {
        String[][] hasil = new String[sumber.length][];
        int i = 0;
        int j = 0;
        int n = 0;
        while (i < sumber.length && j < lama.length) {
            int cmp = NIM.compare(sumber[i], lama[j]);
            if (cmp < 0) {
                hasil[n++] = sumber[i++];
            } else if (cmp > 0) {
                j++;
            } else {
                i++;
                j++;
            }
        }
        System.arraycopy(sumber, i, hasil, n, sumber.length - i);
        return Arrays.copyOf(hasil, n + sumber.length - i);
    }

    private static Comparator<String[]> pembanding(int kolom) {
        return Comparator.<String[], String>comparing(b -> b[kolom] == null ? "" : b[kolom],
                String.CASE_INSENSITIVE_ORDER).thenComparing(NIM);
    }

    private static <T> Ukur<T> ukur(Supplier<T> operasi) {
        System.gc();
        long memori = Benchmark.memoriTerpakai();
        long mulai = System.nanoTime();
        T hasil = operasi.get();
        long akhir = System.nanoTime();
        return new Ukur<>(hasil, Benchmark.msDari(mulai, akhir), Benchmark.memoriTerpakai() - memori);
    }

    private static void cocok(String[][] acuan, String[][] hasil, String konteks) {
        if (!Arrays.equals(acuan, hasil)) throw new IllegalStateException("MISMATCH: " + konteks);
    }
}
