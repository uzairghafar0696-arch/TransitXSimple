package ui;

import dao.UserDAO;
import util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminPanel extends JPanel {
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Name","Email","Role","Phone"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final UserDAO dao = new UserDAO();

    public AdminPanel() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel h = new JLabel("All Registered Users");
        h.setFont(new Font("Arial", Font.BOLD, 14));
        JButton ref = UIConstants.btn("Refresh", UIConstants.BLUE);
        ref.addActionListener(e -> load());
        JPanel top = new JPanel(new BorderLayout());
        top.add(h, BorderLayout.WEST); top.add(ref, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTable t = new JTable(model); UIConstants.styleTable(t);
        add(new JScrollPane(t), BorderLayout.CENTER);
        load();
    }

    private void load() {
        model.setRowCount(0);
        try { dao.getAllUsers().forEach(model::addRow); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }
}
