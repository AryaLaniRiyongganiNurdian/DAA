import java.util.Comparator;

/** Kandidat menu 3 pada baris dengan pembanding selain urutan String. */
final class UrutPembanding {
    private UrutPembanding() {}

    static <T> void jalankan(int kode, T[] data, Comparator<T> cmp) {
        switch (kode) {
            case 0 -> bubble(data, cmp);
            case 1 -> selection(data, cmp);
            case 2 -> insertion(data, cmp);
            case 3 -> aplikasi.Sorting.mergeSort(data, cmp);
            default -> quick(data, cmp, 0, data.length - 1);
        }
    }

    private static <T> void bubble(T[] a, Comparator<T> cmp) {
        for (int i = 0; i < a.length - 1; i++) {
            for (int j = 0; j < a.length - 1 - i; j++) {
                if (cmp.compare(a[j], a[j + 1]) > 0) tukar(a, j, j + 1);
            }
        }
    }

    private static <T> void selection(T[] a, Comparator<T> cmp) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                if (cmp.compare(a[j], a[min]) < 0) min = j;
            }
            tukar(a, i, min);
        }
    }

    private static <T> void insertion(T[] a, Comparator<T> cmp) {
        for (int i = 1; i < a.length; i++) {
            T kunci = a[i];
            int j = i - 1;
            while (j >= 0 && cmp.compare(a[j], kunci) > 0) {
                a[j + 1] = a[j--];
            }
            a[j + 1] = kunci;
        }
    }

    private static <T> void quick(T[] a, Comparator<T> cmp, int kiri, int kanan) {
        while (kiri < kanan) {
            T pivot = a[(kiri + kanan) >>> 1];
            int i = kiri;
            int j = kanan;
            while (i <= j) {
                while (cmp.compare(a[i], pivot) < 0) i++;
                while (cmp.compare(a[j], pivot) > 0) j--;
                if (i <= j) tukar(a, i++, j--);
            }
            if (j - kiri < kanan - i) {
                quick(a, cmp, kiri, j);
                kiri = i;
            } else {
                quick(a, cmp, i, kanan);
                kanan = j;
            }
        }
    }

    private static <T> void tukar(T[] a, int i, int j) {
        T sementara = a[i];
        a[i] = a[j];
        a[j] = sementara;
    }
}
