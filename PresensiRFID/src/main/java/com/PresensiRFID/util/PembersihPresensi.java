package com.PresensiRFID.util;

import com.PresensiRFID.util.Penyimpanan.Kunjungan;
import com.PresensiRFID.util.Penyimpanan.Ruangan;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * M11 mencari kunjungan lebih dari 12 jam melalui batas waktu O(log n) per indeks ruangan,
 * lalu mengambil k kunjungan dalam O(k). Benchmark pencarian batas mengungguli pindai linear.
 */
public class PembersihPresensi implements Runnable {
    private static final long JEDA_MS = 10L * 60 * 1000;
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(JEDA_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            bersihkan();
        }
    }

    private void bersihkan() {
        try {
            Penyimpanan.KUNCI.lockInterruptibly();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        int total = 0;
        try (Connection conn = Db.getUntukWorker()) {
            Penyimpanan.siap(conn);
            String batas = Penyimpanan.teks(Penyimpanan.sekarang().minusHours(12));
            String[][] mahasiswa = DataMemori.mahasiswaTerurutNim(conn);
            for (Ruangan ruangan : Penyimpanan.daftarRuangan()) {
                for (Kunjungan kunjungan : Penyimpanan.kedaluwarsa(ruangan, batas)) {
                    if (Thread.currentThread().isInterrupted()) {
                        return;
                    }
                    if (keluarkan(conn, kunjungan, mahasiswa)) {
                        total++;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Pembersihan presensi gagal: " + e.getMessage());
        } finally {
            Penyimpanan.KUNCI.unlock();
            if (total > 0) {
                CatatanHarian.UTAMA.tulisCatatan(CatatanHarian.sekarang(),
                        "OTOMATIS KELUAR " + total + " mahasiswa dengan kunjungan lebih dari 12 jam");
            }
        }
    }

    private boolean keluarkan(Connection conn, Kunjungan kunjungan, String[][] mahasiswa) throws SQLException {
        String[] m = DataMemori.cariNim(mahasiswa, kunjungan.nim());
        if (m == null) {
            return false;
        }
        Penyimpanan.mulai(conn);
        try {
            String[] log = Penyimpanan.tulisKeluar(conn, kunjungan, m[1]);
            conn.commit();
            Penyimpanan.terapKeluar(kunjungan, log);
            return true;
        } catch (SQLException e) {
            Penyimpanan.rollback(conn, e);
            throw e;
        }
    }
}
