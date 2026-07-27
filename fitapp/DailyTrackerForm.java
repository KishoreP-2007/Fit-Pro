package fitapp;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyTrackerForm extends JFrame {
    private static final long serialVersionUID = 1L;
    private int userId;
    private JTextField weightField;
    private JComboBox<String> mealCombo;
    private JComboBox<FoodItem> foodCombo;
    private JSpinner qtySpinner;
    private DefaultListModel<String> foodListModel;
    private JList<String> foodList;
    private JComboBox<WorkoutItem> workoutCombo;
    private JSpinner minutesSpinner;
    private DefaultListModel<String> workoutListModel;
    private JList<String> workoutList;

    private final List<FoodEntry> addedFoods = new ArrayList<>();
    private final List<WorkoutEntry> addedWorkouts = new ArrayList<>();

    public DailyTrackerForm(int userId) {
        this.userId = userId;

        // ===== Frame setup =====
        setTitle("🍎 FitPro - Daily Tracker");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full screen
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
        background.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ===== TOP: Weight Input =====
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        topPanel.setOpaque(false);
        JLabel weightLbl = new JLabel("⚖️ Today's Weight (kg):");
        styleLabel(weightLbl);
        weightField = new JTextField(10);
        styleTextField(weightField);
        topPanel.add(weightLbl);
        topPanel.add(weightField);
        background.add(topPanel, BorderLayout.NORTH);

        // ===== CENTER: Food + Workout =====
        JPanel center = new JPanel(new GridLayout(2, 2, 20, 20));
        center.setOpaque(false);

        // --- Food Panel ---
        JPanel foodPanel = createSectionPanel("🥗 Food Tracker");

        JPanel foodInputGrid = new JPanel(new GridLayout(0, 2, 15, 15));
        foodInputGrid.setOpaque(false);

        mealCombo = new JComboBox<>(new String[]{"Breakfast", "Lunch", "Dinner"});
        styleCombo(mealCombo);

        foodCombo = new JComboBox<>();
        styleCombo(foodCombo);
        loadFoods();

        qtySpinner = new JSpinner(new SpinnerNumberModel(100, 100, 5000, 100));
        styleSpinner(qtySpinner);

        foodInputGrid.add(makeLabel("🍴 Meal:"));     foodInputGrid.add(mealCombo);
        foodInputGrid.add(makeLabel("🍛 Food:"));     foodInputGrid.add(foodCombo);
        foodInputGrid.add(makeLabel("⚖️ Qty (g):"));  foodInputGrid.add(qtySpinner);

        JButton addFoodBtn = styledButton("➕ Add Food", new Color(0, 153, 76));
        addFoodBtn.addActionListener(e -> addFoodAction());

        JButton removeFoodBtn = styledButton("❌ Remove Food", new Color(204, 51, 0));
        removeFoodBtn.addActionListener(e -> removeFoodAction());
        
        foodInputGrid.add(addFoodBtn);
        foodInputGrid.add(removeFoodBtn);

        foodPanel.add(foodInputGrid, BorderLayout.CENTER);

        foodListModel = new DefaultListModel<>();
        foodList = new JList<>(foodListModel);
        foodList.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        // --- Workout Panel ---
        JPanel workoutPanel = createSectionPanel("🏋️ Workouts");
        
        JPanel workoutInputGrid = new JPanel(new GridLayout(0, 2, 15, 15));
        workoutInputGrid.setOpaque(false);

        workoutCombo = new JComboBox<>();
        styleCombo(workoutCombo);
        loadWorkouts();

        minutesSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 300, 1));
        styleSpinner(minutesSpinner);

        workoutInputGrid.add(makeLabel("🏃 Workout:"));   workoutInputGrid.add(workoutCombo);
        workoutInputGrid.add(makeLabel("⏱️ Minutes:")); workoutInputGrid.add(minutesSpinner);

        JButton addWorkoutBtn = styledButton("➕ Add Workout", new Color(0, 102, 204));
        addWorkoutBtn.addActionListener(e -> addWorkoutAction());

        JButton removeWorkoutBtn = styledButton("❌ Remove Workout", new Color(204, 51, 0));
        removeWorkoutBtn.addActionListener(e -> removeWorkoutAction());
        
        workoutInputGrid.add(addWorkoutBtn);
        workoutInputGrid.add(removeWorkoutBtn);

        workoutPanel.add(workoutInputGrid, BorderLayout.CENTER);

        workoutListModel = new DefaultListModel<>();
        workoutList = new JList<>(workoutListModel);
        workoutList.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        center.add(foodPanel);
        center.add(workoutPanel);
        center.add(new JScrollPane(foodList));
        center.add(new JScrollPane(workoutList));
        background.add(center, BorderLayout.CENTER);

        // ===== BOTTOM: Save Button =====
        JButton saveBtn = styledButton("💾 Save Today's Data", new Color(0, 153, 76));
        saveBtn.addActionListener(e -> saveDailyData());
        background.add(saveBtn, BorderLayout.SOUTH);

        setContentPane(background);
        setLocationRelativeTo(null);
    }

    // ===== Utility styling =====
    private void styleLabel(JLabel lbl) {
        lbl.setFont(new Font("Segoe UI Emoji", Font.BOLD, 26));
        lbl.setForeground(Color.WHITE);
    }
    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        styleLabel(lbl);
        return lbl;
    }
    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 26));
        tf.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 24));
    }
    private void styleSpinner(JSpinner sp) {
        sp.setFont(new Font("Segoe UI", Font.PLAIN, 24));
    }
    private JButton styledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 26));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        return btn;
    }
    
    private JPanel createSectionPanel(String title) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setOpaque(false);
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        lbl.setForeground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    // ==== Helper classes for data ====
    private static class FoodItem {
        private int foodId; String name; double protein; double calories;
        FoodItem(int foodId, String name, double protein, double calories) { this.foodId = foodId; this.name = name; this.protein = protein; this.calories = calories; }
        public String toString() { return name; }
    }
    private static class WorkoutItem {
        private int workoutId; String name; double caloriesPerMin;
        WorkoutItem(int workoutId, String name, double cpm) { this.workoutId = workoutId; this.name = name; this.caloriesPerMin = cpm; }
        public String toString() { return name; }
    }
    private static class FoodEntry { FoodItem item; int qty; private String meal;
        public void setMeal(String meal) { this.meal = meal; }
    }
    private static class WorkoutEntry { WorkoutItem item; int minutes; }

    // ==== Load from DB ====
    private void loadFoods() {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT food_id,name,protein_per_100g,calories_per_100g FROM food_items")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                foodCombo.addItem(new FoodItem(rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getDouble(4)));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
    private void loadWorkouts() {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT workout_id,name,calories_per_min FROM workouts")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                workoutCombo.addItem(new WorkoutItem(rs.getInt(1), rs.getString(2), rs.getDouble(3)));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ==== Actions ====
    private void addFoodAction() {
        FoodItem fi = (FoodItem) foodCombo.getSelectedItem();
        int qty = (Integer) qtySpinner.getValue();
        String meal = (String) mealCombo.getSelectedItem();
        if (fi != null) {
            FoodEntry fe = new FoodEntry();
            fe.item = fi; fe.qty = qty; fe.setMeal(meal);
            addedFoods.add(fe);
            foodListModel.addElement(meal + ": " + fi.name + " - " + qty + "g");
        }
    }
    private void removeFoodAction() {
        int selectedIndex = foodList.getSelectedIndex();
        if (selectedIndex >= 0) {
            addedFoods.remove(selectedIndex);
            foodListModel.remove(selectedIndex);
        }
    }
    private void addWorkoutAction() {
        WorkoutItem wi = (WorkoutItem) workoutCombo.getSelectedItem();
        int mins = (Integer) minutesSpinner.getValue();
        if (wi != null) {
            WorkoutEntry we = new WorkoutEntry();
            we.item = wi; we.minutes = mins;
            addedWorkouts.add(we);
            workoutListModel.addElement(wi.name + " - " + mins + " min");
        }
    }
    private void removeWorkoutAction() {
        int selectedIndex = workoutList.getSelectedIndex();
        if (selectedIndex >= 0) {
            addedWorkouts.remove(selectedIndex);
            workoutListModel.remove(selectedIndex);
        }
    }

    private void saveDailyData() {
        double weight;
        String weightText = weightField.getText().trim();

        // --- VALIDATION LOGIC START ---
        if (weightText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter today's weight.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            weight = Double.parseDouble(weightText);
            if (weight <= 0) {
                JOptionPane.showMessageDialog(this, "⚠️ Weight must be a positive number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Weight must be a valid number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // --- VALIDATION LOGIC END ---

        LocalDate today = LocalDate.now();
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);

            // Calculate totals from added foods and workouts
            double totalProtein = 0;
            double totalCaloriesGained = 0;
            for (FoodEntry fe : addedFoods) {
                double scale = fe.qty / 100.0;
                totalProtein += fe.item.protein * scale;
                totalCaloriesGained += fe.item.calories * scale;
            }

            double totalCaloriesBurned = 0;
            for (WorkoutEntry we : addedWorkouts) {
                totalCaloriesBurned += we.item.caloriesPerMin * we.minutes;
            }

            double netCal = totalCaloriesGained - totalCaloriesBurned;

            String upsert = "INSERT INTO daily_data (user_id,date,weight_kg,protein_total_g,calories_gained,calories_burned,net_calorie) "
                          + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                          + "ON DUPLICATE KEY UPDATE weight_kg=VALUES(weight_kg), protein_total_g=VALUES(protein_total_g), calories_gained=VALUES(calories_gained), calories_burned=VALUES(calories_burned), net_calorie=VALUES(net_calorie)";
            
            try (PreparedStatement pUp = c.prepareStatement(upsert)) {
                pUp.setInt(1, userId);
                pUp.setDate(2, java.sql.Date.valueOf(today));
                pUp.setDouble(3, weight);
                pUp.setDouble(4, totalProtein);
                pUp.setDouble(5, totalCaloriesGained);
                pUp.setDouble(6, totalCaloriesBurned);
                pUp.setDouble(7, netCal);
                pUp.executeUpdate();
            }

            c.commit();
            JOptionPane.showMessageDialog(this, "✅ Saved!\nWeight: " + String.format("%.2f", weight) + " kg\nProtein: " + String.format("%.2f", totalProtein) + " g\nNet Calorie: " + String.format("%.2f", netCal));

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}