package cafe.model;

/** POLYMORPHISM: Qris memakai perilaku berbeda dari Tunai (uang pas, tanpa kembalian). */
public class Qris extends Pembayaran {
    @Override public String getMetode() { return "QRIS"; }
    @Override public boolean validasi(double total, double bayar) { return bayar == total; }
    @Override public double hitungKembalian(double total, double bayar) { return 0; }
}
