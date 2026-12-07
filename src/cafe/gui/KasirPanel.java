package cafe.gui;

import cafe.dao.MenuDAO;
import cafe.dao.TransaksiDAO;
import cafe.model.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Transaksi penjualan / kasir. */
public class KasirPanel extends JPanel implements Refreshable {
    private User user;
    private MenuDAO menuDAO = new MenuDAO();
    private List<ItemMenu> menus = new ArrayList<>();
    private List<CartItem> cart = new ArrayList<>();
    private DefaultTableModel mMenu = Util.model("Nama", "Kategori", "Harga", "Stok");
    private DefaultTableModel mCart = Util.model("Menu", "Qty", "Subtotal");
    private JTable tMenu = new JTable(mMenu), tCart = new JTable(mCart);
    private JSpinner spQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private JComboBox<String> cbMetode = new JComboBox<>(new String[]{"Tunai", "QRIS"});
    private JTextField tfBayar = new JTextField();
    private JLabel lbTotal = new JLabel("Total: Rp0");

    public KasirPanel(User user) {
        this.user = user;
        setLayout(new GridLayout(1, 2, 12, 0));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel left = new JPanel(new BorderLayout(0, 8));
        JLabel t1 = new JLabel("Pilih Menu"); t1.setFont(new Font("SansSerif", Font.BOLD, 20));
        left.add(t1, BorderLayout.NORTH);
        left.add(new JScrollPane(tMenu), BorderLayout.CENTER);
        JPanel add = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bAdd = new JButton("Tambah ke Keranjang");
        add.add(new JLabel("Qty")); add.add(spQty); add.add(bAdd);
        left.add(add, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(0, 8));
        JLabel t2 = new JLabel("Keranjang"); t2.setFont(new Font("SansSerif", Font.BOLD, 20));
        right.add(t2, BorderLayout.NORTH);
        right.add(new JScrollPane(tCart), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new GridLayout(0, 2, 6, 6));
        lbTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        JButton bDel = new JButton("Hapus Item"), bPay = new JButton("Proses Pembayaran");
        bottom.add(lbTotal); bottom.add(bDel);
        bottom.add(new JLabel("Metode")); bottom.add(cbMetode);
        bottom.add(new JLabel("Uang Dibayar")); bottom.add(tfBayar);
        bottom.add(new JLabel()); bottom.add(bPay);
        right.add(bottom, BorderLayout.SOUTH);
        add(left); add(right);

        bAdd.addActionListener(e -> tambah());
        bDel.addActionListener(e -> { int r = tCart.getSelectedRow(); if (r >= 0) { cart.remove(r); renderCart(); } });
        bPay.addActionListener(e -> bayar());
        cbMetode.addActionListener(e -> tfBayar.setEnabled(cbMetode.getSelectedItem().equals("Tunai")));
        refresh();
    }

    private double total() { double s = 0; for (CartItem c : cart) s += c.getSubtotal(); return s; }

    private void tambah() {
        int r = tMenu.getSelectedRow();
        if (r < 0) { Util.error(this, "Pilih menu dulu."); return; }
        ItemMenu m = menus.get(r);
        int qty = (Integer) spQty.getValue();
        int sudah = 0;
        for (CartItem c : cart) if (c.getMenu().getId() == m.getId()) sudah = c.getJumlah();
        if (sudah + qty > m.getStok()) { Util.error(this, "Stok tidak cukup (sisa " + m.getStok() + ")."); return; }
        boolean ada = false;
        for (CartItem c : cart) if (c.getMenu().getId() == m.getId()) { c.tambah(qty); ada = true; }
        if (!ada) cart.add(new CartItem(m, qty));
        renderCart();
    }

    private void renderCart() {
        mCart.setRowCount(0);
        for (CartItem c : cart)
            mCart.addRow(new Object[]{c.getMenu().getNama(), c.getJumlah(), Util.rupiah(c.getSubtotal())});
        lbTotal.setText("Total: " + Util.rupiah(total()));
    }

    private void bayar() {
        if (cart.isEmpty()) { Util.error(this, "Keranjang masih kosong."); return; }
        double total = total();
        // POLYMORPHISM: variabel bertipe Pembayaran, objeknya Tunai atau Qris
        Pembayaran p = cbMetode.getSelectedItem().equals("Tunai") ? new Tunai() : new Qris();
        double bayar;
        try {
            bayar = p instanceof Qris ? total : Double.parseDouble(tfBayar.getText().trim());
        } catch (NumberFormatException ex) { Util.error(this, "Jumlah uang harus berupa angka."); return; }
        if (!p.validasi(total, bayar)) { Util.error(this, "Pembayaran tidak valid / uang kurang."); return; }
        if (p instanceof Qris && JOptionPane.showConfirmDialog(this,
                "Scan QRIS untuk membayar " + Util.rupiah(total) + "\nPembayaran sudah diterima?",
                "QRIS", JOptionPane.YES_NO_OPTION) != 0) return;
        try {
            int id = new TransaksiDAO().simpan(user, cart, p, total, bayar);
            Util.info(this, "Transaksi #" + id + " berhasil!\nTotal: " + Util.rupiah(total)
                + "\nMetode: " + p.getMetode() + "\nKembalian: " + Util.rupiah(p.hitungKembalian(total, bayar)));
            cart.clear(); renderCart(); tfBayar.setText(""); refresh();
        } catch (Exception ex) { Util.error(this, ex.getMessage()); }
    }

    @Override public void refresh() {
        try {
            menus = menuDAO.getAll();
            mMenu.setRowCount(0);
            for (ItemMenu m : menus)
                mMenu.addRow(new Object[]{m.getNama() + " (" + m.getVarian() + ")", m.getKategori(),
                                          Util.rupiah(m.getHarga()), m.getStok()});
        } catch (Exception ex) { Util.error(this, ex.getMessage()); }
    }
}
