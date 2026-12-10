import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

final class DataTambahan {
    private DataTambahan() {}

    static String[][] mahasiswa(int n) throws SQLException {
        // Pertahankan himpunan dan urutan hasil DataLoader lama. SELECT semua kolom
        // dapat memakai indeks MySQL yang berbeda walau LIMIT-nya sama.
        String[] nim = DataLoader.muat("mahasiswa", "nim", n);
        pastikanUkuran(n, nim.length);
        String[][] hasil = new String[n][];
        Map<String, Integer> posisi = new HashMap<>();
        Map<String, String> kelasSama = new HashMap<>();
        for (int i = 0; i < nim.length; i++) {
            if (posisi.put(nim[i], i) != null) {
                throw new IllegalStateException("NIM ganda pada sumber mahasiswa");
            }
        }
        try (var conn = DriverManager.getConnection(Konfigurasi.DB_URL, Konfigurasi.DB_USER, Konfigurasi.DB_PASS);
             var st = conn.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {
            st.setFetchSize(Integer.MIN_VALUE);
            try (var rs = st.executeQuery("SELECT nim, nama, kelas, uid_rfid FROM mahasiswa")) {
                while (rs.next() && !posisi.isEmpty()) {
                    String kunci = rs.getString(1);
                    Integer i = posisi.remove(kunci);
                    if (i != null) {
                        String kelas = rs.getString(3);
                        String lama = kelasSama.putIfAbsent(kelas, kelas);
                        hasil[i] = new String[]{nim[i], rs.getString(2), lama == null ? kelas : lama, rs.getString(4)};
                    }
                }
            }
        }
        if (!posisi.isEmpty()) {
            throw new IllegalStateException("Identitas hilang saat melengkapi sampel NIM");
        }
        return hasil;
    }

    static String[][] email(int n) throws SQLException {
        String[] email = DataLoader.muat("dosen", "email", n);
        pastikanUkuran(n, email.length);
        String[][] hasil = new String[n][];
        for (int i = 0; i < n; i++) {
            hasil[i] = new String[]{email[i]};
        }
        return hasil;
    }

    static String[][] uid(int n) throws SQLException {
        String[][] hasil = new String[n][];
        int terisi = 0;
        try (var conn = DriverManager.getConnection(Konfigurasi.DB_URL, Konfigurasi.DB_USER, Konfigurasi.DB_PASS);
             var st = conn.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {
            st.setFetchSize(Integer.MIN_VALUE);
            // Pakai proyeksi aplikasi agar LIMIT tidak hanya membaca awal indeks UID yang berisi nilai kosong.
            try (var rs = st.executeQuery("SELECT nim, nama, kelas, uid_rfid FROM mahasiswa LIMIT " + n)) {
                while (rs.next()) {
                    hasil[terisi++] = new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)};
                }
            }
        }
        pastikanUkuran(n, terisi);
        Random acak = new Random(Konfigurasi.SEED);
        for (int i = hasil.length - 1; i > 0; i--) {
            int j = acak.nextInt(i + 1);
            String[] tmp = hasil[i];
            hasil[i] = hasil[j];
            hasil[j] = tmp;
        }
        return hasil;
    }

    static int indeksContoh(int n) {
        return new Random(Konfigurasi.SEED).nextInt(n);
    }

    static void eksporBrowser(int n, Path tujuan) throws SQLException, IOException {
        String[][] mahasiswa = mahasiswa(n);
        try (BufferedWriter out = Files.newBufferedWriter(tujuan, StandardCharsets.UTF_8)) {
            out.write(Integer.toString(indeksContoh(n)));
            out.newLine();
            for (String[] baris : mahasiswa) {
                out.write(base64(baris[0]));
                out.write('\t');
                out.write(base64(baris[1]));
                out.write('\t');
                out.write(base64(baris[2]));
                out.newLine();
            }
        }
    }

    private static String base64(String isi) {
        return Base64.getEncoder().encodeToString(isi.getBytes(StandardCharsets.UTF_8));
    }

    private static void pastikanUkuran(int diminta, int tersedia) {
        if (diminta != tersedia) {
            throw new IllegalStateException("Meminta " + diminta + " baris, tersedia " + tersedia);
        }
    }
}
