File di folder ini ditemukan di proyek dengan tanggal 17 Des (bukan dari sesi ini) dan bentrok dengan
implementasi baru (deklarasi ganda `AppCategory` & `SuryaColors`), sehingga dipindahkan ke sini.
Tidak dihapus. Padanannya di kode aktif:
  IconPack.kt     -> data/AppClassifier.kt + ui/icons/Glyph.kt
  LineIconView.kt -> LineIcon() di ui/icons/Glyph.kt
  Color.kt        -> SuryaColors di ui/theme/Theme.kt
  Dimens.kt       -> SuryaShape di ui/theme/Theme.kt (Gutter/Motion belum dipakai)
