package cafe.model;

public class Kasir extends User {
    public Kasir(int id, String username, String nama) { super(id, username, nama); }
    @Override public String getRole() { return "KASIR"; }
    @Override public boolean bisaKelolaMenu() { return false; }
}
