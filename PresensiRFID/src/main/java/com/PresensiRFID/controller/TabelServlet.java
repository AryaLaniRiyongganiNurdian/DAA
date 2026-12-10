package com.PresensiRFID.controller;

import com.PresensiRFID.util.DataMemori;
import com.PresensiRFID.util.Db;
import com.PresensiRFID.util.Penyimpanan;
import com.PresensiRFID.util.Searching;
import com.PresensiRFID.util.Sorting;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * GET /api/tabel menyajikan riwayat, mahasiswa, dan dosen dari DataMemori.
 * Pencarian NIM persis (M1) memakai Binary Search iteratif O(log n) saat cache siap,
 * yang lebih cepat daripada Sequential Search pada benchmark satu kunci.
 */
@WebServlet("/api/tabel")
public class TabelServlet extends HttpServlet {

    private static final int UKURAN_HALAMAN = 20;

    private static final Comparator<String> TEKS = String.CASE_INSENSITIVE_ORDER;
    private static final Comparator<String[]> ID = (a, b) -> bandingAngka(a[0], b[0]);

    private enum Cara { AWALAN, ANGKA }

    /** Kolom yang bisa dicari. urutan = kunci sort yang membuat data terurut menurut kolom ini. */
    private static final class Kolom {
        final int idx;
        final Cara cara;
        final String urutan;

        Kolom(int idx, Cara cara, String urutan) {
            this.idx = idx;
            this.cara = cara;
            this.urutan = urutan;
        }

        /** Negatif jika nilai baris berada sebelum kata kunci, nol jika cocok, positif jika sesudahnya. */
        int banding(String[] baris, String q) {
            String nilai = isi(baris, idx);
            switch (cara) {
                case ANGKA:
                    return bandingAngka(nilai, q);
                default:
                    String awal = nilai.length() > q.length() ? nilai.substring(0, q.length()) : nilai;
                    return TEKS.compare(awal, q);
            }
        }
    }

    private static final class Def {
        final DataMemori.Tabel tabel;
        final Function<String[], Map<String, Object>> pemeta;
        final Kolom cariBawaan;
        final Map<String, Comparator<String[]>> urutan = new HashMap<>();
        final Map<String, Kolom> cari = new HashMap<>();

        Def(DataMemori.Tabel tabel, Function<String[], Map<String, Object>> pemeta, Kolom cariBawaan) {
            this.tabel = tabel;
            this.pemeta = pemeta;
            this.cariBawaan = cariBawaan;
        }
    }

    private static final Map<String, Def> DEF = new HashMap<>();

