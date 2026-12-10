package com.PresensiRFID.model;

public abstract class Pengguna implements java.io.Serializable {
    private final String nama;
    private final String nomorIdentitas;

    public Pengguna(String nama, String nomorIdentitas) {
        this.nama = nama;
        this.nomorIdentitas = nomorIdentitas;
    }

    public String getNama() {
        return nama;
    }

    public String getNomorIdentitas() {
        return nomorIdentitas;
    }

    public abstract String getPeran();

    /** Ringkasan identitas untuk catatan aktivitas. */
    public String ringkas() {
        return getPeran() + " " + nama + " (" + nomorIdentitas + ")";
    }
}
