// Pencarian awalan (kolom tabel yang dicari dengan LIKE 'x%'). Setiap method mengembalikan jumlah elemen yang cocok.
public final class Prefiks {
    private Prefiks() {}

    // ---------- Brute Force ----------
    public static int sequential(String[] a, String pola) {
        int jumlah = 0;
        for (String s : a) {
            if (s.startsWith(pola)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    // Naive String Matching: pola digeser satu posisi demi satu posisi pada tiap elemen.
    // Elemen cocok sebagai awalan jika kemunculan pertama pola berada di indeks 0.
    public static int naive(String[] a, String pola) {
        int jumlah = 0;
        int m = pola.length();
        for (String s : a) {
            int geser = s.length() - m;
            for (int i = 0; i <= geser; i++) {
                int j = 0;
                while (j < m && s.charAt(i + j) == pola.charAt(j)) {
                    j++;
                }
                if (j == m) {
                    if (i == 0) {
                        jumlah++;
                    }
                    break;
                }
            }
        }
        return jumlah;
    }

    // ---------- Decrease by a Constant Factor (array harus sudah terurut) ----------
    // Negatif jika awalan s sebelum pola, nol jika s berawalan pola, positif jika sesudahnya.
    private static int banding(String s, String pola) {
        int m = Math.min(s.length(), pola.length());
        for (int k = 0; k < m; k++) {
            int d = s.charAt(k) - pola.charAt(k);
            if (d != 0) {
                return d;
            }
        }
        return s.length() >= pola.length() ? 0 : -1;
    }

    public static int binaryPerluas(String[] a, String pola) {
        int kiri = 0;
        int kanan = a.length - 1;
        int hit = -1;
        while (kiri <= kanan) {
            int tengah = (kiri + kanan) >>> 1;
            int c = banding(a[tengah], pola);
            if (c == 0) {
                hit = tengah;
                break;
            } else if (c < 0) {
                kiri = tengah + 1;
            } else {
                kanan = tengah - 1;
            }
        }
        return perluas(a, pola, hit);
    }

    public static int binaryPerluasRekursif(String[] a, String pola) {
        return perluas(a, pola, cariRekursif(a, pola, 0, a.length - 1));
    }

    private static int cariRekursif(String[] a, String pola, int kiri, int kanan) {
        if (kiri > kanan) {
            return -1;
        }
        int tengah = (kiri + kanan) >>> 1;
        int c = banding(a[tengah], pola);
        if (c == 0) {
            return tengah;
        } else if (c < 0) {
            return cariRekursif(a, pola, tengah + 1, kanan);
        }
        return cariRekursif(a, pola, kiri, tengah - 1);
    }

    // Dari satu kecocokan, perluas ke kiri dan kanan selama masih cocok.
    private static int perluas(String[] a, String pola, int hit) {
        if (hit < 0) {
            return 0;
        }
        int awal = hit;
        while (awal > 0 && banding(a[awal - 1], pola) == 0) {
            awal--;
        }
        int akhir = hit;
        while (akhir < a.length - 1 && banding(a[akhir + 1], pola) == 0) {
            akhir++;
        }
        return akhir - awal + 1;
    }

    // Dua Binary Search: batas bawah (elemen pertama yang cocok) dan batas atas (elemen pertama setelah yang cocok).
    public static int binaryDuaBatas(String[] a, String pola) {
        return batas(a, pola, true) - batas(a, pola, false);
    }

    private static int batas(String[] a, String pola, boolean atas) {
        int kiri = 0;
        int kanan = a.length;
        while (kiri < kanan) {
            int tengah = (kiri + kanan) >>> 1;
            int c = banding(a[tengah], pola);
            if (c < 0 || (atas && c == 0)) {
                kiri = tengah + 1;
            } else {
                kanan = tengah;
            }
        }
        return kiri;
    }
}
