package aplikasi;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

/** Bagian DataMemori yang diperlukan untuk mengukur pembaruan dan penyaringan. */
public final class DataMemori {
    private static final Comparator<String> TEKS = String.CASE_INSENSITIVE_ORDER;
    public static final Comparator<String[]> BERDASAR_NIM = (a, b) -> TEKS.compare(a[0], b[0]);

    private DataMemori() {}

    public static String[][] saring(String[][] sumber, String[][] lama) {
        return Tabel.saring(sumber, lama);
    }

    public static final class Tabel {
        private record Urutan(String[][] baris, Comparator<String[]> cmp) {}
        private final Map<String, Urutan> terurut = new HashMap<>();
        private final int AMBANG_BATCH;
        private final boolean log = false;
        private String[][] data;
        private long idTerakhir;

        public Tabel(String[][] data, boolean batch) {
            this.data = data;
            // Paksa salah satu cabang terapkan agar kedua cara bisa dibandingkan pada k yang sama.
            this.AMBANG_BATCH = batch ? 0 : Integer.MAX_VALUE;
        }

        public void pasangCache(String kunci, String[][] baris, Comparator<String[]> cmp) {
            terurut.put(kunci, new Urutan(baris, cmp));
        }

        public String[][] data() {
            return data;
        }

        public String[][] cache(String kunci) {
            return terurut.get(kunci).baris();
        }

        public synchronized void tambahBaris(String[] baris) {
            if (data == null) {
                return;
            }
            String[][] baru = Arrays.copyOf(data, data.length + 1);
            baru[data.length] = baris;
            data = baru;
            terurut.replaceAll((k, u) -> new Urutan(Koleksi.sisip(u.baris(), baris, u.cmp()), u.cmp()));
            if (log) {
                idTerakhir = Math.max(idTerakhir, Long.parseLong(baris[0]));
            }
        }

        public synchronized void ganti(String[] lama, String[] baru) {
            if (data == null) {
                return;
            }
            for (int i = 0; i < data.length; i++) {
                if (data[i] == lama) {
                    String[][] salinan = data.clone();
                    salinan[i] = baru;
                    data = salinan;
                    terurut.replaceAll((k, u) -> new Urutan(
                            Koleksi.sisip(Koleksi.hapus(u.baris(), lama, u.cmp()), baru, u.cmp()), u.cmp()));
                    return;
                }
            }
        }

        public synchronized void terapkan(String[][] lama, String[][] baru) {
            if (data == null) {
                return;
            }
            if (baru.length < AMBANG_BATCH) {
                for (int i = 0; i < lama.length; i++) {
                    ganti(lama[i], baru[i]);
                }
                for (int i = lama.length; i < baru.length; i++) {
                    tambahBaris(baru[i]);
                }
                return;
            }

            String[][] sisa = saring(data, lama);
            String[][] gabungan = Arrays.copyOf(sisa, sisa.length + baru.length);
            System.arraycopy(baru, 0, gabungan, sisa.length, baru.length);
            data = gabungan;

            terurut.replaceAll((kunci, u) -> {
                String[][] tambahan = baru.clone();
                Sorting.mergeSort(tambahan, u.cmp());
                return new Urutan(Koleksi.gabung(saring(u.baris(), lama), tambahan, u.cmp()), u.cmp());
            });
        }

        private static String[][] saring(String[][] sumber, String[][] lama) {
            if (lama.length == 0) {
                return sumber;
            }
            String[][] hasil = new String[sumber.length][];
            int n = 0;
            for (String[] baris : sumber) {
                if (cariNim(lama, baris[0]) == null) {
                    hasil[n++] = baris;
                }
            }
            return Arrays.copyOf(hasil, n);
        }
    }

    public static String[] cariNim(String[][] mahasiswaUrut, String nim) {
        if (nim == null) {
            return null;
        }
        int i = Searching.binaryIteratif(mahasiswaUrut, b -> TEKS.compare(b[0], nim));
        return i < 0 ? null : mahasiswaUrut[i];
    }
}
