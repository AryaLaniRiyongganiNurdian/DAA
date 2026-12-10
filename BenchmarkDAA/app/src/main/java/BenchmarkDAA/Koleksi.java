import java.util.Arrays;

// Operasi pengganti SQL pada data di memori: join, deteksi duplikat, sisip, hapus, gabung batch, dan pindai kedaluwarsa.
public final class Koleksi {
    private Koleksi() {}

    // ---------- Join: jumlah baris A yang punya pasangan di B (kunci B unik, seperti PRIMARY KEY) ----------
    // Brute Force, Exhaustive Search: setiap baris A dibandingkan dengan seluruh baris B tanpa berhenti.
    public static long joinExhaustive(String[] a, String[] b) {
        long cocok = 0;
        for (String x : a) {
            for (String y : b) {
                if (x.equals(y)) {
                    cocok++;
                }
            }
        }
        return cocok;
    }

    // Brute Force, Sequential Search per baris A: berhenti pada kecocokan pertama.
    public static long joinSequential(String[] a, String[] b) {
        long cocok = 0;
        for (String x : a) {
            for (String y : b) {
                if (x.equals(y)) {
                    cocok++;
                    break;
                }
            }
        }
        return cocok;
    }

    // Divide and Conquer: Merge Sort kedua sisi, lalu dua penunjuk.
    public static long joinSortMerge(String[] a, String[] b) {
        String[] sa = a.clone();
        String[] sb = b.clone();
        Sorting.mergeSort(sa);
        Sorting.mergeSort(sb);
        long cocok = 0;
        int i = 0;
        int j = 0;
        while (i < sa.length && j < sb.length) {
            int c = sa[i].compareTo(sb[j]);
            if (c < 0) {
                i++;
            } else if (c > 0) {
                j++;
            } else {
                cocok++;
                i++;
            }
        }
        return cocok;
    }

    // Merge Sort sisi B sekali, lalu Binary Search untuk setiap baris A.
    public static long joinBinary(String[] a, String[] b) {
        String[] sb = b.clone();
        Sorting.mergeSort(sb);
        long cocok = 0;
        for (String x : a) {
            if (Searching.binaryIteratif(sb, x) >= 0) {
                cocok++;
            }
        }
        return cocok;
    }

    // ---------- Deteksi duplikat: jumlah elemen yang sudah pernah muncul sebelumnya (n - jumlah nilai berbeda) ----------
    public static long dupExhaustive(String[] a) {
        long dup = 0;
        for (int i = 1; i < a.length; i++) {
            for (int j = 0; j < i; j++) {
                if (a[i].equals(a[j])) {
                    dup++;
                    break;
                }
            }
        }
        return dup;
    }

    // Urutkan salinan dengan algoritma pilihan (kode seperti Sorting.jalankan), lalu bandingkan tetangga.
    public static long dupUrut(String[] a, int kode) {
        String[] c = a.clone();
        Sorting.jalankan(kode, c);
        long dup = 0;
        for (int i = 1; i < c.length; i++) {
            if (c[i].equals(c[i - 1])) {
                dup++;
            }
        }
        return dup;
    }

    // Binary Search mencari posisi pada daftar terurut yang dibangun bertahap. Jika sudah ada: duplikat.
    public static long dupBinarySisip(String[] a) {
        String[] s = new String[a.length];
        int len = 0;
        long dup = 0;
        for (String x : a) {
            int pos = batasBawah(s, len, x);
            if (pos < len && s[pos].equals(x)) {
                dup++;
                continue;
            }
            for (int j = len; j > pos; j--) {
                s[j] = s[j - 1];
            }
            s[pos] = x;
            len++;
        }
        return dup;
    }

