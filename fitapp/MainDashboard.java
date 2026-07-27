package fitapp;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {
    private static final long serialVersionUID = 1L;

    public MainDashboard(int userId) {
        setTitle("FitPro 🏋️ - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🔹 Force Swing to use an Emoji-supported font
        UIManager.put("Label.font", new Font("Segoe UI Emoji", Font.PLAIN, 26));
        UIManager.put("Button.font", new Font("Segoe UI Emoji", Font.BOLD, 28));

        // Open in maximized full screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Main panel with dark gradient background
        JPanel background = new JPanel() {
            private static final long serialVersionUID = 1L;

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(10, 25, 47), // Dark Blue
                        getWidth(), getHeight(), new Color(0, 128, 128)); // Teal
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        background.setLayout(new BorderLayout(30, 30));
        background.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // ===== Header =====
        JLabel header = new JLabel("🏋️‍♂️ FitPro Dashboard", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32));
        header.setForeground(Color.CYAN);
        background.add(header, BorderLayout.NORTH);

        // ===== Center buttons =====
        JPanel centerPanel = new JPanel(new GridLayout(4, 1, 25, 25));
        centerPanel.setOpaque(false);

        JButton bmiBtn = createButton("📏 BMI Tracker", new Color(0, 200, 150));
        bmiBtn.addActionListener(e -> new BMIModule(userId).setVisible(true));
        centerPanel.add(bmiBtn);

        JButton dailyBtn = createButton("🍎 Daily Tracker", new Color(0, 200, 150));
        dailyBtn.addActionListener(e -> new DailyTrackerForm(userId).setVisible(true));
        centerPanel.add(dailyBtn);

        JButton graphBtn = createButton("📊 Progress Graph", new Color(0, 200, 150));
        graphBtn.addActionListener(e -> new GraphModule(userId).setVisible(true));
        centerPanel.add(graphBtn);

        JButton logout = createButton("🚪 Logout", new Color(0, 200, 150));
        logout.addActionListener(e -> {
            new LoginRegisterFrame().setVisible(true);
            dispose();
        });
        centerPanel.add(logout);

        background.add(centerPanel, BorderLayout.CENTER);

        setContentPane(background);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28)); // ✅ Emoji font
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        return btn;
    }
}
