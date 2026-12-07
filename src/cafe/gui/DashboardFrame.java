package cafe.gui;

import cafe.dao.MenuDAO;
import cafe.dao.TransaksiDAO;
import cafe.model.User;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class DashboardFrame extends JFrame {
    private User user;
    private CardLayout cards = new CardLayout();
    private JPanel content = new JPanel(cards);
    private Map<String, Refreshable> refreshables = new HashMap<>();
    private JLabel lbMenu = new JLabel("-"), lbTrx = new JLabel("-"), lbOmzet = new JLabel("-");

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("Kafe Kita - Manajemen Kafe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(15, 10, 15, 10));
        side.setBackground(new Color(62, 39, 35));
        JLabel hi = new JLabel("<html><b>" + user.getNama() + "</b><br>" + user.getRole() + "</html>");
        hi.setForeground(Color.WHITE);
        side.add(hi);
        side.add(Box.createVerticalStrut(20));

        content.add(buatBeranda(), "Beranda");
        addNav(side, "Beranda");
        KasirPanel kasir = new KasirPanel(user);
        content.add(kasir, "Kasir"); refreshables.put("Kasir", kasir); addNav(side, "Kasir");
        if (user.bisaKelolaMenu()) {                 // POLYMORPHISM: perilaku tergantung tipe User
            MenuPanel mp = new MenuPanel();
            content.add(mp, "Kelola Menu"); refreshables.put("Kelola Menu", mp); addNav(side, "Kelola Menu");
        }
        RiwayatPanel rp = new RiwayatPanel();
        content.add(rp, "Riwayat"); refreshables.put("Riwayat", rp); addNav(side, "Riwayat");

        side.add(Box.createVerticalGlue());
        JButton out = new JButton("Logout");
        out.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        out.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Logout", JOptionPane.YES_NO_OPTION) == 0) {
                dispose(); new LoginFrame().setVisible(true);
            }
        });
        side.add(out);

        add(side, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        muatBeranda();
    }

    private void addNav(JPanel side, String name) {
        JButton b = new JButton(name);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> {
            if (name.equals("Beranda")) muatBeranda();
            Refreshable r = refreshables.get(name);
            if (r != null) r.refresh();
            cards.show(content, name);
        });
        side.add(b);
        side.add(Box.createVerticalStrut(8));
    }

    private JPanel buatBeranda() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel t = new JLabel("Dashboard");
        t.setFont(new Font("SansSerif", Font.BOLD, 26));
        p.add(t, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(1, 3, 15, 0));
        grid.add(kartu("Total Menu", lbMenu));
        grid.add(kartu("Transaksi Hari Ini", lbTrx));
        grid.add(kartu("Pendapatan Hari Ini", lbOmzet));
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(new EmptyBorder(30, 0, 0, 0));
        center.add(grid, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    private JPanel kartu(String judul, JLabel nilai) {
        JPanel k = new JPanel(new GridLayout(2, 1));
        k.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY), new EmptyBorder(20, 20, 20, 20)));
        nilai.setFont(new Font("SansSerif", Font.BOLD, 24));
        k.add(new JLabel(judul)); k.add(nilai);
        return k;
    }

    private void muatBeranda() {
        try {
            lbMenu.setText(String.valueOf(new MenuDAO().count()));
            double[] r = new TransaksiDAO().ringkasanHariIni();
            lbTrx.setText(String.valueOf((int) r[0]));
            lbOmzet.setText(Util.rupiah(r[1]));
        } catch (Exception e) { Util.error(this, e.getMessage()); }
    }
}
