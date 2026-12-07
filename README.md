# Chess Analyzer (Android)

Aplikasi Android sederhana untuk menampilkan posisi dari FEN dan meminta analisis Stockfish.

## Fitur
- Input FEN manual (6 field).
- Preview papan catur dari FEN.
- Analisis UCI Stockfish.
- Best move dan hingga 3 baris variasi (MultiPV).
- Preset posisi awal.

## Persyaratan
- Android Studio (versi yang mendukung Android Gradle Plugin 8.7.3).
- JDK 17.
- Android SDK Platform 35.
- Perangkat Android ARM64-v8a untuk binary yang dipakai pada konfigurasi ini.

## Memasang Stockfish
Binary mesin tidak disertakan di ZIP ini. Stockfish adalah proyek open-source yang didistribusikan terpisah; binary harus cocok dengan ABI perangkat.

1. Dapatkan binary Stockfish Android **ARM64-v8a** dari distribusi resmi/tepercaya Stockfish.
2. Pastikan binary tersebut dapat dijalankan pada Android dan mendukung protokol UCI.
3. Buat folder:
   `app/src/main/assets/stockfish/arm64-v8a/`
4. Salin binary dan beri nama persis `stockfish` (tanpa ekstensi):
   `app/src/main/assets/stockfish/arm64-v8a/stockfish`
5. Jika distribusi engine memerlukan file NNUE eksternal, letakkan file NNUE sesuai instruksi distribusi dan sesuaikan working directory atau opsi engine di `StockfishEngine.kt`.

**Catatan:** jangan mengunduh binary acak dari situs tidak dikenal. Periksa sumber, arsitektur, dan lisensinya. Stockfish berlisensi GPL; jika mendistribusikan aplikasi yang memuat binary Stockfish, sertakan pemberitahuan lisensi dan penuhi kewajiban GPL untuk binary/source yang digunakan.

## Build APK
1. Buka folder `ChessAnalyzerAndroid` di Android Studio.
2. Tunggu Gradle Sync.
3. Tambahkan binary Stockfish sesuai langkah di atas.
4. Pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK debug akan berada di:
   `app/build/outputs/apk/debug/app-debug.apk`

## Pengaturan analisis maksimum
Default: 2 thread, Hash 256 MB, MultiPV 3, waktu analisis 20 detik. Pengaturan ini sengaja dibatasi agar tidak membebani semua perangkat. Untuk ponsel yang lebih kuat, ubah `Threads`, `Hash`, dan `moveTimeMs` di `StockfishEngine.kt`.

## Format FEN
Contoh posisi awal:
`rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1`

FEN berisi:
1. Susunan bidak.
2. Giliran (`w` atau `b`).
3. Hak rokade.
4. Petak en passant.
5. Halfmove clock.
6. Nomor langkah penuh.

Papan pada versi ini adalah preview dari FEN. Untuk mengubah posisi, edit teks FEN secara manual.
