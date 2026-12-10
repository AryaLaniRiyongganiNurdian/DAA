package com.PresensiRFID.controller;

import com.PresensiRFID.model.MahasiswaAbsensi;
import com.PresensiRFID.model.NimTidakValidException;
import com.PresensiRFID.model.Pengguna;
import com.PresensiRFID.util.CatatanHarian;
import com.PresensiRFID.util.DataMemori;
import com.PresensiRFID.util.Db;
import com.PresensiRFID.util.Penyimpanan;
import com.PresensiRFID.util.Penyimpanan.Kunjungan;
import com.PresensiRFID.util.Penyimpanan.Ruangan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Objects;

/**
 * Presensi manual mencari NIM dan posisi lewat M1 serta memeriksa UID lewat M5.
 * Binary Search O(log n) per kunci dan indeks lebih cepat daripada pencarian linear.
 * M6/M7 memperbarui array terurut setelah commit, dengan O(log n) mencari dan O(n)
 * menggeser. Benchmark sisip dan hapus mengungguli pencarian linear sebelum menggeser.
 */
@WebServlet(urlPatterns = {"/api/masuk", "/api/keluar"})
public class PresensiServlet extends HttpServlet {

    private static class InputException extends Exception {
        final int status;
        InputException(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private record HasilPresensi(String pesan, String catatan, Runnable terap) {}

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        Pengguna dosen = Auth.dosen(request);
        if (dosen == null) {
            JsonUtil.write(response, HttpServletResponse.SC_UNAUTHORIZED, JsonUtil.msg("error", "Silakan login terlebih dahulu."));
            return;
        }

        boolean masuk = "/api/masuk".equals(request.getServletPath());

        HasilPresensi hasil = null;
        Penyimpanan.KUNCI.lock();
        try (Connection conn = Db.get()) {
            Penyimpanan.siap(conn);
            Penyimpanan.mulai(conn);
            try {
                HasilPresensi calon = masuk ? prosesMasuk(conn, request, dosen) : prosesKeluar(conn, request, dosen);
                conn.commit();
                hasil = calon;
                calon.terap().run();
            } catch (InputException | SQLException e) {
                Penyimpanan.rollback(conn, e);
                throw e;
            }
        } catch (InputException e) {
            JsonUtil.write(response, e.status, JsonUtil.msg("error", e.getMessage()));
            return;
        } catch (SQLException e) {
            log("Error presensi", e);
            if (hasil == null) {
                JsonUtil.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        JsonUtil.msg("error", "Hasil presensi belum dapat dikonfirmasi. Periksa dashboard."));
                return;
            }
        } finally {
            Penyimpanan.KUNCI.unlock();
        }
        CatatanHarian.UTAMA.tulisCatatan(CatatanHarian.sekarang(), hasil.catatan());
        JsonUtil.write(response, HttpServletResponse.SC_OK, JsonUtil.msg("success", hasil.pesan()));
    }

