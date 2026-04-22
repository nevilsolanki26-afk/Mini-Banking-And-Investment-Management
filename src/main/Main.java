package main;
import ui.LoginPanel;
import utils.DataManager;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DataManager dm = new DataManager();
            dm.load();
            JFrame frame = new JFrame("Mini Banking & Trading App");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 750);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new LoginPanel(frame, dm));
            frame.setVisible(true);
        });
    }
}