    static {
        // mahasiswa: nim, nama, kelas, uid_rfid
        Def mhs = new Def(DataMemori.MAHASISWA, TabelServlet::barisMahasiswa, new Kolom(0, Cara.AWALAN, "nim"));
        mhs.urutan.put("nim", DataMemori.BERDASAR_NIM);
        mhs.urutan.put("nama", teks(1, 0));
        mhs.urutan.put("kelas", teks(2, 0));
        mhs.urutan.put("kartu", DataMemori.BERDASAR_UID);
        mhs.cari.put("nim", new Kolom(0, Cara.AWALAN, "nim"));
        mhs.cari.put("nama", new Kolom(1, Cara.AWALAN, "nama"));
        mhs.cari.put("kelas", new Kolom(2, Cara.AWALAN, "kelas"));
        mhs.cari.put("kartu", new Kolom(3, Cara.AWALAN, "kartu"));
        DEF.put("mahasiswa", mhs);

        // dosen: nip, nama, email
        Def dsn = new Def(DataMemori.DOSEN, TabelServlet::barisDosen, new Kolom(0, Cara.AWALAN, "nip"));
        dsn.urutan.put("nip", teks(0));
        dsn.urutan.put("nama", teks(1, 0));
        dsn.urutan.put("email", teks(2, 0));
        dsn.cari.put("nip", new Kolom(0, Cara.AWALAN, "nip"));
        dsn.cari.put("nama", new Kolom(1, Cara.AWALAN, "nama"));
        dsn.cari.put("email", new Kolom(2, Cara.AWALAN, "email"));
        DEF.put("dosen", dsn);

        // log: id_log, nim, nama, ruangan, masuk, keluar, durasi
        Def log = new Def(DataMemori.LOG, TabelServlet::barisLog, new Kolom(1, Cara.AWALAN, "nim"));
        log.urutan.put("id", ID);
        log.urutan.put("nim", teks(1).thenComparing(ID));
        log.urutan.put("mahasiswa", teks(2, 1).thenComparing(ID));
        log.urutan.put("ruangan", teks(3).thenComparing(ID));
        log.urutan.put("masuk", teks(4).thenComparing(ID));
        log.urutan.put("keluar", teks(5).thenComparing(ID));
        log.cari.put("nim", new Kolom(1, Cara.AWALAN, "nim"));
        log.cari.put("nama", new Kolom(2, Cara.AWALAN, "mahasiswa"));
        log.cari.put("ruangan", new Kolom(3, Cara.AWALAN, "ruangan"));
        log.cari.put("id", new Kolom(0, Cara.ANGKA, "id"));
        DEF.put("log", log);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Auth.isLoggedIn(request)) {
            kirimError(response, HttpServletResponse.SC_UNAUTHORIZED, "Silakan login terlebih dahulu.");
            return;
        }

        String jenis = bersih(request.getParameter("jenis"));
        String nim = bersih(request.getParameter("nim"));      // pencarian persis, dipakai form Input Manual
        String sort = bersih(request.getParameter("sort")).toLowerCase();
        String dirParam = bersih(request.getParameter("dir")).toLowerCase();
        String kolom = bersih(request.getParameter("kolom")).toLowerCase();
        String cari = bersih(request.getParameter("cari"));
        if (cari.length() > 100) {
            cari = cari.substring(0, 100);
        }
        int halaman = angka(request.getParameter("page"));

        Def def = DEF.get(jenis);
        if (def == null) {
            kirimError(response, HttpServletResponse.SC_BAD_REQUEST, "Jenis tabel tidak dikenal.");
            return;
        }

        // Tanpa parameter dir: log terbaru dulu (perilaku lama), tabel lain urut naik
        boolean turun = dirParam.isEmpty() ? jenis.equals("log") : dirParam.equals("desc");

        String[][] hasil;
        Penyimpanan.KUNCI.lock();
        try (Connection conn = Db.get()) {
            Comparator<String[]> cmp = def.urutan.get(sort);
            if (jenis.equals("mahasiswa") && !nim.isEmpty()) {
                hasil = cariNimPersis(def, conn, nim);
                halaman = 1;
            } else if (!cari.isEmpty()) {
                hasil = cariData(def, conn, def.cari.getOrDefault(kolom, def.cariBawaan), cari, sort, turun);
            } else {
                hasil = cmp == null ? def.tabel.mentah(conn) : def.tabel.terurut(conn, sort, turun, cmp);
            }
        } catch (SQLException e) {
            log("Error tabel", e);
            kirimError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
            return;
        } finally {
            Penyimpanan.KUNCI.unlock();
        }

        // Petakan hanya baris halaman yang diminta, maksimal 20 dari seluruh hasil.
        long total = hasil.length;
        int totalHalaman = (int) Math.max(1, (total + UKURAN_HALAMAN - 1) / UKURAN_HALAMAN);
        int hal = Math.min(Math.max(halaman, 1), totalHalaman);
        int dari = (hal - 1) * UKURAN_HALAMAN;
        int sampai = Math.min(dari + UKURAN_HALAMAN, hasil.length);

