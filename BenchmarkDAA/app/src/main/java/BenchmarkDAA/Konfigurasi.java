public final class Konfigurasi {
    private Konfigurasi() {}

    // Koneksi database (sama dengan Db.java di proyek PresensiRFID)
    public static final String DB_URL =
            "jdbc:mysql://localhost:3306/db_absensi?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";
    public static final String DB_USER = "root";
    public static final String DB_PASS = "";

    // Sumber data: {nama di menu, nama tabel, kolom kunci yang diurutkan / dicari}
    // Jika tabel riwayat Anda bernama history_absen dengan kolom waktu_absen,
    // cukup ubah dua nilai pada baris ketiga.
    public static final String[][] SUMBER = {
        {"dosen", "dosen", "nip"},
        {"mahasiswa", "mahasiswa", "nim"},
        {"history_absen", "log_presensi", "waktu_masuk"},
        {"nim_riwayat", "log_presensi", "nim"},
        {"uid_mahasiswa", "mahasiswa", "uid_rfid"},
        {"email_dosen", "dosen", "email"}
    };

    // Indeks SUMBER yang dipakai menu join dan pindai kedaluwarsa
    public static final int SUMBER_NIM_MAHASISWA = 1;
    public static final int SUMBER_WAKTU_MASUK = 2;
    public static final int SUMBER_NIM_RIWAYAT = 3;
    public static final int SUMBER_UID = 4;
    public static final int SUMBER_EMAIL = 5;

    public static final int[] UKURAN_N = {1000, 10000, 50000, 100000, 1000000, 2000000};

    public static final int BATAS_KUADRATIK = 100000;   // N di atas ini: O(n^2) di-skip
    public static final int UKURAN_KALIBRASI = 10000;   // sampel untuk estimasi waktu teoritis
    public static final int ULANG_CEPAT = 100000;       // ulangan search yang sangat cepat
    public static final int ULANG_LAMBAT = 100;         // ulangan sequential search kasus rata-rata dan terburuk
    public static final int ULANG_MINMAKS = 5;
    public static final int JUMLAH_SISIP = 10;           // data yang disisip atau dihapus satu per satu
    public static final int JUMLAH_GABUNG = 1000;        // data baru yang digabung sekaligus
    public static final long SEED = 12321L;
}
