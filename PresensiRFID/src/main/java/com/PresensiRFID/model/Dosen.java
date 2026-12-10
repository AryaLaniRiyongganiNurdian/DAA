package com.PresensiRFID.model;

/** Identitas dosen yang disimpan dalam sesi setelah login. */
public class Dosen extends Pengguna {
    private final String email;

    public Dosen(String nama, String nip, String email) {
        super(nama, nip);
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getPeran() {
        return "Dosen";
    }

    @Override
    public String ringkas() {
        return super.ringkas() + " <" + email + ">";
    }
}
