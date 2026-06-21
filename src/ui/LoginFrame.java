package ui;

import auth.SessionManager;
import dao.UserDAO;
import model.User;
import util.UIConstants;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField     emailF = new JTextField(18);
    private final JPasswordField passF  = new JPasswordField(18);
    private final UserDAO dao = new UserDAO();

    public LoginFrame() {
        setTitle("TransitX Login"); setSize(320, 260);
        setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null); setResizable(false);

        JPanel p = new JPanel(new GridLayout(5, 1, 5, 8));
        p.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("TransitX - Bus Management", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 15));
        p.add(title);
        p.add(labeled("Email:", emailF));
        p.add(labeled("Password:", passF));

        JButton login  = UIConstants.btn("Login",          UIConstants.BLUE);
        JButton signUp = UIConstants.btn("Create Account", UIConstants.GREEN);
        login.addActionListener(e  -> doLogin());
        signUp.addActionListener(e -> new RegistrationFrame());
        passF.addActionListener(e  -> doLogin());
        JPanel btns = new JPanel(new GridLayout(1, 2, 6, 0));
        btns.add(login); btns.add(signUp);
        p.add(btns);

        JLabel hint = new JLabel("Hint: sara@transit.com / sara123", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        p.add(hint);

        setContentPane(p); setVisible(true);
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.add(new JLabel(label), BorderLayout.WEST); row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void doLogin() {
        String email = emailF.getText().trim();
        if (email.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter your email."); return; }
        try {
            User u = dao.login(email, new String(passF.getPassword()));
            if (u == null) { JOptionPane.showMessageDialog(this, "Wrong email or password.", "Login Failed", JOptionPane.WARNING_MESSAGE); return; }
            SessionManager.set(u); new DashboardFrame(); dispose();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }
}
