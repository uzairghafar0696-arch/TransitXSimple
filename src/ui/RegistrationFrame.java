package ui;

import dao.UserDAO;
import exception.ValidationException;
import util.UIConstants;

import javax.swing.*;
import java.awt.*;

public class RegistrationFrame extends JFrame {
    private final JTextField     nameF  = new JTextField(18);
    private final JTextField     emailF = new JTextField(18);
    private final JPasswordField passF  = new JPasswordField(18);
    private final JPasswordField confF  = new JPasswordField(18);
    private final JTextField     phoneF = new JTextField(18);
    private final JComboBox<String> roleC = new JComboBox<>(new String[]{"PASSENGER", "DISPATCHER"});
    private final UserDAO dao = new UserDAO();

    public RegistrationFrame() {
        setTitle("Create Account"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Create Your Account", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));

        JPanel form = new JPanel(new GridLayout(7, 2, 5, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));
        form.add(new JLabel("Full Name:"));        form.add(nameF);
        form.add(new JLabel("Email:"));            form.add(emailF);
        form.add(new JLabel("Password:"));         form.add(passF);
        form.add(new JLabel("Confirm Password:")); form.add(confF);
        form.add(new JLabel("Phone:"));            form.add(phoneF);
        form.add(new JLabel("Register As:"));      form.add(roleC);

        JButton reg  = UIConstants.btn("Sign Up",       UIConstants.GREEN);
        JButton back = UIConstants.btn("Back to Login", UIConstants.GRAY);
        reg.addActionListener(e  -> doRegister());
        back.addActionListener(e -> dispose());
        form.add(reg); form.add(back);

        JPanel root = new JPanel(new BorderLayout());
        root.add(title, BorderLayout.NORTH); root.add(form, BorderLayout.CENTER);
        setContentPane(root); pack(); setLocationRelativeTo(null); setVisible(true);
    }

    private void doRegister() {
        String pass = new String(passF.getPassword());
        if (!pass.equals(new String(confF.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            dao.register(nameF.getText(), emailF.getText(), pass, phoneF.getText(), (String) roleC.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Account created! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (ValidationException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}
