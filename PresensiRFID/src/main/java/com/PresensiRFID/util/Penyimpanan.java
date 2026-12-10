package com.PresensiRFID.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/** Kunci tunggal menjaga indeks presensi aktif dan urutan tulis MySQL lalu memori. */
public final class Penyimpanan {
    public static final ReentrantLock KUNCI = new ReentrantLock();

    public record Ruangan(String id, String nama, String tabel) {}
    public record Kunjungan(Ruangan ruangan, String nim, String masuk, int idAktif) {}

    private static final Comparator<String> TEKS = String.CASE_INSENSITIVE_ORDER;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss", Locale.ROOT);
    private static final Comparator<String[]> URUT_NIM = Comparator.comparing(b -> b[0], TEKS);
    private static final Comparator<String[]> URUT_WAKTU = Comparator
            .<String[], String>comparing(b -> b[1], Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(URUT_NIM);

    private static LocalDateTime jamAwal;
    private static long awalNanos;
    private static List<Ruangan> ruangan = List.of();

    // Baris di kedua indeks berbentuk {nim, waktu masuk, id aktif}.
    private static final Map<String, String[][]> PER_NIM = new HashMap<>();
    private static final Map<String, String[][]> PER_WAKTU = new HashMap<>();

    private Penyimpanan() {}

    /** M3 membangun indeks NIM dan waktu masuk dengan Merge Sort stabil O(n log n) per ruangan. */
    public static void siap(Connection conn) throws SQLException {
        if (jamAwal != null) {
            return;
        }
        // Simpan waktu kalender MySQL dan ukur waktu berlalu dengan jam monotonik JVM.
        LocalDateTime jamDb;
        long nanoDb;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT CURRENT_TIMESTAMP(6)")) {
            if (!rs.next()) {
                throw new SQLException("Waktu saat ini tidak tersedia dari MySQL.");
            }
            jamDb = parseWaktu(rs.getString(1));
            nanoDb = System.nanoTime();
        }

        List<Ruangan> daftar = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_ruangan, nama_ruangan, tabel_aktif FROM ruangan")) {
            while (rs.next()) {
                String tabel = rs.getString(3);
                if (tabel == null || !tabel.matches("[A-Za-z0-9_]+")) {
                    throw new SQLException("Nama tabel aktif tidak valid.");
                }
                daftar.add(new Ruangan(rs.getString(1), rs.getString(2), tabel));
            }
        }
        for (Ruangan r : daftar) {
            List<String[]> baris = new ArrayList<>();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT nim, waktu_masuk, id_aktif FROM " + r.tabel())) {
                while (rs.next()) {
                    baris.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3)});
                }
            }
            String[][] nim = baris.toArray(new String[0][]);
            Sorting.mergeSort(nim, URUT_NIM);
            String[][] waktu = nim.clone();
            Sorting.mergeSort(waktu, URUT_WAKTU);
            PER_NIM.put(r.id(), nim);
            PER_WAKTU.put(r.id(), waktu);
        }
        ruangan = List.copyOf(daftar);
        awalNanos = nanoDb;
        jamAwal = jamDb;
    }

    public static List<Ruangan> daftarRuangan() {
        return ruangan;
    }

    public static Ruangan cariRuangan(String id) {
        for (Ruangan r : ruangan) {
            if (r.id().equalsIgnoreCase(id)) {
                return r;
            }
        }
        return null;
    }

    public static LocalDateTime sekarang() {
        return jamAwal.plusNanos(System.nanoTime() - awalNanos).truncatedTo(ChronoUnit.SECONDS);
    }

    public static String teks(LocalDateTime waktu) {
        return waktu.format(FORMAT);
    }

    private static LocalDateTime parseWaktu(String waktu) {
        return LocalDateTime.parse(waktu.replace(' ', 'T'));
    }

    /** M1 mencari posisi dengan Binary Search O(log n) per ruangan, lebih cepat daripada pindai linear. */
    public static Kunjungan posisi(String nim) {
        for (Ruangan r : ruangan) {
            String[][] urut = aktifMenurutNim(r);
            int i = Searching.binaryIteratif(urut, b -> TEKS.compare(b[0], nim));
            if (i >= 0) {
                return kunjungan(r, urut[i]);
            }
        }
        return null;
    }

    public static String[][] aktifMenurutNim(Ruangan r) {
        return PER_NIM.get(r.id());
    }

    public static String[][] aktifMenurutWaktu(Ruangan r) {
        return PER_WAKTU.get(r.id());
    }

    /**
     * M11 mencari batas waktu dengan satu Binary Search O(log n), lalu membentuk k hasil dalam O(k).
     * Benchmark pencarian batas mencatat 0,0001 ms dibandingkan sekitar 28 sampai 30 ms untuk pindai linear.
     */
    public static List<Kunjungan> kedaluwarsa(Ruangan r, String batas) {
        String[][] urut = aktifMenurutWaktu(r);
        int akhir = Searching.batasBawah(urut, b -> b[1] == null ? 1 : b[1].compareTo(batas));
        List<Kunjungan> hasil = new ArrayList<>(akhir);
        for (int i = 0; i < akhir; i++) {
            hasil.add(kunjungan(r, urut[i]));
        }
        return hasil;
    }

    private static Kunjungan kunjungan(Ruangan r, String[] baris) {
        return new Kunjungan(r, baris[0], baris[1], Integer.parseInt(baris[2]));
    }

    public static Kunjungan tulisMasuk(Connection conn, Ruangan tujuan, String nim) throws SQLException {
        String masuk = teks(sekarang());
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO " + tujuan.tabel() + " (nim, waktu_masuk) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nim);
            ps.setString(2, masuk);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Kunjungan aktif tidak dapat disimpan.");
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException("ID kunjungan aktif tidak tersedia.");
                }
                return new Kunjungan(tujuan, nim, masuk, rs.getInt(1));
            }
        }
    }

    /** M6 menyisipkan baris ke indeks NIM dan waktu, O(log n) mencari lalu O(n) menggeser di tiap indeks. */
    public static void terapMasuk(Kunjungan k) {
        String[] baris = {k.nim(), k.masuk(), Integer.toString(k.idAktif())};
        String id = k.ruangan().id();
        PER_NIM.put(id, Koleksi.sisip(PER_NIM.get(id), baris, URUT_NIM));
        PER_WAKTU.put(id, Koleksi.sisip(PER_WAKTU.get(id), baris, URUT_WAKTU));
    }

    /** Tentukan ID log berikutnya dari maksimum tersimpan hasil M9. */
    public static String[] tulisKeluar(Connection conn, Kunjungan k, String nama) throws SQLException {
        long terakhir = DataMemori.LOG.idTerakhir(conn);
        if (terakhir == Long.MAX_VALUE) {
            throw new SQLException("ID riwayat sudah mencapai batas.");
        }
        long id = terakhir + 1;
        String keluar = teks(sekarang());
        String durasi = k.masuk() == null ? null : durasi(k.masuk(), keluar);
        try (PreparedStatement salin = conn.prepareStatement(
                "INSERT INTO log_presensi (id_log, nim, id_ruangan, waktu_masuk, waktu_keluar, durasi_kunjungan) "
                        + "VALUES (?, ?, ?, ?, ?, ?)");
             PreparedStatement hapus = conn.prepareStatement(
                     "DELETE FROM " + k.ruangan().tabel() + " WHERE id_aktif = ? AND nim = ?")) {
            salin.setLong(1, id);
            salin.setString(2, k.nim());
            salin.setString(3, k.ruangan().id());
            salin.setString(4, k.masuk());
            salin.setString(5, keluar);
            salin.setString(6, durasi);
            hapus.setInt(1, k.idAktif());
            hapus.setString(2, k.nim());
            if (salin.executeUpdate() != 1 || hapus.executeUpdate() != 1) {
                throw new SQLException("Kunjungan aktif tidak dapat dipindahkan ke riwayat.");
            }
        }
        String ruang = k.ruangan().nama() == null ? k.ruangan().id() : k.ruangan().nama();
        String mahasiswa = nama == null ? DataMemori.TIDAK_ADA_MAHASISWA : nama;
        return new String[]{Long.toString(id), k.nim(), mahasiswa, ruang, DataMemori.potongPecahan(k.masuk()), keluar, durasi};
    }

    /** M7 menghapus baris dari dua indeks, O(log n) mencari lalu O(n) menggeser di tiap indeks. */
    public static void terapKeluar(Kunjungan k, String[] log) {
        String[] baris = {k.nim(), k.masuk(), Integer.toString(k.idAktif())};
        String id = k.ruangan().id();
        PER_NIM.put(id, Koleksi.hapus(PER_NIM.get(id), baris, URUT_NIM));
        PER_WAKTU.put(id, Koleksi.hapus(PER_WAKTU.get(id), baris, URUT_WAKTU));
        DataMemori.LOG.tambahBaris(log);
    }

    private static String durasi(String masuk, String keluar) {
        long detik = Duration.between(parseWaktu(masuk), parseWaktu(keluar)).getSeconds();
        detik = Math.max(0, Math.min(detik, 838L * 3600 + 59 * 60 + 59));
        return String.format(Locale.ROOT, "%02d:%02d:%02d", detik / 3600, (detik % 3600) / 60, detik % 60);
    }

    public static void mulai(Connection conn) throws SQLException {
        conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
        conn.setAutoCommit(false);
    }

    public static void rollback(Connection conn, Exception penyebab) {
        try {
            conn.rollback();
        } catch (SQLException e) {
            penyebab.addSuppressed(e);
        }
    }
}
