# TR PBO - Aplikasi Manajemen Kafe (Java Swing + JDBC + MySQL)

## Cara Menjalankan
1. Jalankan `database/db_kafe.sql` di MySQL (phpMyAdmin / MySQL Workbench).
2. Buka folder ini di NetBeans / IntelliJ / Eclipse, tambahkan library **mysql-connector-j** (.jar).
3. Sesuaikan USER & PASS di `src/cafe/db/DBConnection.java`.
4. Run `cafe.Main`.

Akun: `admin / admin123` (akses penuh) dan `kasir / kasir123` (tanpa menu Kelola Menu).

## Fitur
Login, Dashboard (statistik), CRUD Menu (Admin), Kasir (keranjang, Tunai & QRIS, stok berkurang otomatis),
Riwayat Transaksi, Logout.

## Penerapan OOP (untuk presentasi)
- **Encapsulation**: atribut `private` + getter/setter di `User`, `ItemMenu`, `CartItem`.
- **Inheritance**: `Admin`, `Kasir` extends `User`; `Makanan`, `Minuman` extends `ItemMenu`; `Tunai`, `Qris` extends `Pembayaran`.
- **Abstraction**: `User`, `ItemMenu`, `Pembayaran` adalah abstract class; interface `Refreshable`.
- **Polymorphism**: `getKategori()/getDetail()` beda tiap subclass; `Pembayaran p = Tunai/Qris` dengan
  `validasi()` & `hitungKembalian()` berbeda; `bisaKelolaMenu()` menentukan menu yang tampil.
- **JDBC**: package `dao` (PreparedStatement, transaksi commit/rollback di `TransaksiDAO.simpan`).
