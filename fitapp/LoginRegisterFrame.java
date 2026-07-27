package fitapp;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;

public class LoginRegisterFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final UserDAO dao = new UserDAO();

    // Login fields
    private JTextField loginUser;
    private JPasswordField loginPass;

    // Register fields
    private JTextField regName, regUsername, regAge, regHeight, regWeight;
    private JPasswordField regPassword;
    private JComboBox<String> regGender;

    public LoginRegisterFrame() {
        setTitle("🏋️ FitPro — Login & Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Open in maximized full screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Dark gradient background
        JPanel background = new JPanel() {
            private static final long serialVersionUID = 1L;
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(10, 25, 47),  // Dark Blue
                        getWidth(), getHeight(), new Color(0, 128, 128)); // Teal
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        background.setLayout(new GridLayout(1, 2, 40, 0));
        background.setBorder(new EmptyBorder(40, 40, 40, 40));

        background.add(buildLoginCard());
        background.add(buildRegisterCard());

        setContentPane(background);
        setVisible(true);
    }

    // ===== LOGIN CARD =====
    private JPanel buildLoginCard() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBackground(new Color(20, 20, 20, 200));
        p.setBorder(new CompoundBorder(
                new LineBorder(new Color(0, 255, 200), 2, true),
                new EmptyBorder(30, 30, 30, 30)));

        JLabel title = new JLabel("LOGIN", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32)); // ✅ emoji font
        title.setForeground(Color.CYAN);

        GridBagConstraints gc = gbc();
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        p.add(title, gc);

        loginUser = new JTextField(18);
        loginPass = new JPasswordField(18);

        gc.gridwidth = 1;
        int r = 1;
        addRow(p, gc, r++, label("👤 Username:"), styledField(loginUser));
        addRow(p, gc, r++, label("🔑 Password:"), styledField(loginPass));

        JButton btnLogin = styledButton("Login 🚀", new Color(0, 200, 150));
        btnLogin.addActionListener(e -> doLogin());

        gc.gridx = 1; gc.gridy = r; gc.anchor = GridBagConstraints.LINE_START;
        p.add(btnLogin, gc);

        return p;
    }

    private void doLogin() {
        try {
            String u = loginUser.getText().trim();
            String p = new String(loginPass.getPassword());
            Integer userId = dao.login(u, p);
            if (userId != null) {
                JOptionPane.showMessageDialog(this, "✅ Login successful!");
                new MainDashboard(userId).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid username or password");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "⚠️ Error: " + ex.getMessage());
        }
    }

    // ===== REGISTER CARD =====
    private JPanel buildRegisterCard() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBackground(new Color(20, 20, 20, 200));
        p.setBorder(new CompoundBorder(
                new LineBorder(new Color(0, 180, 255), 2, true),
                new EmptyBorder(30, 30, 30, 30)));

        JLabel title = new JLabel("REGISTER", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 32)); // ✅ emoji font
        title.setForeground(new Color(0, 180, 255));

        GridBagConstraints gc = gbc();
        gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.CENTER;
        p.add(title, gc);

        regName = new JTextField(18);
        regGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        regAge = new JTextField(18);
        regUsername = new JTextField(18);
        regPassword = new JPasswordField(18);
        regHeight = new JTextField(18);
        regWeight = new JTextField(18);

        gc.gridwidth = 1;
        int r = 1;
        addRow(p, gc, r++, label("📛 Full Name:"), styledField(regName));
        addRow(p, gc, r++, label("⚧ Gender:"), styledCombo(regGender));
        addRow(p, gc, r++, label("🎂 Age:"), styledField(regAge));
        addRow(p, gc, r++, label("👤 Username:"), styledField(regUsername));
        addRow(p, gc, r++, label("🔑 Password:"), styledField(regPassword));
        addRow(p, gc, r++, label("📏 Height (cm):"), styledField(regHeight));
        addRow(p, gc, r++, label("⚖️ Weight (kg):"), styledField(regWeight));

        JButton btnReg = styledButton("Create Account 📝", new Color(0, 150, 255));
        btnReg.addActionListener(e -> doRegister());

        gc.gridx = 1; gc.gridy = r; gc.anchor = GridBagConstraints.LINE_START;
        p.add(btnReg, gc);

        return p;
    }

    private void doRegister() {
        // First, check if any required fields are empty
        if (regName.getText().trim().isEmpty() ||
                regUsername.getText().trim().isEmpty() ||
                regPassword.getPassword().length == 0 ||
                regAge.getText().trim().isEmpty() ||
                regHeight.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all required fields.");
            return;
        }

        // --- VALIDATION LOGIC START ---
        int age;
        double height;
        double weight = 0.0; // Default weight if the field is left empty

        // Validate Age
        try {
            age = Integer.parseInt(regAge.getText().trim());
            if (age <= 0) {
                JOptionPane.showMessageDialog(this, "⚠️ Age must be a positive number.");
                return; // Stop the process
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Age must be a number.");
            return; // Stop the process
        }

        // Validate Height
        try {
            height = Double.parseDouble(regHeight.getText().trim());
            if (height <= 0) {
                JOptionPane.showMessageDialog(this, "⚠️ Height must be a positive number.");
                return; // Stop the process
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Height must be a number.");
            return; // Stop the process
        }

        // Validate Weight (only if the field is not empty)
        String weightText = regWeight.getText().trim();
        if (!weightText.isEmpty()) {
            try {
                weight = Double.parseDouble(weightText);
                if (weight <= 0) {
                    JOptionPane.showMessageDialog(this, "⚠️ Weight must be a positive number.");
                    return; // Stop the process
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "⚠️ Weight must be a number.");
                return; // Stop the process
            }
        }
        // --- VALIDATION LOGIC END ---

        // If all validation passes, proceed with registration
        try {
            boolean ok = dao.registerUser(
                    regName.getText().trim(),
                    (String) regGender.getSelectedItem(),
                    age, // Use the validated age
                    regUsername.getText().trim(),
                    new String(regPassword.getPassword()),
                    height, // Use the validated height
                    weight  // Use the validated weight
            );

            if (!ok) {
                JOptionPane.showMessageDialog(this, "⚠️ Username already exists. Try another.");
                return;
            }

            JOptionPane.showMessageDialog(this, "🎉 Registered successfully!");

            // Automatically log in the new user
            Integer userId = dao.login(regUsername.getText().trim(), new String(regPassword.getPassword()));
            if (userId != null) {
                new MainDashboard(userId).setVisible(true);
                dispose();
            } else {
                // Pre-fill the login form if auto-login fails for some reason
                loginUser.setText(regUsername.getText().trim());
                loginPass.setText(new String(regPassword.getPassword()));
            }

        } catch (Exception ex) {
            // This will catch other errors, like database issues
            JOptionPane.showMessageDialog(this, "⚠️ Error during registration: " + ex.getMessage());
        }
    }

    // ===== Helpers =====
    private static GridBagConstraints gbc() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(15, 15, 15, 15);
        gc.anchor = GridBagConstraints.LINE_END;
        return gc;
    }

    private static void addRow(JPanel p, GridBagConstraints gc, int row, JComponent left, JComponent right) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        p.add(left, gc);
        gc.gridx = 1; gc.gridy = row; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
        p.add(right, gc);
    }

    private JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26)); // ✅ emoji font
        return lbl;
    }

    private JComponent styledField(JComponent field) {
        field.setBackground(new Color(40, 40, 40));
        field.setForeground(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 26));
        field.setPreferredSize(new Dimension(300, 40));

        if (field instanceof JTextField) {
            JTextField textField = (JTextField) field;
            textField.setCaretColor(Color.CYAN);
            textField.setBorder(new EmptyBorder(8, 12, 8, 12));
        } else if (field instanceof JPasswordField){
             JPasswordField passField = (JPasswordField) field;
             passField.setCaretColor(Color.CYAN);
             passField.setBorder(new EmptyBorder(8, 12, 8, 12));
        }
        return field;
    }

    private JComboBox<String> styledCombo(JComboBox<String> combo) {
        combo.setBackground(new Color(40, 40, 40));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 26));
        combo.setPreferredSize(new Dimension(300, 40));
        return combo;
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28)); // ✅ emoji font
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(15, 25, 15, 25));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginRegisterFrame().setVisible(true));
    }
}