package cafe.model;

/** ABSTRACTION: User adalah kelas abstrak, tidak bisa diinstansiasi langsung. */
public abstract class User {
    // ENCAPSULATION: atribut private, diakses lewat getter
    private int id;
    private String username;
    private String nama;

    public User(int id, String username, String nama) {
        this.id = id; this.username = username; this.nama = nama;
    }
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNama() { return nama; }

    public abstract String getRole();
    public abstract boolean bisaKelolaMenu();
}
