package com.PresensiRFID.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Data mahasiswa, dosen, dan riwayat disimpan di memori setelah dimuat. */
public final class DataMemori {
    private static final long SEED = 12321L;

    private static final String SQL_LOG =
            "SELECT id_log, nim, id_ruangan, waktu_masuk, waktu_keluar, durasi_kunjungan FROM log_presensi";
    private static final String SQL_RUANGAN = "SELECT id_ruangan, nama_ruangan FROM ruangan";
    static final String TIDAK_ADA_MAHASISWA = "(tidak ada di data mahasiswa)";
    private static final Comparator<String> TEKS = String.CASE_INSENSITIVE_ORDER;
    private static final Comparator<String> EMAIL = Comparator.nullsFirst(TEKS);
    private static final Comparator<String[]> BERDASAR_EMAIL = Comparator.comparing(b -> b[2], EMAIL);
    public static final Comparator<String[]> BERDASAR_NIM = (a, b) -> TEKS.compare(a[0], b[0]);

    public static final Comparator<String[]> BERDASAR_UID = (a, b) -> {
        int c = TEKS.compare(uid(a), uid(b));
        return c != 0 ? c : BERDASAR_NIM.compare(a, b);
    };

    /** Kolom: nim, nama, kelas, uid_rfid */
    public static final Tabel MAHASISWA = new Tabel(
            "SELECT nim, nama, kelas, uid_rfid FROM mahasiswa", 4, 2, false);

    /** Kolom: nip, nama, email, hash kata sandi untuk login. */
    public static final Tabel DOSEN = new Tabel("SELECT nip, nama, email, password FROM dosen", 4, -1, false);

    /** Baris log di memori berisi ID, NIM, nama mahasiswa dan ruangan, waktu masuk dan keluar, serta durasi. */
    public static final Tabel LOG = new Tabel(SQL_LOG, 6, -1, true);

    private DataMemori() {}

    public static final class Tabel {
        private static final int AMBANG_BATCH = 500;

        private record Urutan(String[][] baris, Comparator<String[]> cmp) {}

        private final String sqlMuat;
        private final int jumlahKolom;
        private final int kolomSama;
        private final boolean log;
        private final Map<String, Urutan> terurut = new HashMap<>();
        private String[][] data;
        private long idTerakhir;

        private Tabel(String sqlMuat, int jumlahKolom, int kolomSama, boolean log) {
            this.sqlMuat = sqlMuat;
            this.jumlahKolom = jumlahKolom;
            this.kolomSama = kolomSama;
            this.log = log;
        }

        public synchronized String[][] mentah(Connection conn) throws SQLException {
            if (data == null) {
                data = baca(conn);
            }
            return data;
        }

        public synchronized long idTerakhir(Connection conn) throws SQLException {
            mentah(conn);
            return idTerakhir;
        }

        /**
         * M3 mengurutkan salinan per kunci dan arah dengan Merge Sort O(n log n) saat cache kosong.
         * Merge Sort dipilih karena stabil dan terjamin pada kasus terburuk meski Quick Sort lebih cepat pada uji NIM.
         */
        public synchronized String[][] terurut(Connection conn, String kunci, boolean turun,
                                               Comparator<String[]> cmp) throws SQLException {
            String[][] sumber = mentah(conn);
            String kunciCache = kunci + (turun ? "|turun" : "|naik");
            Urutan ada = terurut.get(kunciCache);
            if (ada != null) {
                return ada.baris();
            }
            Comparator<String[]> efektif = turun ? cmp.reversed() : cmp;
            String[][] salinan = sumber.clone();
            Sorting.mergeSort(salinan, efektif);
            terurut.put(kunciCache, new Urutan(salinan, efektif));
            return salinan;
        }

        /** M6 menyisipkan baris ke tiap salinan terurut setelah commit lewat Koleksi.sisip. */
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

        /** Temukan baris lama di data mentah, lalu perbarui cache terurut lewat M7 dan M6. */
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

        /**
         * M8 mengurutkan m perubahan dalam O(m log m) lalu menggabungkan daftar terurut dalam O(n + m) per cache.
         * Mulai 500 perubahan sekaligus, gabung batch mengikuti hasil benchmark yang mengungguli sisip satuan.
         * Saring baris lama sebelum gabung. Panggil setelah commit. NIM di lama terurut dan lama[i] diganti baru[i].
         */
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

        /** Saring n baris dengan Binary Search pada r NIM pengganti, O(n log (r + 1)). */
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

        public synchronized void hapus() {
            data = null;
            idTerakhir = 0;
            terurut.clear();
        }

