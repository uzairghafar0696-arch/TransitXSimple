package util;

import javax.swing.*;
import java.awt.*;

public class UIConstants {
    private UIConstants() {}

    public static final Color BLUE    = new Color(0x2563EB);
    public static final Color BLUE_DK = new Color(0x1E3A8A);
    public static final Color GREEN   = new Color(0x16A34A);
    public static final Color RED     = new Color(0xDC2626);
    public static final Color BG      = new Color(0xF1F5F9);
    public static final Color WHITE   = Color.WHITE;
    public static final Color BORDER  = new Color(0xCBD5E1);
    public static final Color TEXT    = new Color(0x1E293B);
    public static final Color GRAY    = new Color(0x64748B);
    public static final Color TBLHDR  = new Color(0x3B82F6);

    public static final Font F_BIG  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font F_MED  = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font F_SM   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font F_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    public static JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(WHITE); b.setFont(F_BOLD);
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 34));
        return b;
    }

    public static JTextField field(String tip) {
        JTextField f = new JTextField();
        f.setFont(F_MED); f.setToolTipText(tip);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    public static JLabel lbl(String text) {
        JLabel l = new JLabel(text); l.setFont(F_MED); l.setForeground(TEXT); return l;
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(30); t.setFont(F_MED); t.setForeground(TEXT);
        t.setGridColor(BORDER); t.setShowVerticalLines(false);
        t.setSelectionBackground(new Color(0xBFDBFE));
        t.getTableHeader().setBackground(TBLHDR);
        t.getTableHeader().setForeground(WHITE);
        t.getTableHeader().setFont(F_BOLD);
        t.getTableHeader().setReorderingAllowed(false);
    }
}