        List<Map<String, Object>> baris = new ArrayList<>();
        for (int i = dari; i < sampai; i++) {
            baris.add(def.pemeta.apply(hasil[i]));
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("status", "success");
        out.put("total", total);
        out.put("page", hal);
        out.put("totalPages", totalHalaman);
        out.put("rows", baris);
        JsonUtil.write(response, HttpServletResponse.SC_OK, out);
    }

    private static String[][] cariNimPersis(Def def, Connection conn, String nim) throws SQLException {
        String[][] urut = def.tabel.terurut(conn, "nim", false, def.urutan.get("nim"));
        int i = Searching.binaryIteratif(urut, b -> TEKS.compare(b[0], nim));
        return i < 0 ? new String[0][] : new String[][]{urut[i]};
    }

    /**
     * M2 memakai dua Binary Search O(log n) untuk batas hasil, lebih cepat daripada pindai linear pada benchmark.
     * M3 mengurutkan ulang k hasil bila kolom berbeda, dengan Merge Sort stabil dan worst case O(k log k).
     */
    private static String[][] cariData(Def def, Connection conn, Kolom k, String q,
                                       String sort, boolean turun) throws SQLException {
        if (k.cara == Cara.ANGKA) {
            if (!q.matches("\\d{1,18}")) {
                return new String[0][];
            }
            q = String.valueOf(Long.parseLong(q));
        }
        final String kunci = q;
        String[][] urut = def.tabel.terurut(conn, k.urutan, false, def.urutan.get(k.urutan));
        String[][] hit = Searching.binary(urut, b -> k.banding(b, kunci));

        Comparator<String[]> cmp = def.urutan.get(sort);
        if (cmp == null) {
            return hit;
        }
        if (sort.equals(k.urutan)) {
            if (turun) {
                for (int i = 0, j = hit.length - 1; i < j; i++, j--) {
                    String[] tmp = hit[i];
                    hit[i] = hit[j];
                    hit[j] = tmp;
                }
            }
        } else {
            Sorting.mergeSort(hit, turun ? cmp.reversed() : cmp);
        }
        return hit;
    }

    // ------------------------------------------------------------------ pembanding
    private static String isi(String[] baris, int i) {
        return baris[i] == null ? "" : baris[i];
    }

    /** Urut menurut kolom-kolom berurutan (kolom pertama utama, berikutnya pemutus nilai sama). */
    private static Comparator<String[]> teks(int... kolom) {
        return (a, b) -> {
            for (int i : kolom) {
                int c = TEKS.compare(isi(a, i), isi(b, i));
                if (c != 0) {
                    return c;
                }
            }
            return 0;
        };
    }

    /** Membandingkan bilangan bulat positif tanpa awalan nol: lebih pendek berarti lebih kecil. */
    private static int bandingAngka(String x, String y) {
        return x.length() != y.length() ? x.length() - y.length() : x.compareTo(y);
    }

    // ------------------------------------------------------------------ pemeta baris
    private static Map<String, Object> barisLog(String[] b) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", Long.parseLong(b[0]));
        row.put("nim", b[1]);
        row.put("nama", b[2]);
        row.put("ruangan", b[3]);
        row.put("masuk", b[4]);
        row.put("keluar", b[5]);
        row.put("durasi", b[6]);
        return row;
    }

    private static Map<String, Object> barisMahasiswa(String[] b) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("nim", b[0]);
        row.put("nama", b[1]);
        row.put("kelas", b[2]);
        row.put("uid", b[3]);
        return row;
    }

    private static Map<String, Object> barisDosen(String[] b) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("nip", b[0]);
        row.put("nama", b[1]);
        row.put("email", b[2]);
        return row;
    }

    private static void kirimError(HttpServletResponse response, int status, String pesan) throws IOException {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("status", "error");
        err.put("message", pesan);
        JsonUtil.write(response, status, err);
    }

    private static String bersih(String s) {
        return s == null ? "" : s.trim();
    }

    private static int angka(String s) {
        try {
            return Integer.parseInt(s == null ? "1" : s.trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
