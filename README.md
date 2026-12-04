# Simulator Toko Buah — Hash Table dengan Chaining

Aplikasi desktop JavaFX yang memvisualisasikan **hash table dengan separate chaining** lewat studi kasus toko buah: setiap buah disimpan di "rak" (bucket) berdasarkan hasil hash nama buah, dan tabrakan (collision) ditampilkan sebagai rantai node.

Proyek Ujian Akhir Semester mata kuliah **Pemrograman Berorientasi Objek** — Semester 2, Informatika.

## Fitur

- **Hash table dinamis** dengan kapasitas tetap dan strategi hash yang bisa ditukar (`HashStrategy` interface)
- **Penjelasan rumus hash langkah demi langkah** — setiap operasi menampilkan perhitungan nilai ASCII per karakter, penjumlahan, dan modulo
- **Visualisasi rak** — grid bucket + rantai node untuk memperlihatkan collision secara langsung
- **Auto-rehash** saat load factor mencapai 0.9
- **Persistensi riwayat** ke SQLite via ORMLite (`BuahHistory`: nama buah + jenis operasi)
- **Panel email** simulasi notifikasi transaksi
- **Factory pattern** (`BuahFactory`) untuk pembuatan objek buah

## Struktur Proyek

```
src/main/java/com/tokobuah/
├── core/
│   ├── HashStrategy.java        # interface: hitungHash + dapatkanDetailPerhitungan
│   ├── AsciiHashStrategy.java   # implementasi: sum of ASCII % kapasitas
│   └── TokoBuahHash.java        # hash table, chaining, load factor, rehash
├── model/
│   ├── Buah.java                # nama + stok
│   ├── BuahHistory.java         # entity ORMLite (riwayat operasi)
│   └── RakNode.java             # node rantai per bucket
├── pattern/
│   ├── BuahFactory.java         # factory untuk objek Buah
│   └── SistemTokoFacade.java    # facade: hash system + DAO SQLite
└── ui/
    └── TokoBuahApp.java         # JavaFX Application, seluruh tampilan
```

## Cara Menjalankan

Prasyarat: **JDK 25** dan **Maven**.

```bash
mvn javafx:run
```

Build saja:

```bash
mvn clean package
```

File `tokobuah.db` dibuat otomatis di direktori kerja saat pertama dijalankan.

## Algoritma Hash

`AsciiHashStrategy` memakai *sum of ASCII codes*:

```
hash(key) = (Σ nilai ASCII tiap karakter key) mod kapasitas
```

Contoh untuk `"Apel"` dengan kapasitas 10:

```
'A'(65) + 'p'(112) + 'e'(101) + 'l'(108) = 386
386 % 10 = 6  →  masuk Rak[6]
```

Karena hanya menjumlahkan, dua nama dengan total ASCII sama akan jatuh ke bucket yang sama — inilah collision yang divisualisasikan. Penanganannya **separate chaining**: `RakNode` menyimpan `next` sehingga beberapa buah bisa berbagi satu rak.

Ketika `loadFactor = jumlahElemenUnik / kapasitas >= 0.9`, tabel otomatis **rehash**: kapasitas digandakan dan semua entri dihitung ulang posisinya.

## Desain OOP yang Diterapkan

| Prinsip / Pattern | Penerapan |
|---|---|
| **Strategy** | `HashStrategy` — algoritma hash bisa diganti tanpa mengubah `TokoBuahHash` |
| **Facade** | `SistemTokoFacade` — menyembunyikan hash table + DAO di balik satu API |
| **Factory** | `BuahFactory` — terpusat untuk pembuatan `Buah` |
| **Encapsulation** | Field `private` di semua model, akses lewat getter/mutator |
| **Interface segregation** | `HashStrategy` hanya 2 method, keduanya spesifik ke kebutuhan hash |

## Lisensi

Proyek akademik — bebas dipelajari dan dipakai sebagai referensi belajar.
