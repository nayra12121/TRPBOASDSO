package cafe.model;

/** INHERITANCE: Admin mewarisi User. */
public class Admin extends User {
    public Admin(int id, String username, String nama) { super(id, username, nama); }
    @Override public String getRole() { return "ADMIN"; }
    @Override public boolean bisaKelolaMenu() { return true; }
}
