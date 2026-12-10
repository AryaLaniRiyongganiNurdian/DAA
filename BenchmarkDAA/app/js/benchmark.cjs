'use strict';

const { readFileSync } = require('node:fs');
const { performance } = require('node:perf_hooks');
const { buatRender } = require('./aplikasi.cjs');

const format = new Intl.NumberFormat('id-ID');
const formatMs = new Intl.NumberFormat('id-ID', { minimumFractionDigits: 4, maximumFractionDigits: 4 });
const formatMb = new Intl.NumberFormat('id-ID', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const angka = n => format.format(n);
const ms = n => formatMs.format(n);
const mb = n => formatMb.format(Math.max(0, n) / 1048576) + ' MB';
const KALIBRASI = 10000;
const ULANG_LAMBAT = 100;
const ULANG_CEPAT = 100000;
let sink;

function baca(input, ukuran) {
    const [pilihan, ...baris] = readFileSync(input, 'utf8').replace(/\r?\n$/, '').split(/\r?\n/);
    const nilai = s => Buffer.from(s, 'base64').toString('utf8');
    if (baris.length !== ukuran || !/^\d+$/.test(pilihan) || Number(pilihan) >= ukuran) {
        throw new Error('Ukuran atau indeks contoh tidak sesuai');
    }
    return {
        pilihan: Number(pilihan),
        data: baris.map(barisTsv => {
            const [nim, nama, kelas] = barisTsv.split('\t').map(nilai);
            return { nim, nama, kelas, masuk: '2025-01-01 08:00:00' };
        })
    };
}

function cetak(judul, isi) {
    const lebar = judul.map((j, i) => Math.max(j.length, ...isi.map(baris => baris[i].length)));
    const garis = '+' + lebar.map(n => '-'.repeat(n + 2)).join('+') + '+';
    const baris = isi => '| ' + isi.map((sel, i) => sel.padEnd(lebar[i])).join(' | ') + ' |';
    console.log(garis);
    console.log(baris(judul));
    console.log(garis);
    for (const record of isi) console.log(baris(record));
    console.log(garis);
}

function tukar(a, i, j) {
    const sementara = a[i];
    a[i] = a[j];
    a[j] = sementara;
}

function bubble(a, cmp) {
    for (let i = 0; i < a.length - 1; i++) {
        for (let j = 0; j < a.length - 1 - i; j++) {
            if (cmp(a[j], a[j + 1]) > 0) tukar(a, j, j + 1);
        }
    }
    return a;
}

function selection(a, cmp) {
    for (let i = 0; i < a.length - 1; i++) {
        let min = i;
        for (let j = i + 1; j < a.length; j++) {
            if (cmp(a[j], a[min]) < 0) min = j;
        }
        tukar(a, i, min);
    }
    return a;
}

function insertion(a, cmp) {
    for (let i = 1; i < a.length; i++) {
        const nilai = a[i];
        let j = i - 1;
        while (j >= 0 && cmp(a[j], nilai) > 0) {
            a[j + 1] = a[j];
            j--;
        }
        a[j + 1] = nilai;
    }
    return a;
}

function quick(a, cmp) {
    function urut(kiri, kanan) {
        while (kiri < kanan) {
            const pivot = a[(kiri + kanan) >>> 1];
            let i = kiri;
            let j = kanan;
            while (i <= j) {
                while (cmp(a[i], pivot) < 0) i++;
                while (cmp(a[j], pivot) > 0) j--;
                if (i <= j) tukar(a, i++, j--);
            }
            if (j - kiri < kanan - i) {
                urut(kiri, j);
                kiri = i;
            } else {
                urut(i, kanan);
                kanan = j;
            }
        }
    }
    urut(0, a.length - 1);
    return a;
}

function mergeBantu(a, cmp) {
    const bantu = new Array(a.length);
    function urut(kiri, kanan) {
        if (kiri >= kanan) return;
        const tengah = (kiri + kanan) >>> 1;
        urut(kiri, tengah);
        urut(tengah + 1, kanan);
        let i = kiri;
        let j = tengah + 1;
        for (let k = kiri; k <= kanan; k++) {
            if (j > kanan || (i <= tengah && cmp(a[i], a[j]) <= 0)) bantu[k] = a[i++];
            else bantu[k] = a[j++];
        }
        for (let k = kiri; k <= kanan; k++) a[k] = bantu[k];
    }
    urut(0, a.length - 1);
    return a;
}

function binaryDuaBatas(a, banding) {
    function batas(atas) {
        let kiri = 0;
        let kanan = a.length;
        while (kiri < kanan) {
            const tengah = (kiri + kanan) >>> 1;
            const c = banding(a[tengah]);
            if (c < 0 || (atas && c === 0)) kiri = tengah + 1;
            else kanan = tengah;
        }
        return kiri;
    }
    return a.slice(batas(false), batas(true));
}

function cocok(a, b, konteks) {
    if (a.length !== b.length || a.some((baris, i) => baris !== b[i])) {
        throw new Error('MISMATCH: ' + konteks);
    }
}

function satu(operasi) {
    global.gc();
    const awalMemori = process.memoryUsage().heapUsed;
    const t0 = performance.now();
    const hasil = operasi();
    const waktu = performance.now() - t0;
    const memori = process.memoryUsage().heapUsed - awalMemori;
    return { hasil, waktu, memori };
}

function rata(operasi, ulang) {
    let jumlah = 0;
    const t0 = performance.now();
    for (let i = 0; i < ulang; i++) jumlah += operasi().length;
    const waktu = (performance.now() - t0) / ulang;
    sink = jumlah;
    return waktu;
}

function sorting(data, app, cmp) {
    console.log('\nBENCHMARK A1 SORTING | N = ' + angka(data.length));
    const algoritma = [
        ['Bubble Sort', 'Brute Force', 'O(n^2)', bubble, true],
        ['Selection Sort', 'Brute Force', 'O(n^2)', selection, true],
        ['Insertion Sort', 'Decrease by a Constant', 'O(n^2)', insertion, true],
        ['Quick Sort', 'Divide and Conquer', 'O(n log n) rata-rata', quick, false],
        ['Merge Sort array bantu', 'Divide and Conquer', 'O(n log n)', mergeBantu, false],
        ['Merge Sort index.html', 'Divide and Conquer', 'O(n log n)', app.mergeSort, false]
    ];
    const hasil = algoritma.map(([nama, paradigma, kompleksitas, operasi, kuadratik]) => {
        const estimasi = kuadratik && data.length > KALIBRASI;
        const salinan = data.slice(0, estimasi ? KALIBRASI : data.length);
        let waktu;
        let memori;
        let urut;
        if (estimasi) {
            const t0 = performance.now();
            urut = operasi(salinan, cmp);
            waktu = (performance.now() - t0) * (data.length / salinan.length) ** 2;
        } else {
            const ukur = satu(() => operasi(salinan, cmp));
            ({ hasil: urut, waktu, memori } = ukur);
        }
        cocok(urut, data.slice(0, salinan.length).sort(cmp), nama);
        return [nama, paradigma, kompleksitas, estimasi ? '~' + ms(waktu) + ' (estimasi)' : ms(waktu),
            estimasi ? '-' : mb(memori), estimasi ? 'SKIP' : 'VALID'];
    });
    cetak(['Algoritma','Paradigma','Kompleksitas','Waktu (ms)','Memori Tambahan','Validasi'], hasil);
    console.log('Estimasi N > 10.000 = waktu sampel 10.000 x (N / 10.000)^2.');
    console.log('Memori Tambahan = selisih heapUsed, dipengaruhi Garbage Collector.');
}

function awalan(data, pilihan, app, cmp) {
    console.log('\nBENCHMARK A2 PENCARIAN AWALAN | N = ' + angka(data.length));
    const urut = app.mergeSort(data, cmp);
    const contoh = data[pilihan].nim;
    const panjang = contoh.length;
    const skenario = [
        ['Awalan pendek', contoh.slice(0, Math.max(1, Math.floor(panjang / 3)))],
        ['Awalan panjang', contoh.slice(0, Math.max(1, Math.floor(3 * panjang / 4)))],
        ['Awalan tidak ada', urut.at(-1).nim + '~']
    ];
    const hasil = [];
    for (const [nama, pola] of skenario) {
        const q = pola.toLowerCase();
        const banding = b => app.bandingAwalan(b.nim, q);
        const acuan = urut.filter(b => b.nim.toLowerCase().startsWith(q));
        const algoritma = [
            ['Sequential Search', 'O(n*p)', ULANG_LAMBAT, () => app.sequentialSearch(urut, b => banding(b) === 0)],
            ['Binary Search + perluas (index.html)', 'O(p*(log n + k))', ULANG_LAMBAT, () => app.binarySearchSemua(urut, banding)],
            ['Dua Binary Search', 'O(p*log n + k)', ULANG_CEPAT, () => binaryDuaBatas(urut, banding)]
        ];
        for (const [namaAlgoritma, kompleksitas, ulang, operasi] of algoritma) {
            cocok(operasi(), acuan, nama + ' / ' + namaAlgoritma);
            const waktu = rata(operasi, ulang);
            hasil.push([nama, pola, namaAlgoritma, kompleksitas, angka(acuan.length), ms(waktu), angka(ulang), 'MATCH']);
        }
    }
    cetak(['Skenario','Pola','Algoritma','Kompleksitas','Jumlah cocok','Rata-rata Waktu (ms)','Ulangan','Validasi'], hasil);
    console.log('Ketiga kandidat memakai array terurut dan mengembalikan array berisi seluruh kecocokan.');
    console.log('p = panjang pola dan k = jumlah kecocokan.');
    return skenario[0][1];
}

function render(data, pola, app, cmpNim) {
    console.log('\nBENCHMARK A3 RENDER RUANGAN | N = ' + angka(data.length));
    const q = pola.toLowerCase();
    const cocokNim = data.filter(b => b.nim.toLowerCase().startsWith(q));
    const hasil = [];
    for (const kolomUrut of ['nim','nama']) {
        const sama = kolomUrut === 'nim';
        const skenario = sama ? 'Kolom sama (urut NIM, cari NIM)' : 'Kolom berbeda (urut nama, cari NIM)';
        app.atur({ sort: kolomUrut, dir: 'asc', cari: pola, kolom: 'nim' });
        const ukur = satu(() => app.render());
        const cmp = sama ? cmpNim : (a, b) => app.bandingTeks(app.kunciTeks(a.nama), app.kunciTeks(b.nama)) || cmpNim(a, b);
        const acuan = cocokNim.slice().sort(cmp).map(b => b.nim);
        const nim = Array.from(ukur.hasil.matchAll(/data-nim="([^"]*)"/g), m => m[1]);
        cocok(nim, acuan, skenario);
        hasil.push([skenario, pola, angka(nim.length), ms(ukur.waktu), ukur.waktu < 100 ? 'Ya' : 'Tidak', 'MATCH']);
    }
    cetak(['Skenario','Pola','Jumlah cocok','Waktu (ms)','Di bawah 100 ms','Validasi'], hasil);
    console.log('Satu render per skenario. Waktu mencakup salin, urut, cari, dan susun HTML. Node tidak memproses DOM.');
}

function main() {
    const [, , input, n] = process.argv;
    if (!input || !/^\d+$/.test(n) || typeof global.gc !== 'function') {
        throw new Error('Gunakan node --expose-gc benchmark.cjs BERKAS_TSV N');
    }
    const { data, pilihan } = baca(input, Number(n));
    const app = buatRender(data);
    const cmp = (a, b) => app.bandingTeks(app.kunciTeks(a.nim), app.kunciTeks(b.nim));
    console.log('Node ' + process.version + ' | V8 ' + process.versions.v8);
    console.log('Data mahasiswa dari MySQL melalui DataLoader. Waktu masuk pada fixture bersifat sintetis.');
    sorting(data, app, cmp);
    const pola = awalan(data, pilihan, app, cmp);
    render(data, pola, app, cmp);
}

main();
