CREATE DATABASE IF NOT EXISTS db_kafe;
USE db_kafe;

DROP TABLE IF EXISTS detail_transaksi;
DROP TABLE IF EXISTS transaksi;
DROP TABLE IF EXISTS menu;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(64) NOT NULL,
  nama VARCHAR(100) NOT NULL,
  role ENUM('ADMIN','KASIR') NOT NULL
);

CREATE TABLE menu (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  kategori ENUM('MAKANAN','MINUMAN') NOT NULL,
  harga DOUBLE NOT NULL,
  stok INT NOT NULL DEFAULT 0,
  varian VARCHAR(50) DEFAULT '-'
);

CREATE TABLE transaksi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
  kasir_id INT NOT NULL,
  total DOUBLE NOT NULL,
  metode VARCHAR(20) NOT NULL,
  bayar DOUBLE NOT NULL,
  kembalian DOUBLE NOT NULL,
  FOREIGN KEY (kasir_id) REFERENCES users(id)
);

CREATE TABLE detail_transaksi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  transaksi_id INT NOT NULL,
  menu_id INT NOT NULL,
  jumlah INT NOT NULL,
  subtotal DOUBLE NOT NULL,
  FOREIGN KEY (transaksi_id) REFERENCES transaksi(id) ON DELETE CASCADE,
  FOREIGN KEY (menu_id) REFERENCES menu(id)
);

-- Password disimpan dalam bentuk hash SHA-256
INSERT INTO users (username, password, nama, role) VALUES
('admin', SHA2('admin123',256), 'Administrator', 'ADMIN'),
('kasir', SHA2('kasir123',256), 'Kasir Satu', 'KASIR');

INSERT INTO menu (nama, kategori, harga, stok, varian) VALUES
('Nasi Goreng', 'MAKANAN', 22000, 30, 'Reguler'),
('Mie Goreng', 'MAKANAN', 20000, 30, 'Reguler'),
('Roti Bakar', 'MAKANAN', 15000, 25, 'Kecil'),
('Kentang Goreng', 'MAKANAN', 17000, 40, 'Besar'),
('Espresso', 'MINUMAN', 15000, 50, 'Small'),
('Cappuccino', 'MINUMAN', 23000, 50, 'Medium'),
('Caffe Latte', 'MINUMAN', 25000, 50, 'Large'),
('Es Teh Manis', 'MINUMAN', 8000, 60, 'Medium');
