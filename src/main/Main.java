package main;

import database.DatabaseInitializer;
import ui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DatabaseInitializer.init();
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
