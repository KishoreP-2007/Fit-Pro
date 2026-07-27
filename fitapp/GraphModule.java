package fitapp;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class GraphModule extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTextField fromDateField, toDateField;
    private JTabbedPane tabs;
    private int userId;

    public GraphModule(int userId) {
        this.userId = userId;
        setTitle("🏋️‍♂️ FitPro – Progress Graphs");
        setSize(1150, 780);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ====== TOP PANEL ======
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        topPanel.setBackground(new Color(30, 30, 30));
        topPanel.setBorder(new EmptyBorder(15, 10, 15, 10));

        Font emojiFont = new Font("Segoe UI Emoji", Font.PLAIN, 14);
        Font emojiFontBold = new Font("Segoe UI Emoji", Font.BOLD, 16);

        JLabel fromLbl = new JLabel("📅 From (YYYY-MM-DD):");
        fromLbl.setForeground(Color.WHITE);
        fromLbl.setFont(emojiFont);
        topPanel.add(fromLbl);

        fromDateField = new JTextField(10);
        styleTextField(fromDateField);
        topPanel.add(fromDateField);

        JLabel toLbl = new JLabel("📅 To (YYYY-MM-DD):");
        toLbl.setForeground(Color.WHITE);
        toLbl.setFont(emojiFont);
        topPanel.add(toLbl);

        toDateField = new JTextField(10);
        styleTextField(toDateField);
        topPanel.add(toDateField);

        JButton loadBtn = new JButton("Load Graphs 📈");
        styleButton(loadBtn);
        loadBtn.setFont(emojiFontBold);
        loadBtn.addActionListener(e -> loadCharts());
        topPanel.add(loadBtn);

        add(topPanel, BorderLayout.NORTH);

        // ====== TABBED CHARTS ======
        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI emoji", Font.BOLD, 14));
        tabs.setBackground(new Color(240, 240, 240));
        tabs.setForeground(new Color(50, 50, 50));
        add(tabs, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ====== STYLE HELPERS ======
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI emoji", Font.PLAIN, 14));
        field.setBackground(new Color(50, 50, 50));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 200, 100), 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    private void styleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI emoji", Font.BOLD, 14));
        btn.setBackground(new Color(0, 153, 76));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(0, 180, 90));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(0, 153, 76));
            }
        });
    }

    // ====== CHART LOADING ======
    private void loadCharts() {
        String fromDateStr = fromDateField.getText().trim();
        String toDateStr = toDateField.getText().trim();

        // --- DATE VALIDATION LOGIC START ---

        // 1. Check for empty fields
        if (fromDateStr.isEmpty() || toDateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter both a 'From' and 'To' date.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date fromDate, toDate;

        // 2. Validate date format and parse
        try {
            fromDate = Date.valueOf(fromDateStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Invalid 'From' date format. Please use YYYY-MM-DD.", "Invalid Format", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            toDate = Date.valueOf(toDateStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "⚠️ Invalid 'To' date format. Please use YYYY-MM-DD.", "Invalid Format", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 3. Validate date range
        if (fromDate.after(toDate)) {
            JOptionPane.showMessageDialog(this, "⚠️ 'From' date cannot be after 'To' date.", "Invalid Range", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // --- DATE VALIDATION LOGIC END ---

        tabs.removeAll();

        DefaultCategoryDataset bmiDataset = new DefaultCategoryDataset();
        DefaultCategoryDataset weightDataset = new DefaultCategoryDataset();
        DefaultCategoryDataset proteinDataset = new DefaultCategoryDataset();
        DefaultCategoryDataset netCalorieDataset = new DefaultCategoryDataset();

        String sql = "SELECT d.date, b.bmi, d.weight_kg, d.protein_total_g, d.net_calorie " +
                     "FROM daily_data d " +
                     "LEFT JOIN bmi_history b ON d.user_id=b.user_id AND d.date=b.recorded_at " +
                     "WHERE d.user_id=? AND d.date BETWEEN ? AND ? " +
                     "ORDER BY d.date";

        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setDate(2, fromDate); // Use validated date object
            ps.setDate(3, toDate);   // Use validated date object
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String dateLabel = rs.getDate("date").toString();
                double bmi = rs.getDouble("bmi");
                double weight = rs.getDouble("weight_kg");
                double protein = rs.getDouble("protein_total_g");
                double net = rs.getDouble("net_calorie");

                if (bmi > 0) bmiDataset.addValue(bmi, " 📊 BMI", dateLabel);
                weightDataset.addValue(weight, "⚖️ Weight (kg)", dateLabel);
                proteinDataset.addValue(protein, "🍗 Protein (g)", dateLabel);
                netCalorieDataset.addValue(net, "🔥 Net Calorie", dateLabel);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create charts
        JFreeChart bmiChart = ChartFactory.createLineChart("📊 BMI Progress", "Date", "BMI", bmiDataset);
        JFreeChart weightChart = ChartFactory.createLineChart("⚖️ Weight Progress", "Date", "Weight (kg)", weightDataset);
        JFreeChart proteinChart = ChartFactory.createLineChart("🍗 Protein Intake Progress", "Date", "Protein (g)", proteinDataset);
        JFreeChart netCalorieChart = ChartFactory.createLineChart("🔥 Net Calorie Progress", "Date", "Net Calorie", netCalorieDataset);

        // Set emoji-supporting fonts for chart titles
        Font chartTitleFont = new Font("Segoe UI Emoji", Font.BOLD, 18);
        bmiChart.getTitle().setFont(chartTitleFont);
        weightChart.getTitle().setFont(chartTitleFont);
        proteinChart.getTitle().setFont(chartTitleFont);
        netCalorieChart.getTitle().setFont(chartTitleFont);

        // Add zoomable charts with styled borders/backgrounds
        tabs.add("📊 BMI", createStyledPanel(bmiChart));
        tabs.add("⚖️ Weight", createStyledPanel(weightChart));
        tabs.add("🍗 Protein", createStyledPanel(proteinChart));
        tabs.add("🔥 Calories", createStyledPanel(netCalorieChart));
    }

    private ChartPanel createStyledPanel(JFreeChart chart) {
        // Chart background
        chart.setBackgroundPaint(new Color(245, 245, 245));

        // Plot styling
        if (chart.getPlot() instanceof org.jfree.chart.plot.CategoryPlot) {
            org.jfree.chart.plot.CategoryPlot plot = (org.jfree.chart.plot.CategoryPlot) chart.getPlot();
            plot.setBackgroundPaint(Color.WHITE);             // white plot area
            plot.setOutlinePaint(new Color(180, 180, 180));   // soft gray border
            plot.setRangeGridlinePaint(new Color(200, 200, 200)); // light gray grid
            plot.setDomainGridlinePaint(new Color(200, 200, 200));
        }

        // ChartPanel styling
        ChartPanel panel = new ChartPanel(chart);
        panel.setMouseWheelEnabled(true);   // zoom with wheel
        panel.setDomainZoomable(true);      // drag zoom X
        panel.setRangeZoomable(true);       // drag zoom Y
        panel.setPreferredSize(new Dimension(1000, 600));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(150, 150, 150), 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(new Color(245, 245, 245));
        return panel;
    }
}