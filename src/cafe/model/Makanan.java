package cafe.model;

public class Makanan extends ItemMenu {
    public Makanan(int id, String nama, double harga, int stok, String porsi) {
        super(id, nama, harga, stok, porsi);
    }
    @Override public String getKategori() { return "MAKANAN"; }
    @Override public String getDetail() { return "Porsi: " + getVarian(); }
}
