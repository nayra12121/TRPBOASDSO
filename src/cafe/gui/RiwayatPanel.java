package cafe.gui;

import cafe.dao.TransaksiDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class RiwayatPanel extends JPanel implements Refreshable {
    private DefaultTableModel model = Util.model("ID", "Tanggal", "Kasir", "Metode", "Total", "Bayar", "Kembalian");

    public RiwayatPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel t = new JLabel("Riwayat Transaksi");
        t.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(t, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        JButton b = new JButton("Refresh");
        b.addActionListener(e -> refresh());
        add(b, BorderLayout.SOUTH);
        refresh();
    }

    @Override public void refresh() {
        try {
            model.setRowCount(0);
            for (Object[] r : new TransaksiDAO().riwayat()) {
                r[4] = Util.rupiah((Double) r[4]); r[5] = Util.rupiah((Double) r[5]); r[6] = Util.rupiah((Double) r[6]);
                model.addRow(r);
            }
        } catch (Exception ex) { Util.error(this, ex.getMessage()); }
    }
}
