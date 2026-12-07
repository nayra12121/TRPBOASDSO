package cafe.model;

public class Minuman extends ItemMenu {
    public Minuman(int id, String nama, double harga, int stok, String ukuran) {
        super(id, nama, harga, stok, ukuran);
    }
    @Override public String getKategori() { return "MINUMAN"; }
    @Override public String getDetail() { return "Ukuran: " + getVarian(); }
}
