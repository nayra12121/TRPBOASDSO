package cafe.gui;

import cafe.dao.UserDAO;
import cafe.model.User;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {
    private JTextField tfUser = new JTextField();
    private JPasswordField pfPass = new JPasswordField();

    public LoginFrame() {
        setTitle("Login - Kafe Kita");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(360, 330);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.setBorder(new EmptyBorder(20, 30, 20, 30));
        JLabel title = new JLabel("Kafe Kita", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel sub = new JLabel("Silakan login untuk melanjutkan", SwingConstants.CENTER);
        JButton btn = new JButton("Login");
        btn.addActionListener(e -> login());

        p.add(title); p.add(sub);
        p.add(new JLabel("Username")); p.add(tfUser);
        p.add(new JLabel("Password")); p.add(pfPass);
        p.add(btn);
        add(p);
        getRootPane().setDefaultButton(btn);
    }

    private void login() {
        try {
            User u = new UserDAO().login(tfUser.getText().trim(), new String(pfPass.getPassword()));
            if (u == null) { Util.error(this, "Username atau password salah!"); return; }
            new DashboardFrame(u).setVisible(true);
            dispose();
        } catch (Exception ex) {
            Util.error(this, "Gagal terhubung ke database:\n" + ex.getMessage());
        }
    }
}
