package com.PresensiRFID.util;

/** Menghitung tap dengan parameter lengkap sejak aplikasi dimulai. */
public class Penghitung {
    private int nilai = 0;

    public synchronized void tambah() {
        nilai++;
    }

    public synchronized int getNilai() {
        return nilai;
    }
}
