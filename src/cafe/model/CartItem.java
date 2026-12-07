package cafe.model;

public class CartItem {
    private ItemMenu menu;
    private int jumlah;
    public CartItem(ItemMenu menu, int jumlah) { this.menu = menu; this.jumlah = jumlah; }
    public ItemMenu getMenu() { return menu; }
    public int getJumlah() { return jumlah; }
    public void tambah(int n) { jumlah += n; }
    public double getSubtotal() { return menu.getHarga() * jumlah; }
}
