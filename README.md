# danami-ui

Minimalist custom launcher berbasis **Kotlin** dan **Jetpack Compose** yang dirancang untuk efisiensi ruang layar, navigasi yang tenang dan terukur, serta keseimbangan visual simetris.

## Filosofi & Desain
- **Minimalisme & Keseimbangan Visual:** Mengutamakan tipografi bersih, ruang kosong yang lega, dan simetri tata letak pada layar utama.
- **Tri-Dock (`Cari` · `Menu` · `Set`):** Bilah pintasan bawah tiga titik yang proporsional untuk memisahkan akses pencarian cepat, menu perintah/kustomisasi, dan pengaturan sistem tanpa memenuhi layar dengan *search bar* permanen.
- **Persistensi Lokal:** Menyimpan preferensi tema dan kategori secara mandiri menggunakan `SharedPreferences` tanpa ketergantungan layanan cloud.

## Fitur Utama (`v1.0.0`)
- **Inti *Home Launcher* & Navigasi Gestur *Back*:** Berjalan sebagai aplikasi *home* bawaan dengan prioritas `BackHandler` berjenjang (pencarian → dialog/menu → kategori → beranda) tanpa animasi transisi berulang.
- ***ClockHeader* & Zona Informasi:** Menampilkan jam dan tanggal *real-time* beserta ringkasan konteks singkat (sapaan waktu dan persentase baterai).
- **Pencarian Instan:** Pencarian cepat berdasarkan nama aplikasi dan *package name* dengan *auto-focus* serta penyesuaian ruang *keyboard* (`imePadding`).
- **Kustomisasi Tema:** Pemilihan warna aksen (*Ice Blue*, *Sage Green*, *Warm Sand*, *Soft Rose*) dan kepadatan jarak daftar (*Compact* vs *Spacious*).
- **Manajemen Kategori Dinamis:** Pengelompokan aplikasi via *long-press* serta penambahan, pengubahan nama (*rename*), dan penghapusan kategori dengan pembersihan pemetaan yang aman ke aturan bawaan atau *Semua Aplikasi*.

## Struktur Proyek
```text
app/src/main/java/com/danami/ui/
├── MainActivity.kt
├── model/
│   └── LauncherModels.kt
├── data/
│   ├── AppRepository.kt
│   └── PreferencesRepository.kt
└── ui/
    ├── theme/
    │   ├── Color.kt
    │   └── Theme.kt
    ├── components/
    │   ├── CategoryEditDialog.kt
    │   ├── CategoryManagerDialog.kt
    │   ├── ClockHeader.kt
    │   ├── CommandMenuDialog.kt
    │   ├── SearchBarSection.kt
    │   ├── ThemeSettingsDialog.kt
    │   └── TriDockBar.kt
    └── screen/
        └── LauncherHomeScreen.kt
```

## Build & Instalasi
Pastikan Android SDK dan Gradle wrapper tersedia di direktori proyek, lalu jalankan:

```bash
./gradlew installDebug
```

Untuk menghasilkan build *release*:

```bash
./gradlew assembleRelease
```

## Dokumentasi Rilis
Lihat catatan lengkap rilisan perdana pada [`RELEASE_NOTES_v1.0.0.md`](RELEASE_NOTES_v1.0.0.md).