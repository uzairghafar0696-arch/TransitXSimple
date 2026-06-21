package ui;

import auth.SessionManager;
import model.User;
import util.UIConstants;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private final User user = SessionManager.get();

    public DashboardFrame() {
        setTitle("TransitX"); setSize(950, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(UIConstants.BLUE);
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel title = new JLabel("TransitX  |  " + user.getDashboardTitle());
        title.setFont(new Font("Arial", Font.BOLD, 14)); title.setForeground(Color.WHITE);
        JButton logout = UIConstants.btn("Log Out", UIConstants.RED);
        logout.addActionListener(e -> { SessionManager.logout(); dispose(); new LoginFrame(); });
        JLabel info = new JLabel("Welcome, " + user.getName()); info.setForeground(Color.WHITE);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false); right.add(info); right.add(logout);
        top.add(title, BorderLayout.WEST); top.add(right, BorderLayout.EAST);

        JPanel center;
        String role = user.getRole();
        if      (role.equals("PASSENGER"))  center = new PassengerPanel();
        else if (role.equals("ADMIN"))      center = new AdminPanel();
        else                                center = new BusManagementPanel();

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH); add(center, BorderLayout.CENTER);
        setVisible(true);
    }
}
