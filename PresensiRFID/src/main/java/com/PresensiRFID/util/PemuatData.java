package com.PresensiRFID.util;

import java.sql.Connection;
import java.sql.SQLException;

/** Memuat satu tabel di latar belakang melalui koneksi khusus. */
public class PemuatData extends Thread {
    private final String namaTabel;
    private final DataMemori.Tabel tabel;
    private volatile Connection koneksi;

    public PemuatData(String namaTabel, DataMemori.Tabel tabel) {
        super("pemuat-" + namaTabel);
        this.namaTabel = namaTabel;
        this.tabel = tabel;
        setDaemon(true);   // tidak menahan server saat dimatikan
    }

    @Override
    public void run() {
        long mulai = System.currentTimeMillis();
        try (Connection conn = Db.getUntukWorker()) {
            koneksi = conn;
            if (isInterrupted()) {
                return;
            }
            tabel.mentah(conn);
        } catch (SQLException e) {
            if (!isInterrupted()) {
                System.out.println("Gagal memuat tabel " + namaTabel + ": " + e.getMessage());
            }
            return;
        } finally {
            koneksi = null;
        }
        if (!isInterrupted()) {
            System.out.println("Tabel " + namaTabel + " dimuat ke memori dalam "
                    + (System.currentTimeMillis() - mulai) + " ms.");
        }
    }

    public void hentikan() throws SQLException {
        Connection conn = koneksi;
        if (conn != null) {
            // Putuskan koneksi streaming agar baca socket yang sedang menunggu bisa berhenti.
            conn.abort(Runnable::run);
        }
    }

}
