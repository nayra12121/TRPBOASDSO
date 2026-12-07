package cafe.gui;

import cafe.dao.MenuDAO;
import cafe.model.*;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** CRUD data menu (khusus Admin). */
public class MenuPanel extends JPanel implements Refreshable {
    private MenuDAO dao = new MenuDAO();
    private DefaultTableModel model = Util.model("ID", "Nama", "Kategori", "Harga", "Stok", "Detail");
    private JTable table = new JTable(model);
    private JTextField tfNama = new JTextField(), tfHarga = new JTextField(),
                       tfStok = new JTextField(), tfVarian = new JTextField();
    private JComboBox<String> cbKat = new JComboBox<>(new String[]{"MAKANAN", "MINUMAN"});
    private List<ItemMenu> data;
    private int selectedId = -1;

    public MenuPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel t = new JLabel("Kelola Menu");
        t.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(t, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Nama")); form.add(tfNama);
        form.add(new JLabel("Kategori")); form.add(cbKat);
        form.add(new JLabel("Harga")); form.add(tfHarga);
        form.add(new JLabel("Stok")); form.add(tfStok);
        form.add(new JLabel("Porsi / Ukuran")); form.add(tfVarian);
        JButton bAdd = new JButton("Tambah"), bUpd = new JButton("Ubah"),
                bDel = new JButton("Hapus"), bClr = new JButton("Reset");
        JPanel btn = new JPanel(new GridLayout(1, 4, 6, 0));
        btn.add(bAdd); btn.add(bUpd); btn.add(bDel); btn.add(bClr);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.add(form, BorderLayout.CENTER); south.add(btn, BorderLayout.SOUTH);
        JPanel east = new JPanel(new BorderLayout());
        east.setPreferredSize(new Dimension(300, 0));
        east.add(south, BorderLayout.NORTH);
        add(east, BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (e.getValueIsAdjusting() || r < 0) return;
            ItemMenu m = data.get(r);
            selectedId = m.getId();
            tfNama.setText(m.getNama()); cbKat.setSelectedItem(m.getKategori());
            tfHarga.setText(String.valueOf((long) m.getHarga()));
            tfStok.setText(String.valueOf(m.getStok())); tfVarian.setText(m.getVarian());
        });
        bAdd.addActionListener(e -> simpan(true));
        bUpd.addActionListener(e -> simpan(false));
        bDel.addActionListener(e -> hapus());
        bClr.addActionListener(e -> reset());
        refresh();
    }

    private void simpan(boolean baru) {
        try {
            if (!baru && selectedId < 0) { Util.error(this, "Pilih data di tabel dulu."); return; }
            String nama = tfNama.getText().trim();
            if (nama.isEmpty()) { Util.error(this, "Nama wajib diisi."); return; }
            double harga = Double.parseDouble(tfHarga.getText().trim());
            int stok = Integer.parseInt(tfStok.getText().trim());
            String varian = tfVarian.getText().trim().isEmpty() ? "-" : tfVarian.getText().trim();
            int id = baru ? 0 : selectedId;
            ItemMenu m = cbKat.getSelectedItem().equals("MAKANAN")
                ? new Makanan(id, nama, harga, stok, varian) : new Minuman(id, nama, harga, stok, varian);
            if (baru) dao.insert(m); else dao.update(m);
            refresh(); reset();
        } catch (NumberFormatException ex) {
            Util.error(this, "Harga dan stok harus berupa angka.");
        } catch (Exception ex) { Util.error(this, ex.getMessage()); }
    }

    private void hapus() {
        if (selectedId < 0) { Util.error(this, "Pilih data di tabel dulu."); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus menu ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != 0) return;
        try { dao.delete(selectedId); refresh(); reset(); }
        catch (Exception ex) { Util.error(this, "Tidak bisa dihapus (mungkin sudah dipakai transaksi):\n" + ex.getMessage()); }
    }

    private void reset() {
        selectedId = -1; tfNama.setText(""); tfHarga.setText(""); tfStok.setText(""); tfVarian.setText("");
        table.clearSelection();
    }

    @Override public void refresh() {
        try {
            data = dao.getAll();
            model.setRowCount(0);
            for (ItemMenu m : data)   // POLYMORPHISM: getKategori()/getDetail() beda tiap subclass
                model.addRow(new Object[]{m.getId(), m.getNama(), m.getKategori(),
                                          Util.rupiah(m.getHarga()), m.getStok(), m.getDetail()});
        } catch (Exception ex) { Util.error(this, ex.getMessage()); }
    }
}
