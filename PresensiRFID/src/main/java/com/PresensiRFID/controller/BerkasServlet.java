package com.PresensiRFID.controller;

import com.PresensiRFID.model.DapatDiekspor;
import com.PresensiRFID.model.Dosen;
import com.PresensiRFID.model.MahasiswaAbsensi;
import com.PresensiRFID.util.BerkasCsv;
import com.PresensiRFID.util.CatatanHarian;
import com.PresensiRFID.util.DataMemori;
import com.PresensiRFID.util.Db;
import com.PresensiRFID.util.Penyimpanan;
import com.PresensiRFID.util.Penyimpanan.Ruangan;
import com.PresensiRFID.util.Sorting;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Dosen dengan sesi aktif dapat mengunggah data mahasiswa di POST /api/impor,
 * mengunduh peserta aktif melalui GET /api/ekspor, dan membaca catatan di GET /api/catatan.
 */
@WebServlet(urlPatterns = {"/api/ekspor", "/api/impor", "/api/catatan"})
@MultipartConfig(fileSizeThreshold = 64 * 1024, maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class BerkasServlet extends HttpServlet {
    private static final Pattern NAMA_AMAN = Pattern.compile("[A-Za-z0-9_]+");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Dosen dosen = Auth.dosen(request);
        if (dosen == null) {
            JsonUtil.write(response, HttpServletResponse.SC_UNAUTHORIZED, JsonUtil.msg("error", "Silakan login terlebih dahulu."));
            return;
        }
        switch (request.getServletPath()) {
            case "/api/catatan" -> catatan(response);
            case "/api/ekspor" -> ekspor(request, response, dosen);
            default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Dosen dosen = Auth.dosen(request);
        if (dosen == null) {
            JsonUtil.write(response, HttpServletResponse.SC_UNAUTHORIZED, JsonUtil.msg("error", "Silakan login terlebih dahulu."));
            return;
        }
        if ("/api/impor".equals(request.getServletPath())) {
            impor(request, response, dosen);
        } else {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    private void catatan(HttpServletResponse response) throws IOException {
        List<String> baris = CatatanHarian.UTAMA.bacaCatatan(50);
        JsonArray arr = new JsonArray();
        for (String b : baris) {
            arr.add(b);
        }
        JsonObject o = JsonUtil.msg("success", baris.isEmpty() ? "Belum ada catatan harian." : baris.size() + " catatan terakhir.");
        o.add("catatan", arr);
        JsonUtil.write(response, HttpServletResponse.SC_OK, o);
    }

    private void ekspor(HttpServletRequest request, HttpServletResponse response, Dosen dosen) throws IOException {
        String idRuangan = request.getParameter("ruangan");
        if (idRuangan == null || !NAMA_AMAN.matcher(idRuangan.trim()).matches()) {
            JsonUtil.write(response, HttpServletResponse.SC_BAD_REQUEST, JsonUtil.msg("error", "Parameter ruangan tidak valid."));
            return;
        }
        idRuangan = idRuangan.trim();
        List<DapatDiekspor> daftar = new ArrayList<>();
        Penyimpanan.KUNCI.lock();
        try (Connection conn = Db.get()) {
            Penyimpanan.siap(conn);
            Ruangan ruangan = Penyimpanan.cariRuangan(idRuangan);
            if (ruangan == null || !NAMA_AMAN.matcher(ruangan.id()).matches()) {
                JsonUtil.write(response, HttpServletResponse.SC_NOT_FOUND, JsonUtil.msg("error", "Ruangan tidak ditemukan."));
                return;
            }
            idRuangan = ruangan.id();

            // M4 memakai indeks NIM hasil Merge Sort O(m log m) dan Binary Search O(log m) per peserta.
            // Join ini memakai 9 MB pada benchmark, dibandingkan 18 MB untuk dua penunjuk.
            String[][] mahasiswa = DataMemori.mahasiswaTerurutNim(conn);
            for (String[] kunjungan : Penyimpanan.aktifMenurutNim(ruangan)) {
                String[] m = DataMemori.cariNim(mahasiswa, kunjungan[0]);
                if (m != null) {
                    String uid = m[3];
                    daftar.add(uid == null || uid.isBlank() ? new MahasiswaAbsensi(m[1], m[0], m[2])
                            : new MahasiswaAbsensi(m[1], m[0], m[2], uid));
                }
            }
        } catch (SQLException e) {
            log("Error ekspor", e);
            JsonUtil.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    JsonUtil.msg("error", "Daftar mahasiswa aktif gagal dibaca dari database."));
            return;
        } finally {
            Penyimpanan.KUNCI.unlock();
        }

        String namaFile = "data_hadir_" + idRuangan + ".csv";
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + namaFile + "\"");
        response.setHeader("Cache-Control", "no-store");
        BerkasCsv.tulis(response.getOutputStream(), daftar);
        CatatanHarian.UTAMA.tulisCatatan(CatatanHarian.sekarang(),
                dosen.ringkas() + " | ekspor " + daftar.size() + " mahasiswa ke " + namaFile);
    }

    private void impor(HttpServletRequest request, HttpServletResponse response, Dosen dosen) throws IOException {
        BerkasCsv.HasilImpor hasil;
        try {
            String tipe = request.getContentType();
            if (tipe == null || !tipe.toLowerCase(Locale.ROOT).startsWith("multipart/form-data")) {
                throw new IllegalArgumentException("Unggah berkas CSV melalui formulir impor.");
            }
            Part csv = request.getPart("csv");
            if (csv == null || csv.getSubmittedFileName() == null || csv.getSubmittedFileName().isBlank()) {
                throw new IllegalArgumentException("Pilih berkas CSV terlebih dahulu.");
            }
            hasil = BerkasCsv.bacaMahasiswa(csv.getInputStream());
        } catch (IllegalStateException e) {
            JsonUtil.write(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    JsonUtil.msg("error", "Ukuran berkas CSV maksimal 2 MB."));
            return;
        } catch (IllegalArgumentException e) {
            JsonUtil.write(response, HttpServletResponse.SC_BAD_REQUEST, JsonUtil.msg("error", e.getMessage()));
            return;
        } catch (CharacterCodingException e) {
            JsonUtil.write(response, HttpServletResponse.SC_BAD_REQUEST, JsonUtil.msg("error", "Berkas CSV harus menggunakan UTF-8."));
            return;
        } catch (IOException | ServletException e) {
            log("Gagal membaca unggahan CSV", e);
            JsonUtil.write(response, HttpServletResponse.SC_BAD_REQUEST, JsonUtil.msg("error", "Unggahan CSV tidak bisa dibaca."));
            return;
        }

        int tersimpan = 0;
        if (!hasil.mahasiswa().isEmpty()) {
            Penyimpanan.KUNCI.lock();
            try (Connection conn = Db.get()) {
                Penyimpanan.mulai(conn);
                try {
                    Rencana rencana = simpanMahasiswa(conn, hasil);
                    conn.commit();
                    tersimpan = rencana.tersimpan();
                    rencana.terap().run();
                } catch (SQLException e) {
                    Penyimpanan.rollback(conn, e);
                    throw e;
                }
            } catch (SQLException e) {
                log("Error impor", e);
                if (tersimpan == 0) {
                    JsonUtil.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, ringkasanImpor(
                            hasil, 0, "error", "Transaksi impor gagal. Penyimpanan belum berhasil dikonfirmasi."));
                    return;
                }
            } finally {
                Penyimpanan.KUNCI.unlock();
            }
        }

        CatatanHarian.UTAMA.tulisCatatan(CatatanHarian.sekarang(),
                dosen.ringkas() + " | impor CSV: " + tersimpan + " mahasiswa disimpan, "
                        + hasil.ditolak().size() + " catatan penolakan");
        JsonUtil.write(response, HttpServletResponse.SC_OK, ringkasanImpor(hasil, tersimpan, "success", null));
    }

    private record Catatan(int urut, MahasiswaAbsensi mahasiswa) {}
    private record Rencana(int tersimpan, Runnable terap) {}

    private static final class Entri {
        final MahasiswaAbsensi identitas;
        final Catatan kartu;
        boolean kartuDiterima;

        Entri(MahasiswaAbsensi identitas, Catatan kartu) {
            this.identitas = identitas;
            this.kartu = kartu;
        }

        String nim() {
            return identitas.getNomorIdentitas();
        }

        String uid() {
            return kartu.mahasiswa().getUidRfid();
        }
    }

    private static final Comparator<String> TEKS = String.CASE_INSENSITIVE_ORDER;
    private static final Comparator<Catatan> BERDASAR_NIM_BERKAS =
            Comparator.comparing(b -> b.mahasiswa().getNomorIdentitas(), TEKS);
    private static final Comparator<Entri> BERDASAR_KARTU =
            Comparator.comparing(Entri::uid, TEKS).thenComparingInt(e -> e.kartu.urut());

    /**
     * M5 mengelompokkan NIM dengan Merge Sort dan cek tetangga, O(k log k) untuk k record.
     * Benchmark batch NIM lebih cepat daripada Quick Sort + cek tetangga, dan stabilitas menjaga urutan berkas.
     */
    private static List<Entri> kelompokNim(List<MahasiswaAbsensi> daftar) {
        Catatan[] berkas = new Catatan[daftar.size()];
        for (int i = 0; i < berkas.length; i++) {
            berkas[i] = new Catatan(i, daftar.get(i));
        }
        Sorting.mergeSort(berkas, BERDASAR_NIM_BERKAS);

        List<Entri> entri = new ArrayList<>();
        for (int i = 0; i < berkas.length;) {
            Catatan awal = berkas[i];
            Catatan kartu = null;
            int j = i;
    /**
     * M5 mengurutkan dan mengecek UID bertetangga dalam O(k log k), menghindari banding tiap pasangan.
     * Pemilik tiap UID dicari dengan Binary Search O(log n), lebih cepat daripada pindai linear pada uji satu kunci.
     */
            while (j < berkas.length && BERDASAR_NIM_BERKAS.compare(awal, berkas[j]) == 0) {
                if (berkas[j].mahasiswa().sudahTerdaftar()) {
                    kartu = berkas[j];
                }
                j++;
            }
            entri.add(new Entri(berkas[j - 1].mahasiswa(), kartu));
            i = j;
        }
        return entri;
    }

    /**
     * M5 mengurutkan dan mengecek UID bertetangga dalam O(k log k), seperti pada uji duplikat batch.
     * Pemilik tiap UID dicari dengan Binary Search O(log n), lebih cepat daripada pindai linear.
     */
    private static void periksaKartu(Connection conn, List<Entri> entri, List<String> ditolak) throws SQLException {
        Entri[] perKartu = entri.stream().filter(e -> e.kartu != null).toArray(Entri[]::new);
        Sorting.mergeSort(perKartu, BERDASAR_KARTU);
        for (int i = 0; i < perKartu.length;) {
            String uid = perKartu[i].uid();
            // Pemilik diperiksa terhadap snapshot sebelum impor, termasuk bila ia mengganti kartu.
            String[] pemilik = DataMemori.cariUid(conn, uid);
            boolean diambil = false;
            while (i < perKartu.length && TEKS.compare(perKartu[i].uid(), uid) == 0) {
                Entri e = perKartu[i++];
                boolean milikLain = pemilik != null && TEKS.compare(pemilik[0], e.nim()) != 0;
                if (diambil || milikLain) {
                    ditolak.add(e.nim() + ": kartu " + e.kartu.mahasiswa().uidTerformat()
                            + " sudah dipakai mahasiswa lain. Hanya identitas yang diproses.");
                } else {
                    e.kartuDiterima = true;
                    diambil = true;
                }
            }
        }
    }

    private static Rencana simpanMahasiswa(Connection conn, BerkasCsv.HasilImpor hasil) throws SQLException {
        List<Entri> entri = kelompokNim(hasil.mahasiswa());
        String[][] semua = DataMemori.mahasiswaTerurutNim(conn);
        periksaKartu(conn, entri, hasil.ditolak());

        List<String[]> lamaDiganti = new ArrayList<>();
        List<String[]> baruDiganti = new ArrayList<>();
        List<String[]> baruDitambah = new ArrayList<>();
        boolean namaBerubah = false;
        try (PreparedStatement tambah = conn.prepareStatement(
                "INSERT INTO mahasiswa (nim, nama, kelas, uid_rfid) VALUES (?, ?, ?, ?)");
             PreparedStatement ubah = conn.prepareStatement(
                     "UPDATE mahasiswa SET nama = ?, kelas = ? WHERE nim = ?");
             PreparedStatement kartu = conn.prepareStatement(
                     "UPDATE mahasiswa SET uid_rfid = ? WHERE nim = ?")) {
            for (Entri e : entri) {
                MahasiswaAbsensi m = e.identitas;
                String[] lama = DataMemori.cariNim(semua, e.nim());
                String uidLama = lama == null ? null : lama[3];
                boolean ubahKartu = e.kartuDiterima && !e.uid().equalsIgnoreCase(uidLama);
                String uid = ubahKartu ? e.uid() : uidLama;
                if (lama == null) {
                    tambah.setString(1, e.nim());
                    tambah.setString(2, m.getNama());
                    tambah.setString(3, m.getKelas());
                    tambah.setString(4, uid);
                    tambah.addBatch();
                    baruDitambah.add(new String[]{e.nim(), m.getNama(), m.getKelas(), uid});
                    continue;
                }

                boolean ubahNama = !Objects.equals(lama[1], m.getNama());
                boolean ubahIdentitas = ubahNama || !Objects.equals(lama[2], m.getKelas());
                if (!ubahIdentitas && !ubahKartu) {
                    continue;
                }
                if (ubahIdentitas) {
                    ubah.setString(1, m.getNama());
                    ubah.setString(2, m.getKelas());
                    ubah.setString(3, lama[0]);
                    ubah.addBatch();
                    namaBerubah |= ubahNama;
                }
                if (ubahKartu) {
                    kartu.setString(1, uid);
                    kartu.setString(2, lama[0]);
                    kartu.addBatch();
                }
                lamaDiganti.add(lama);
                baruDiganti.add(new String[]{lama[0], m.getNama(), m.getKelas(), uid});
            }
            jalankanBatch(tambah);
            jalankanBatch(ubah);
            jalankanBatch(kartu);
        }

        String[][] lamaArr = lamaDiganti.toArray(new String[0][]);
        baruDiganti.addAll(baruDitambah);
        String[][] baruArr = baruDiganti.toArray(new String[0][]);
        boolean hapusLog = namaBerubah;
        return new Rencana(entri.size(), () -> {
            // M8 untuk minimal 500 perubahan. Per cache, urutkan k perubahan dalam O(k log k)
            // lalu gabung dalam O(n + k). Benchmark batch mencatat 52 ms berbanding 927 ms untuk sisip satuan.
            DataMemori.MAHASISWA.terapkan(lamaArr, baruArr);
            if (hapusLog) {
                DataMemori.LOG.hapus();
            }
        });
    }

    private static void jalankanBatch(PreparedStatement ps) throws SQLException {
        for (int jumlah : ps.executeBatch()) {
            if (jumlah != 1 && jumlah != PreparedStatement.SUCCESS_NO_INFO) {
                throw new SQLException("Baris mahasiswa yang ditulis tidak sesuai dengan data yang dimuat.");
            }
        }
    }

    private static JsonObject ringkasanImpor(BerkasCsv.HasilImpor hasil, int tersimpan,
                                             String status, String pesan) {
        String jumlah = hasil.terbaca() + " record terbaca, " + tersimpan
                + " mahasiswa tersimpan, " + hasil.ditolak().size() + " catatan penolakan.";
        JsonObject o = JsonUtil.msg(status, pesan == null ? jumlah : jumlah + " " + pesan);
        o.addProperty("terbaca", hasil.terbaca());
        o.addProperty("tersimpan", tersimpan);
        JsonArray ditolak = new JsonArray();
        for (String alasan : hasil.ditolak()) {
            ditolak.add(alasan);
        }
        o.add("ditolak", ditolak);
        return o;
    }
}
