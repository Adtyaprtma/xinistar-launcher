# Xinistar Launcher (prototype)

Buka folder ini di Android Studio (Ladybug+), tunggu Gradle sync, lalu Run.
Setelah terpasang: Settings → Apps → Default apps → Home app → Xinistar Launcher.
`gradle-wrapper.jar` tidak disertakan; Android Studio menanganinya saat sync.

## Desain
UI mengikuti 3 halaman desain Xinistar Launcher (Beranda, Menu Aplikasi, Set Icon):
permukaan solid gelap hangat (terang mengikuti sistem), aksen kuning keemasan, ikon garis 1.75,
squircle 16dp, hero amber, chip kategori, dock pil.
Token ada di `ui/theme/` (warna, radius, tipografi) dan ikon di `ui/icons/Glyph.kt`.

Font desain (Red Hat Text, Instrument Sans, Source Code Pro) belum dibundel:
taruh .ttf di `res/font/` lalu ganti 3 baris di `ui/theme/Type.kt`.

## Fitur
- Home: hero jam/tanggal + "Telusuri", kartu baterai, pil jumlah aplikasi, "Sering Digunakan", dock 5 slot.
- Drawer swipe-up: pencarian, chip kategori, kartu Sering Digunakan, grid 4 kolom / daftar.
- Tekan lama: sematkan/lepas dari dock, geser urutan di dock (kiri/kanan), sembunyikan/tampilkan, info aplikasi.
- Setelan (tombol tune): tampilan Grid/Daftar, saklar ikon garis Xinistar.
- Dock, mode menu, aplikasi tersembunyi, dan hitungan "Sering Digunakan" disimpan (DataStore).

## CI (GitHub Actions)
`.github/workflows/android.yml` membangun APK debug di setiap push/PR dan mengunggahnya sebagai
artifact `XinistarLauncher-debug` (tab Actions → pilih run → Artifacts).
Wrapper belum disertakan, jadi workflow memasang Gradle 8.9 langsung. Opsional, agar `./gradlew` bisa dipakai:
jalankan `gradle wrapper --gradle-version 8.9` sekali di lokal lalu commit folder `gradle/wrapper/` dan `gradlew*`.

## Wallpaper
Setelan (ikon tune di drawer) → "Latar belakang Home": Warna polos (default) atau Wallpaper sistem.
"Ganti wallpaper" membuka pemilih wallpaper sistem. Drawer tetap solid di kedua mode.
