package com.PresensiRFID.controller;

import com.PresensiRFID.model.MahasiswaAbsensi;
import com.PresensiRFID.util.CatatanHarian;
import com.PresensiRFID.util.DataMemori;
import com.PresensiRFID.util.Db;
import com.PresensiRFID.util.KartuTerakhir;
import com.PresensiRFID.util.Penghitung;
import com.PresensiRFID.util.Penyimpanan;
import com.PresensiRFID.util.Penyimpanan.Kunjungan;
import com.PresensiRFID.util.Penyimpanan.Ruangan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

/** Reader mengirim formulir UID dan ID ruangan ke POST /proses_rfid. */
@WebServlet("/proses_rfid")
public class AbsensiServlet extends HttpServlet {

    private static final int PORT_READER = Integer.getInteger("kitahadir.reader.port", 8080);
    private static final String TOKEN_READER = System.getenv("KITAHADIR_READER_TOKEN");

    public static final Penghitung TOTAL_TAP = new Penghitung();

    private record Hasil(int status, String kategori, String pesan) {}
    private record Proses(Hasil hasil, Runnable terap) {}

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        // Periksa port soket penerima setelah Tomcat memetakan request ke servlet ini.
        if (request.getLocalPort() != PORT_READER) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String token = request.getHeader("X-Reader-Token");
        if (TOKEN_READER == null || TOKEN_READER.isBlank() || token == null
                || !MessageDigest.isEqual(TOKEN_READER.getBytes(StandardCharsets.UTF_8),
                        token.getBytes(StandardCharsets.UTF_8))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        super.service(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");

        String uid = request.getParameter("uid");
        String idRuangan = request.getParameter("id_ruangan");
        if (uid == null || uid.isBlank() || idRuangan == null || idRuangan.isBlank()) {
            kirim(response, new Hasil(400, "error", "Parameter tidak lengkap."));
            return;
        }
        uid = uid.trim().toUpperCase(Locale.ROOT);
        idRuangan = idRuangan.trim();
        TOTAL_TAP.tambah();

        Hasil hasil = null;
        Penyimpanan.KUNCI.lock();
        try (Connection conn = Db.get()) {
            Penyimpanan.siap(conn);
            Penyimpanan.mulai(conn);
            try {
                Proses calon = proses(conn, uid, idRuangan);
                conn.commit();
                hasil = calon.hasil();
                if (calon.terap() != null) {
                    calon.terap().run();
                }
                if ("kartu_baru".equals(hasil.kategori())) {
                    KartuTerakhir.simpan(uid);
                }
            } catch (SQLException e) {
                Penyimpanan.rollback(conn, e);
                throw e;
            }
        } catch (SQLException e) {
            log("Error proses_rfid", e);
            if (hasil == null) {
                kirim(response, new Hasil(500, "error", "Hasil tap belum dapat dikonfirmasi. Periksa dashboard."));
                return;
            }
        } finally {
            Penyimpanan.KUNCI.unlock();
        }

        CatatanHarian.UTAMA.tulisCatatan(CatatanHarian.sekarang(),
                "RFID " + idRuangan + " | " + hasil.pesan() + " | kartu " + MahasiswaAbsensi.maskingUid(uid));
        kirim(response, hasil);
    }

    /**
     * M1 memakai Binary Search O(log n) untuk UID dan posisi per ruangan, mengungguli Sequential Search.
     * Setelah commit, M6/M7 mencari posisi dalam O(log n) lalu menggeser O(n), mengungguli cari linear lalu geser.
     */
    private Proses proses(Connection conn, String uid, String idRuangan) throws SQLException {
        String[] mahasiswa = DataMemori.cariUid(conn, uid);
        if (mahasiswa == null) {
            return new Proses(new Hasil(409, "kartu_baru", "Kartu belum terdaftar"), null);
        }
        Ruangan tujuan = Penyimpanan.cariRuangan(idRuangan);
        if (tujuan == null) {
            return new Proses(new Hasil(409, "tolak", "Ruangan tidak valid!"), null);
        }

        Kunjungan aktif = Penyimpanan.posisi(mahasiswa[0]);
        if (aktif == null) {
            Kunjungan baru = Penyimpanan.tulisMasuk(conn, tujuan, mahasiswa[0]);
            return new Proses(new Hasil(200, "masuk", "MASUK " + mahasiswa[1]),
                    () -> Penyimpanan.terapMasuk(baru));
        }
        if (aktif.ruangan().id().equals(tujuan.id())) {
            String[] log = Penyimpanan.tulisKeluar(conn, aktif, mahasiswa[1]);
            return new Proses(new Hasil(200, "keluar", "KELUAR " + mahasiswa[1]),
                    () -> Penyimpanan.terapKeluar(aktif, log));
        }
        return new Proses(new Hasil(409, "tolak", "Masih berada di " + aktif.ruangan().nama() + "!"), null);
    }

    private void kirim(HttpServletResponse response, Hasil hasil) throws IOException {
        response.setStatus(hasil.status());
        response.setHeader("X-Presensi-Hasil", hasil.kategori());
        response.getWriter().print(hasil.pesan());
    }
}
