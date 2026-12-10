'use strict';

// Salinan fungsi index.html. Dokumen uji hanya menangkap HTML yang dihasilkan.
function buatRender(baris) {
    const state = { ruangan: [{ id: '17', aktif: baris }] };
    const view = { ruang17: {} };
    const tbody = { innerHTML: '' };
    const document = { getElementById: id => id === 'table-ruang17' ? tbody : null };

        function mergeSort(a, cmp) {
            if (a.length < 2) return a;
            const tengah = a.length >> 1;
            const kiri = mergeSort(a.slice(0, tengah), cmp);
            const kanan = mergeSort(a.slice(tengah), cmp);
            const hasil = [];
            let i = 0, j = 0;
            while (i < kiri.length && j < kanan.length) {
                hasil.push(cmp(kanan[j], kiri[i]) < 0 ? kanan[j++] : kiri[i++]);
            }
            while (i < kiri.length) hasil.push(kiri[i++]);
            while (j < kanan.length) hasil.push(kanan[j++]);
            return hasil;
        }

        function sequentialSearch(a, cocok) {
            const hasil = [];
            for (let i = 0; i < a.length; i++) {
                if (cocok(a[i])) hasil.push(a[i]);
            }
            return hasil;
        }

        function binarySearch(a, banding) {
            let kiri = 0, kanan = a.length - 1;
            while (kiri <= kanan) {
                const tengah = (kiri + kanan) >> 1;
                const c = banding(a[tengah]);
                if (c === 0) return tengah;
                if (c < 0) kiri = tengah + 1;
                else kanan = tengah - 1;
            }
            return -1;
        }

        function binarySearchSemua(a, banding) {
            const tengah = binarySearch(a, banding);
            if (tengah < 0) return [];
            let awal = tengah, akhir = tengah;
            while (awal > 0 && banding(a[awal - 1]) === 0) awal--;
            while (akhir < a.length - 1 && banding(a[akhir + 1]) === 0) akhir++;
            return a.slice(awal, akhir + 1);
        }

        const kunciTeks = x => String(x ?? '').toLowerCase();

        const bandingTeks = (x, y) => (x < y ? -1 : x > y ? 1 : 0);

        function bandingAwalan(nilai, q) {
            const k = kunciTeks(nilai);
            return bandingTeks(k.length > q.length ? k.slice(0, q.length) : k, q);
        }

        function esc(v) {
            return String(v ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
        }

        function jam(ts) { return ts ? String(ts).split(' ')[1] || ts : '-'; }

        function roomData(id) { return state.ruangan.find(r => r.id === id) || { id, nama: id, aktif: [] }; }

        const RUANG_ID = { ruang17: '17', lab: 'LAB' };

        const $ = id => document.getElementById(id);

        function renderRuangan(key) {
            const tbody = $('table-' + key);
            if (!tbody) return;
            const v = view[key];
            let data = roomData(RUANG_ID[key]).aktif.slice();   // urutan waktu masuk dari server

            const arah = v.dir === 'desc' ? -1 : 1;
            if (v.sort) {
                data = mergeSort(data, (a, b) =>
                    arah * (bandingTeks(kunciTeks(a[v.sort]), kunciTeks(b[v.sort])) ||
                            bandingTeks(kunciTeks(a.nim), kunciTeks(b.nim))));
            }

            const q = v.cari.toLowerCase();
            if (q) {
                data = v.sort === v.kolom
                    ? binarySearchSemua(data, d => arah * bandingAwalan(d[v.kolom], q))
                    : sequentialSearch(data, d => bandingAwalan(d[v.kolom], q) === 0);
            }

            if (data.length === 0) {
                const pesan = q ? 'Tidak ada mahasiswa yang cocok dengan pencarian.' : 'Tidak ada mahasiswa yang berada di ruangan ini.';
                tbody.innerHTML = `<tr><td colspan="5" class="py-6 text-center text-palette-deepBlue/60 italic">${pesan}</td></tr>`;
                return;
            }
            tbody.innerHTML = data.map(item => `
                <tr>
                    <td class="py-3.5 px-2 font-bold text-palette-navy">${esc(item.nim)}</td>
                    <td class="py-3.5 px-2 font-semibold text-palette-navy">${esc(item.nama)}</td>
                    <td class="py-3.5 px-2 text-palette-deepBlue/70 font-medium">${esc(item.kelas)}</td>
                    <td class="py-3.5 px-2 font-bold text-palette-deepBlue">${esc(jam(item.masuk))}</td>
                    <td class="py-3.5 px-2 text-right">
                        <button data-nim="${esc(item.nim)}" class="btn-keluar bg-rose-50 hover:bg-rose-100 text-rose-700 text-[11px] font-bold px-3 py-1 rounded-lg transition border border-rose-200">Keluar</button>
                    </td>
                </tr>`).join('');
        }

    return {
        mergeSort, sequentialSearch, binarySearchSemua, kunciTeks, bandingTeks, bandingAwalan,
        atur(skenario) { view.ruang17 = skenario; },
        render() {
            renderRuangan('ruang17');
            return tbody.innerHTML;
        }
    };
}
module.exports = { buatRender };