    private HasilPresensi prosesMasuk(Connection conn, HttpServletRequest request, Pengguna dosen)
            throws SQLException, InputException {
        String nim = bersih(request.getParameter("nim"));
        String nama = bersih(request.getParameter("nama"));
        String kelas = bersih(request.getParameter("kelas"));
        String idRuangan = bersih(request.getParameter("id_ruangan"));
        String uid = bersih(request.getParameter("uid"));

        if (nim.isEmpty() || nama.isEmpty() || kelas.isEmpty() || idRuangan.isEmpty()) {
            throw new InputException(400, "NIM, nama, kelas, dan ruangan wajib diisi.");
        }
        if (nim.length() > 20 || nama.length() > 100 || kelas.length() > 50) {
            throw new InputException(400, "Input terlalu panjang (NIM maks 20, nama maks 100, kelas maks 50 karakter).");
        }

        try {
            MahasiswaAbsensi.validasiNim(nim);
        } catch (NimTidakValidException e) {
            throw new InputException(400, e.getMessage());
        }
        MahasiswaAbsensi mhs = uid.isEmpty() ? new MahasiswaAbsensi(nama, nim, kelas)
                : new MahasiswaAbsensi(nama, nim, kelas, uid);
        if (!uid.isEmpty() && !mhs.sudahTerdaftar()) {
            throw new InputException(400, "Format UID kartu tidak valid.");
        }

        Ruangan tujuan = Penyimpanan.cariRuangan(idRuangan);
        if (tujuan == null) {
            throw new InputException(400, "Ruangan tidak valid.");
        }
        String[] lama = DataMemori.cariNim(DataMemori.mahasiswaTerurutNim(conn), nim);
        String nimAsli = lama == null ? mhs.getNomorIdentitas() : lama[0];
        Kunjungan aktif = Penyimpanan.posisi(nimAsli);
        if (aktif != null) {
            throw new InputException(409, "DITOLAK: " + nim + " masih berada di "
                    + aktif.ruangan().nama() + ". Keluarkan dulu.");
        }

        if (mhs.sudahTerdaftar()) {
            String[] pemilik = DataMemori.cariUid(conn, mhs.getUidRfid());
            if (pemilik != null && !pemilik[0].equalsIgnoreCase(nimAsli)) {
                throw new InputException(409, "Kartu ini sudah dipakai mahasiswa lain.");
            }
        }

        String sql = lama == null ? "INSERT INTO mahasiswa (nama, kelas, nim) VALUES (?, ?, ?)"
                : "UPDATE mahasiswa SET nama = ?, kelas = ? WHERE nim = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mhs.getNama());
            ps.setString(2, mhs.getKelas());
            ps.setString(3, nimAsli);
            ps.executeUpdate();
        }

        if (mhs.sudahTerdaftar()) {
            try (PreparedStatement ps = conn.prepareStatement("UPDATE mahasiswa SET uid_rfid = ? WHERE nim = ?")) {
                ps.setString(1, mhs.getUidRfid());
                ps.setString(2, nimAsli);
                ps.executeUpdate();
            } catch (SQLIntegrityConstraintViolationException e) {
                if (e.getErrorCode() != 1062) {
                    throw e;
                }
                throw new InputException(409, "Kartu ini sudah dipakai mahasiswa lain.");
            }
        }

        Kunjungan baru = Penyimpanan.tulisMasuk(conn, tujuan, nimAsli);
        Pengguna[] pihak = {dosen, mhs};
        StringBuilder sb = new StringBuilder("INPUT MANUAL MASUK (" + tujuan.nama() + ")");
        for (Pengguna p : pihak) {
            sb.append(" | ").append(p.ringkas());
        }
        String uidBaru = mhs.sudahTerdaftar() ? mhs.getUidRfid() : (lama == null ? null : lama[3]);
        String[] baris = {nimAsli, mhs.getNama(), mhs.getKelas(), uidBaru};
        return new HasilPresensi("MASUK (" + tujuan.nama() + "): " + nama + " tercatat masuk.", sb.toString(), () -> {
            if (lama == null) {
                DataMemori.MAHASISWA.tambahBaris(baris);
            } else {
                DataMemori.MAHASISWA.ganti(lama, baris);
                if (!Objects.equals(lama[1], baris[1])) {
                    DataMemori.LOG.hapus();
                }
            }
            Penyimpanan.terapMasuk(baru);
        });
    }

    private HasilPresensi prosesKeluar(Connection conn, HttpServletRequest request, Pengguna dosen)
            throws SQLException, InputException {
        String nim = bersih(request.getParameter("nim"));
        if (nim.isEmpty()) {
            throw new InputException(400, "NIM wajib diisi.");
        }

        String[] mahasiswa = DataMemori.cariNim(DataMemori.mahasiswaTerurutNim(conn), nim);
        Kunjungan aktif = mahasiswa == null ? null : Penyimpanan.posisi(mahasiswa[0]);
        if (aktif == null) {
            throw new InputException(404, "Mahasiswa ini tidak sedang berada di ruangan manapun.");
        }

        String[] log = Penyimpanan.tulisKeluar(conn, aktif, mahasiswa[1]);
        String namaRuangan = aktif.ruangan().nama();
        return new HasilPresensi("KELUAR (" + namaRuangan + "): " + nim + " tercatat keluar.",
                "INPUT MANUAL KELUAR (" + namaRuangan + ") | " + dosen.ringkas() + " | NIM " + nim,
                () -> Penyimpanan.terapKeluar(aktif, log));
    }

    private static String bersih(String s) {
        return s == null ? "" : s.trim();
    }
}
