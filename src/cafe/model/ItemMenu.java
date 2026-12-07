package cafe.model;

/** ABSTRACTION + ENCAPSULATION untuk item menu kafe. */
public abstract class ItemMenu {
    private int id;
    private String nama;
    private double harga;
    private int stok;
    private String varian;

    public ItemMenu(int id, String nama, double harga, int stok, String varian) {
        this.id = id; this.nama = nama; this.harga = harga; this.stok = stok; this.varian = varian;
    }
    public int getId() { return id; }
    public String getNama() { return nama; }
    public double getHarga() { return harga; }
    public int getStok() { return stok; }
    public String getVarian() { return varian; }
    public void setNama(String nama) { this.nama = nama; }
    public void setHarga(double harga) { this.harga = harga; }
    public void setStok(int stok) { this.stok = stok; }
    public void setVarian(String varian) { this.varian = varian; }

    public abstract String getKategori();
    public abstract String getDetail();
}