    // ---------- Sisip ke koleksi terurut (hasil: array terurut berukuran n + k) ----------
    // Insertion Sort satu langkah: cari dari belakang sambil menggeser.
    public static String[] sisipLinear(String[] urut, String[] baru) {
        String[] a = Arrays.copyOf(urut, urut.length + baru.length);
        int len = urut.length;
        for (String x : baru) {
            int j = len - 1;
            while (j >= 0 && a[j].compareTo(x) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = x;
            len++;
        }
        return a;
    }

    // Binary Search mencari posisi, lalu geser.
    public static String[] sisipBinary(String[] urut, String[] baru) {
        String[] a = Arrays.copyOf(urut, urut.length + baru.length);
        int len = urut.length;
        for (String x : baru) {
            int pos = batasAtas(a, len, x);
            for (int j = len; j > pos; j--) {
                a[j] = a[j - 1];
            }
            a[pos] = x;
            len++;
        }
        return a;
    }

    // Tambah di akhir, lalu seluruh koleksi diurutkan ulang (Merge Sort atau Quick Sort) setiap sisip.
    public static String[] sisipUlang(String[] urut, String[] baru, boolean merge) {
        String[] a = Arrays.copyOf(urut, urut.length + baru.length);
        int len = urut.length;
        for (String x : baru) {
            a[len++] = x;
            String[] c = Arrays.copyOf(a, len);
            if (merge) {
                Sorting.mergeSort(c);
            } else {
                Sorting.quickSort(c);
            }
            System.arraycopy(c, 0, a, 0, len);
        }
        return a;
    }

    // ---------- Hapus dari koleksi terurut (hasil: array terurut berukuran n - jumlah terhapus) ----------
    public static String[] hapusLinear(String[] urut, String[] hapus) {
        String[] a = urut.clone();
        int len = a.length;
        for (String x : hapus) {
            int i = 0;
            while (i < len && !a[i].equals(x)) {
                i++;
            }
            len = geserKiri(a, i, len);
        }
        return Arrays.copyOf(a, len);
    }

    public static String[] hapusBinary(String[] urut, String[] hapus) {
        String[] a = urut.clone();
        int len = a.length;
        for (String x : hapus) {
            int p = batasBawah(a, len, x);
            len = geserKiri(a, (p < len && a[p].equals(x)) ? p : len, len);
        }
        return Arrays.copyOf(a, len);
    }

    private static int geserKiri(String[] a, int i, int len) {
        if (i >= len) {
            return len;
        }
        for (int j = i; j < len - 1; j++) {
            a[j] = a[j + 1];
        }
        return len - 1;
    }

    // ---------- Gabung banyak data baru ke koleksi terurut ----------
    // Tambah semua di akhir, lalu urutkan ulang dengan algoritma pilihan (kode seperti Sorting.jalankan).
    public static String[] gabungUlang(String[] urut, String[] baru, int kode) {
        String[] a = Arrays.copyOf(urut, urut.length + baru.length);
        System.arraycopy(baru, 0, a, urut.length, baru.length);
        Sorting.jalankan(kode, a);
        return a;
    }

    // Divide and Conquer: urutkan data baru saja, lalu gabungkan dua daftar terurut.
    public static String[] gabungMerge(String[] urut, String[] baru) {
        String[] b = baru.clone();
        Sorting.mergeSort(b);
        String[] hasil = new String[urut.length + b.length];
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < urut.length && j < b.length) {
            hasil[k++] = urut[i].compareTo(b[j]) <= 0 ? urut[i++] : b[j++];
        }
        while (i < urut.length) {
            hasil[k++] = urut[i++];
        }
        while (j < b.length) {
            hasil[k++] = b[j++];
        }
        return hasil;
    }

    // ---------- Pindai kedaluwarsa: jumlah elemen yang lebih kecil dari batas ----------
    public static int pindaiSequential(String[] a, String batas) {
        int jumlah = 0;
        for (String s : a) {
            if (s.compareTo(batas) < 0) {
                jumlah++;
            }
        }
        return jumlah;
    }

    // MinMaks mencari elemen tertua. Jika belum melewati batas, tidak ada yang kedaluwarsa dan pindai berhenti.
    public static int pindaiMinMaks(String[] a, String batas, boolean divideConquer) {
        if (a.length == 0) {
            return 0;
        }
        Searching.HasilMinMaks h = divideConquer ? Searching.minMaksDivideConquer(a) : Searching.minMaksBruteForce(a);
        if (h.min.compareTo(batas) >= 0) {
            return 0;
        }
        return pindaiSequential(a, batas);
    }

    // Array terurut: semua elemen sebelum batas bawah kedaluwarsa.
    public static int pindaiBinary(String[] urut, String batas) {
        return batasBawah(urut, urut.length, batas);
    }

    // ---------- Binary Search pada s[0..len) ----------
    // Indeks pertama yang tidak lebih kecil dari x.
    private static int batasBawah(String[] s, int len, String x) {
        int kiri = 0;
        int kanan = len;
        while (kiri < kanan) {
            int tengah = (kiri + kanan) >>> 1;
            if (s[tengah].compareTo(x) < 0) {
                kiri = tengah + 1;
            } else {
                kanan = tengah;
            }
        }
        return kiri;
    }

    // Indeks pertama yang lebih besar dari x.
    private static int batasAtas(String[] s, int len, String x) {
        int kiri = 0;
        int kanan = len;
        while (kiri < kanan) {
            int tengah = (kiri + kanan) >>> 1;
            if (s[tengah].compareTo(x) <= 0) {
                kiri = tengah + 1;
            } else {
                kanan = tengah;
            }
        }
        return kiri;
    }
}
