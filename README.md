# Tugas-Latihan-P13

Aplikasi penjualan minimarket sederhana menggunakan Java (OOP) dan database MySQL (`db_minimarket`).

## Daftar File
- `Barang.java` — Class model barang dan pengelolaan stok (`kurangiStok`, `tambahStok`)
- `Transaksi.java` — Interface kontrak transaksi penjualan dan helper database/struk
- `PenjualanReguler.java` — Implementasi transaksi penjualan reguler (non-member)
- `PenjualanMember.java` — Implementasi transaksi penjualan member (diskon 10%)
- `KoneksiDB.java` — Koneksi JDBC ke database MySQL `db_minimarket`
- `Main.java` — Program utama aplikasi minimarket
- `db_minimarket.sql` — Script SQL pembuatan database dan tabel (`barang`, `transaksi`, `detail_transaksi`)
