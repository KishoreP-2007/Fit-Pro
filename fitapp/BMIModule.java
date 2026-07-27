package fitapp;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class BMIModule extends JFrame {
    private static final long serialVersionUID = 1L;
    private int userId;
    private JTextField heightField, weightField;
    private JLabel bmiLabel;
    private JTextArea suggestionArea;
    private UserDAO userDao = new UserDAO();

    public BMIModule(int userId) {
        this.userId = userId;

        // 🔹 Force Swing to use an Emoji-supported font
        UIManager.put("Label.font", new Font("Segoe UI Emoji", Font.PLAIN, 26));
        UIManager.put("Button.font", new Font("Segoe UI Emoji", Font.BOLD, 26));

        // Frame styling
        setTitle("🏋️‍♂️ FitPro - BMI Tracker");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // full screen
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Gradient background
        JPanel background = new JPanel() {
            private static final long serialVersionUID = 1L;
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(10, 25, 74), // Dark Blue
                        getWidth(), getHeight(), new Color(0, 255, 255) // Neon Cyan
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        background.setLayout(new BorderLayout(20, 20));
        background.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // ===== Header =====
        JLabel header = new JLabel("📊 BMI Tracker", JLabel.CENTER);
        header.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        header.setForeground(Color.WHITE);
        background.add(header, BorderLayout.NORTH);

        // ===== Input panel =====
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        inputPanel.setOpaque(false);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 200, 20, 200));

        JLabel heightLabel = new JLabel("📏 Height (cm):", JLabel.RIGHT);
        styleLabel(heightLabel);
        heightField = new JTextField(String.valueOf(userDaoGetHeightSafe()));
        styleTextField(heightField);
        inputPanel.add(heightLabel);
        inputPanel.add(heightField);

        JLabel weightLabel = new JLabel("⚖️ Weight (kg):", JLabel.RIGHT);
        styleLabel(weightLabel);
        weightField = new JTextField();
        styleTextField(weightField);
        inputPanel.add(weightLabel);
        inputPanel.add(weightField);

        inputPanel.add(new JLabel()); // empty cell

        JButton calcBtn = new JButton("💾 Calculate & Save");
        styleButton(calcBtn, new Color(0, 153, 153));
        calcBtn.addActionListener(e -> calculateAndSave());
        inputPanel.add(calcBtn);

        background.add(inputPanel, BorderLayout.CENTER);

        // ===== Results panel =====
        JPanel resultPanel = new JPanel(new BorderLayout(15, 15));
        resultPanel.setOpaque(false);
        resultPanel.setBorder(BorderFactory.createEmptyBorder(20, 200, 20, 200));

        JPanel bmiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bmiPanel.setOpaque(false);
        JLabel bmiText = new JLabel("📊 BMI: ");
        styleLabel(bmiText);
        bmiLabel = new JLabel("-");
        bmiLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        bmiLabel.setForeground(new Color(255, 255, 0));
        bmiPanel.add(bmiText);
        bmiPanel.add(bmiLabel);
        resultPanel.add(bmiPanel, BorderLayout.NORTH);

        JLabel suggLabel = new JLabel("💡 Suggestion:");
        styleLabel(suggLabel);
        resultPanel.add(suggLabel, BorderLayout.WEST);

        suggestionArea = new JTextArea(6, 30);
        suggestionArea.setLineWrap(true);
        suggestionArea.setWrapStyleWord(true);
        suggestionArea.setEditable(false);
        suggestionArea.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        suggestionArea.setBackground(new Color(255, 255, 255, 200));
        suggestionArea.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

        JScrollPane scrollPane = new JScrollPane(suggestionArea);
        resultPanel.add(scrollPane, BorderLayout.CENTER);

        background.add(resultPanel, BorderLayout.SOUTH);

        setContentPane(background);
        setLocationRelativeTo(null);
    }

    // ===== Utility styles =====
    private void styleLabel(JLabel label) {
        label.setFont(new Font("Segoe UI Emoji", Font.BOLD, 26));
        label.setForeground(Color.WHITE);
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 26));
        field.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private void styleButton(JButton button, Color bg) {
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 26)); // ✅ emoji font
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
    }

    private double userDaoGetHeightSafe() {
        try {
            return userDao.getHeight(userId);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void calculateAndSave() {
        double heightCm, weightKg;

        // --- VALIDATION LOGIC START ---
        
        // Validate Height
        try {
            heightCm = Double.parseDouble(heightField.getText().trim());
            if (heightCm <= 0) {
                JOptionPane.showMessageDialog(this, "⚠️ Height must be a positive number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Height must be a valid number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate Weight
        try {
            weightKg = Double.parseDouble(weightField.getText().trim());
            if (weightKg <= 0) {
                JOptionPane.showMessageDialog(this, "⚠️ Weight must be a positive number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Weight must be a valid number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // --- VALIDATION LOGIC END ---

        // If validation passes, proceed with calculations and database operations.
        try {
            double heightM = heightCm / 100.0;
            double bmi = weightKg / (heightM * heightM);
            bmi = Math.round(bmi * 100.0) / 100.0; // Round to 2 decimal places
            bmiLabel.setText(String.valueOf(bmi));

            // Save BMI & weight
            try (Connection c = DBUtil.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "INSERT INTO bmi_history (user_id, bmi, height_cm, weight_kg, recorded_at) " +
                                 "VALUES (?, ?, ?, ?, ?) " +
                                 "ON DUPLICATE KEY UPDATE bmi=VALUES(bmi), height_cm=VALUES(height_cm), weight_kg=VALUES(weight_kg)"
                 )) {
                ps.setInt(1, userId);
                ps.setDouble(2, bmi);
                ps.setDouble(3, heightCm);
                ps.setDouble(4, weightKg);
                ps.setDate(5, java.sql.Date.valueOf(LocalDate.now()));
                ps.executeUpdate();
            }

            // Update height in users table
            userDao.updateHeight(userId, heightCm);

            // Fetch suggestion from DB
            String suggestion = fetchSuggestionFromDB(bmi);
            suggestionArea.setText(suggestion);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace(); // For debugging
        }
    }

    private String fetchSuggestionFromDB(double bmi) {
        String suggestion = "No suggestion available.";
        String query = "SELECT suggestion FROM bmi_suggestions WHERE ? BETWEEN min_bmi AND max_bmi LIMIT 1";

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(query)) {
            ps.setDouble(1, bmi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    suggestion = rs.getString("suggestion");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return suggestion;
    }
}