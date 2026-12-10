package com.PresensiRFID.controller;

import com.PresensiRFID.util.DataMemori;
import com.PresensiRFID.util.Db;
import com.PresensiRFID.util.Penyimpanan;
import com.PresensiRFID.util.Penyimpanan.Ruangan;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dashboard mencocokkan penghuni dengan mahasiswa lewat M4, Merge Sort O(m log m)
 * saat cache NIM dibuat dan Binary Search O(log m) per penghuni.
 * Benchmark join mencatat 9 MB, dibandingkan 18 MB untuk dua penunjuk.
 */
@WebServlet("/api/data")
public class DataServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Auth.isLoggedIn(request)) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("status", "error");
            err.put("message", "Silakan login terlebih dahulu.");
            JsonUtil.write(response, HttpServletResponse.SC_UNAUTHORIZED, err);
            return;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        Penyimpanan.KUNCI.lock();
        try (Connection conn = Db.get()) {
            Penyimpanan.siap(conn);
            String[][] mahasiswa = DataMemori.mahasiswaTerurutNim(conn);
            List<Map<String, Object>> ruangan = new ArrayList<>();
            for (Ruangan r : Penyimpanan.daftarRuangan()) {
                Map<String, Object> room = new LinkedHashMap<>();
                room.put("id", r.id());
                room.put("nama", r.nama());
                List<Map<String, Object>> aktif = new ArrayList<>();
                for (String[] kunjungan : Penyimpanan.aktifMenurutWaktu(r)) {
                    String[] m = DataMemori.cariNim(mahasiswa, kunjungan[0]);
                    if (m == null) {
                        continue;
                    }
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("nim", m[0]);
                    row.put("nama", m[1]);
                    row.put("kelas", m[2]);
                    row.put("masuk", DataMemori.potongPecahan(kunjungan[1]));
                    aktif.add(row);
                }
                room.put("aktif", aktif);
                ruangan.add(room);
            }
            result.put("ruangan", ruangan);
            result.put("total_mahasiswa", mahasiswa.length);
            result.put("total_log", DataMemori.LOG.mentah(conn).length);
            result.put("total_dosen", DataMemori.DOSEN.mentah(conn).length);
            result.put("tap_sejak_nyala", AbsensiServlet.TOTAL_TAP.getNilai());
        } catch (SQLException e) {
            log("Error data", e);
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("status", "error");
            err.put("message", e.getMessage());
            JsonUtil.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, err);
            return;
        } finally {
            Penyimpanan.KUNCI.unlock();
        }
        JsonUtil.write(response, HttpServletResponse.SC_OK, result);
    }
}