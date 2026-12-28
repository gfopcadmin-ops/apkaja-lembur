# Kalkulator Lembur & THR — APK Aja

**Upah sejam** = upah sebulan ÷ 173 (PP 35/2021 Pasal 32). — aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/kalkulator-lembur/). Tanpa iklan, tanpa pelacakan, tanpa izin apa pun.

## Fitur

- **Upah sejam** = upah sebulan ÷ 173 (PP 35/2021 Pasal 32).
- **Lembur hari kerja**: jam ke-1 = 1,5× upah sejam, jam berikutnya = 2× (Pasal 31 ayat 1).
- **Lembur hari istirahat mingguan/libur resmi**: pola 5 hari kerja (jam 1–8 ×2, jam 9 ×3, jam 10–12 ×4) atau pola 6 hari kerja (jam 1–7 ×2, jam 8 ×3, jam 9–11 ×4).
- **THR**: masa kerja ≥12 bulan = 1× upah sebulan; 1–11 bulan = prorata (masa kerja ÷ 12); <1 bulan belum berhak.
- Isian terakhir tersimpan otomatis; **tanpa iklan, tanpa izin, tanpa internet**.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Upah sejam | upah sebulan ÷ 173 |
| Lembur hari kerja | jam ke-1 ×1,5; jam berikutnya ×2 |
| Libur, pola 5 hari | jam 1–8 ×2; jam 9 ×3; jam 10–12 ×4 |
| Libur, pola 6 hari | jam 1–7 ×2; jam 8 ×3; jam 9–11 ×4 |
| Batas lembur | 4 jam/hari dan 18 jam/minggu (tidak berlaku untuk lembur di hari libur) |
| THR | Peraturan Menteri Ketenagakerjaan No. 6/2016 |

Hasil adalah **estimasi** sesuai PP 35/2021 dan UU 27/2026; kebijakan perusahaan atau perjanjian kerja bisa berbeda.

## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-lembur-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/kalkulator-lembur/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-lembur-1.0.0.apk
```

Bandingkan dengan isi `apkaja-lembur-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.lembur` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | ±50 KB |

## Privasi

Semua data (isian terakhir) disimpan lokal memakai `SharedPreferences`. Aplikasi tidak memiliki izin internet dan tidak mengirim data ke mana pun.

## Struktur proyek

```
AndroidManifest.xml          manifest (tanpa izin)
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/lembur/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/lembur-1.0.0.apk + dist/lembur-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**Overtime & THR Calculator** — offline Android app for Indonesian overtime pay (1/173 formula, PP 35/2021) and holiday bonus (THR prorata). No ads, no permissions, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
