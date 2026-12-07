package cafe.gui;

import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class Util {
    public static String rupiah(double v) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(v);
    }
    public static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
    public static void error(java.awt.Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    public static void info(java.awt.Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
