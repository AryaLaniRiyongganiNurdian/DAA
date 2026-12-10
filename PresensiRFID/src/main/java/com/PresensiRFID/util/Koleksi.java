package com.PresensiRFID.util;

import java.util.Comparator;

public final class Koleksi {
    private Koleksi() {}

    /**
     * M6 mencari posisi sisip dengan Binary Search O(log n), lalu menyalin dan menggeser O(n).
     * Benchmark mencatat 20 ms dibandingkan 131 ms untuk cari linear lalu geser.
     */
    public static String[][] sisip(String[][] urut, String[] baris, Comparator<String[]> cmp) {
        // Batas atas: indeks pertama yang lebih besar dari baris.
        int pos = Searching.batasBawah(urut, b -> cmp.compare(b, baris) <= 0 ? -1 : 1);
        String[][] hasil = new String[urut.length + 1][];
        System.arraycopy(urut, 0, hasil, 0, pos);
        hasil[pos] = baris;
        System.arraycopy(urut, pos, hasil, pos + 1, urut.length - pos);
        return hasil;
    }

    /**
     * M7 mencari kunci dengan Binary Search O(log n), lalu menyalin dan menggeser O(n) jika cocok.
     * Benchmark mencatat 11 ms dibandingkan 108 ms untuk cari linear lalu geser.
     */
    public static String[][] hapus(String[][] urut, String[] target, Comparator<String[]> cmp) {
        int i = Searching.binaryIteratif(urut, b -> cmp.compare(b, target));
        if (i < 0) {
            return urut;
        }
        String[][] hasil = new String[urut.length - 1][];
        System.arraycopy(urut, 0, hasil, 0, i);
        System.arraycopy(urut, i + 1, hasil, i, urut.length - i - 1);
        return hasil;
    }

    /**
     * M8 menggabungkan dua array terurut dalam O(n + m), mendahulukan a saat kunci sama.
     * Merge Sort data baru lalu gabung lebih cepat daripada sisip satu per satu pada benchmark batch.
     */
    public static String[][] gabung(String[][] a, String[][] b, Comparator<String[]> cmp) {
        String[][] hasil = new String[a.length + b.length][];
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < a.length && j < b.length) {
            hasil[k++] = cmp.compare(b[j], a[i]) < 0 ? b[j++] : a[i++];
        }
        System.arraycopy(a, i, hasil, k, a.length - i);
        System.arraycopy(b, j, hasil, k + a.length - i, b.length - j);
        return hasil;
    }
}