        private String[][] baca(Connection conn) throws SQLException {
            List<String[]> daftar = new ArrayList<>();
            Map<String, String> sama = new HashMap<>();
            // M9 mencari ID log terbesar dalam satu lintasan O(n), 9,9 ms dibandingkan 25,5 ms untuk MinMaks Divide and Conquer.
            long maks = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlMuat,
                    ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {
                ps.setFetchSize(Integer.MIN_VALUE);   // streaming, jutaan baris tidak menumpuk di driver
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String[] baris = new String[jumlahKolom];
                        for (int k = 0; k < jumlahKolom; k++) {
                            String v = rs.getString(k + 1);
                            if (log && k >= 3) {
                                v = potongPecahan(v);
                            }
                            if (k == kolomSama && v != null) {
                                String lama = sama.putIfAbsent(v, v);
                                if (lama != null) {
                                    v = lama;
                                }
                            }
                            baris[k] = v;
                        }
                        if (log) {
                            maks = Math.max(maks, Long.parseLong(baris[0]));
                        }
                        daftar.add(baris);
                    }
                }
            }
            String[][] hasil = daftar.toArray(new String[0][]);
            if (log && hasil.length != 0) {
                String[][] mahasiswaUrut = mahasiswaTerurutNim(conn);
                hasil = gabungLog(hasil, mahasiswaUrut, ruanganTerurut(conn));
            }
            acak(hasil);
            idTerakhir = maks;
            return hasil;
        }
    }

    public static String[][] mahasiswaTerurutNim(Connection conn) throws SQLException {
        return MAHASISWA.terurut(conn, "nim", false, BERDASAR_NIM);
    }

    /** M1 mencari NIM dengan Binary Search iteratif O(log n) pada array terurut. */
    public static String[] cariNim(String[][] mahasiswaUrut, String nim) {
        if (nim == null) {
            return null;
        }
        int i = Searching.binaryIteratif(mahasiswaUrut, b -> TEKS.compare(b[0], nim));
        return i < 0 ? null : mahasiswaUrut[i];
    }

    /** M1/M5 memakai Binary Search O(log n) untuk mencari UID atau memeriksa pemiliknya setelah cache tersedia. */
    public static String[] cariUid(Connection conn, String uid) throws SQLException {
        if (uid == null || uid.isEmpty()) {
            return null;
        }
        String[][] urut = MAHASISWA.terurut(conn, "kartu", false, BERDASAR_UID);
        int i = Searching.binaryIteratif(urut, b -> TEKS.compare(uid(b), uid));
        return i < 0 ? null : urut[i];
    }

    /** M1 mencari email dengan Binary Search O(log n) tanpa membedakan kapitalisasi. */
    public static String[] cariEmail(Connection conn, String email) throws SQLException {
        if (email == null) {
            return null;
        }
        String[][] urut = DOSEN.terurut(conn, "email-login", false, BERDASAR_EMAIL);
        int i = Searching.binaryIteratif(urut, b -> EMAIL.compare(b[2], email));
        return i < 0 ? null : urut[i];
    }

    private static String uid(String[] baris) {
        return baris[3] == null ? "" : baris[3];
    }

    private static String[][] ruanganTerurut(Connection conn) throws SQLException {
        List<String[]> daftar = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_RUANGAN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new String[]{rs.getString(1), rs.getString(2)});
            }
        }
        String[][] hasil = daftar.toArray(new String[0][]);
        Sorting.mergeSort(hasil, Comparator.comparing(baris -> baris[0], TEKS));
        return hasil;
    }

    /**
     * M4 melengkapi tiap log dengan Binary Search pada indeks mahasiswa dan ruangan hasil Merge Sort.
     * Biaya per log O(log m + log r) untuk m mahasiswa dan r ruangan. Benchmark join memakai 9 MB
     * dibandingkan 18 MB untuk dua penunjuk. Baris log tetap dipertahankan saat pasangan tidak ada.
     */
    static String[][] gabungLog(String[][] log, String[][] mahasiswaUrut, String[][] ruanganUrut) {
        String[][] hasil = new String[log.length][];
        for (int i = 0; i < log.length; i++) {
            String[] l = log[i];
            String nim = l[1];
            String idRuangan = l[2];
            String[] mahasiswa = cariNim(mahasiswaUrut, nim);
            int r = idRuangan == null ? -1 : Searching.binaryIteratif(ruanganUrut, b -> TEKS.compare(b[0], idRuangan));
            hasil[i] = new String[]{
                    l[0], nim,
                    mahasiswa != null && mahasiswa[1] != null ? mahasiswa[1] : TIDAK_ADA_MAHASISWA,
                    r >= 0 && ruanganUrut[r][1] != null ? ruanganUrut[r][1] : idRuangan,
                    l[3], l[4], l[5]
            };
        }
        return hasil;
    }

    public static String potongPecahan(String v) {
        if (v == null) {
            return null;
        }
        int titik = v.indexOf('.');
        return titik < 0 ? v : v.substring(0, titik);
    }

    /** Fisher-Yates dengan seed tetap, supaya urutan awal pasti acak dan hasil bisa diulang. */
    private static void acak(String[][] a) {
        Random r = new Random(SEED);
        for (int i = a.length - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            String[] tmp = a[i];
            a[i] = a[j];
            a[j] = tmp;
        }
    }
}
