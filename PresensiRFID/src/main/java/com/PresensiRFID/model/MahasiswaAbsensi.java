package com.PresensiRFID.model;

/** Identitas mahasiswa untuk presensi dan pertukaran data CSV. */
public class MahasiswaAbsensi extends Pengguna implements DapatDiekspor, Kartu {
    private final String kelas;
    private String uidRfid;

    public MahasiswaAbsensi(String nama, String nim, String kelas) {
        super(nama, nim);
        this.kelas = kelas;
    }

    public MahasiswaAbsensi(String nama, String nim, String kelas, String uidRfid) {
        this(nama, nim, kelas);
        setUidRfid(uidRfid);
    }

    public String getKelas() {
        return kelas;
    }

    @Override
    public String getUidRfid() {
        return uidRfid;
    }

    // Simpan hanya UID berisi 8 sampai 20 karakter heksadesimal dalam huruf kapital.
    public void setUidRfid(String uid) {
        if (uid != null && uid.matches("[0-9A-Fa-f]{8,20}")) {
            this.uidRfid = uid.toUpperCase();
        }
    }

    @Override
    public boolean sudahTerdaftar() {
        return uidRfid != null;
    }

    @Override
    public String getPeran() {
        return "Mahasiswa";
    }

    @Override
    public String ringkas() {
        return super.ringkas() + " kelas " + kelas;
    }

    @Override
    public String keBarisCsv() {
        return DapatDiekspor.formatBaris(getNomorIdentitas(), getNama(), getKelas(), getUidRfid());
    }

    /** NIM terdiri dari satu huruf diikuti angka, dengan panjang 2 sampai 20 karakter. */
    public static void validasiNim(String nim) throws NimTidakValidException {
        if (nim == null || nim.length() < 2) {
            throw new NimTidakValidException("NIM terlalu pendek.");
        }
        if (nim.length() > 20) {
            throw new NimTidakValidException("NIM maksimal 20 karakter.");
        }
        if (!Character.isLetter(nim.charAt(0))) {
            throw new NimTidakValidException("NIM harus diawali huruf.");
        }
        for (int i = 1; i < nim.length(); i++) {
            if (!Character.isDigit(nim.charAt(i))) {
                throw new NimTidakValidException("NIM hanya boleh berisi angka setelah huruf pertama (karakter ke-" + (i + 1) + ").");
            }
        }
    }

    /** Samarkan sebagian UID untuk pesan dan catatan aktivitas. */
    public static String maskingUid(String uid) {
        if (uid == null || uid.isEmpty()) {
            return "-";
        }
        int tampil = Math.min(4, uid.length() / 2);
        StringBuilder bintang = new StringBuilder();
        for (int i = tampil; i < uid.length(); i++) {
            bintang.append('*');
        }
        StringBuilder sb = new StringBuilder(uid);
        sb.replace(tampil, sb.length(), bintang.toString());
        return sb.toString();
    }

    /** Pisahkan pasangan karakter UID untuk ditampilkan. */
    public String uidTerformat() {
        if (uidRfid == null) {
            return "-";
        }
        StringBuilder sb = new StringBuilder(uidRfid);
        for (int i = 2; i < sb.length(); i += 3) {
            sb.insert(i, ':');
        }
        return sb.toString();
    }
}
