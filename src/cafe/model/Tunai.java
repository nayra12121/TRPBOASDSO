package cafe.model;

public class Tunai extends Pembayaran {
    @Override public String getMetode() { return "TUNAI"; }
    @Override public boolean validasi(double total, double bayar) { return bayar >= total; }
}
