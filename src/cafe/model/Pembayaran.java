package cafe.model;

/** ABSTRACTION: kerangka metode pembayaran. */
public abstract class Pembayaran {
    public abstract String getMetode();
    public abstract boolean validasi(double total, double bayar);
    public double hitungKembalian(double total, double bayar) { return bayar - total; }
}
