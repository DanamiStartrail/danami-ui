# Rilis `danami-ui` `v1.0.0`

**Tanggal Rilis:** Desember 2026  
**Status:** Rilisan Perdana MVP

## Ringkasan Rilis
`v1.0.0` menandai tuntasnya fondasi Minimum Viable Product (MVP) untuk `danami-ui`. Kode sumber telah dimodularisasi ke dalam lapisan `model`, `data`, `ui/theme`, `ui/components`, dan `ui/screen` agar mudah dirawat dan dikembangkan pada iterasi berikutnya.

## Fitur yang Dirilis
1. **Perilaku *Launcher* & Gestur *Back* Stabil:**
   - Menangani `CATEGORY_HOME` dan alur gestur *back* sesuai konteks aktif tanpa memicu transisi berulang.
2. **Tata Letak *Tri-Dock* Simetris:**
   - Menyediakan tiga pintasan bawah (`Cari`, `Menu`, `Set`) dengan pembagian bobot seimbang (`Modifier.weight(1f)`).
3. **Header Jam & Zona Informasi Singkat:**
   - Menampilkan jam, tanggal, sapaan berdasarkan waktu, serta status baterai perangkat secara berkala.
4. **Pencarian Aplikasi Instan:**
   - Mengaktifkan *input* teks dan fokus *keyboard* saat mode cari dibuka, lengkap dengan `imePadding` dan aksi cepat membuka hasil.
5. **Kustomisasi Tema Persisten:**
   - Mendukung pergantian warna aksen (*Ice Blue*, *Sage Green*, *Warm Sand*, *Soft Rose*) dan kepadatan daftar (*Compact* / *Spacious*) melalui `SharedPreferences`.
6. **Kategori Dinamis & *Fallback* Aman:**
   - Mendukung *long-press* aplikasi untuk memilih kategori, serta tambah, *rename*, dan hapus kategori lewat *Command Menu*.
   - Penghapusan kategori membersihkan pemetaan terkait agar aplikasi kembali mengikuti aturan bawaan atau tetap dapat diakses melalui *Semua Aplikasi* dan pencarian.

## Catatan & Arah Pengembangan Selanjutnya
- Zona informasi di bawah tanggal pada `v1.0.0` masih berfokus pada konteks waktu dan baterai; pengembangan lanjutan dapat menambahkan mode informasi tambahan atau interaksi ketuk cepat.
- Fitur pelengkap seperti pengurutan kategori, penyembunyian aplikasi, atau *auto-refresh* daftar aplikasi disiapkan untuk iterasi pasca-`v1.0.0`.