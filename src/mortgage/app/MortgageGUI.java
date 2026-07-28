package mortgage.app;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import mortgage.model.*;
import mortgage.db.UserDAO;

public class MortgageGUI extends JFrame {
    private JTextField txtProperty, txtDownPayment, txtIncome;
    private DefaultTableModel tableModel;

    public MortgageGUI() {
        setTitle("Elite Banking - Mortgage Optimizer");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(20, 20));

        // Sidebar Styling
        JPanel sidebar = new JPanel(new GridLayout(10, 1, 10, 10));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        sidebar.setBackground(new Color(245, 245, 245));

        sidebar.add(new JLabel("Property Value:"));
        txtProperty = new JTextField("2000000");
        sidebar.add(txtProperty);

        sidebar.add(new JLabel("Down Payment:"));
        txtDownPayment = new JTextField("500000");
        sidebar.add(txtDownPayment);

        sidebar.add(new JLabel("Monthly Income:"));
        txtIncome = new JTextField("15000");
        sidebar.add(txtIncome);

        JButton btnRun = new JButton("Calculate Optimized Mix");
        btnRun.setBackground(new Color(0, 102, 204));
        btnRun.setForeground(Color.WHITE);
        btnRun.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnRun.addActionListener(e -> runBankingOptimization());
        sidebar.add(btnRun);

        add(sidebar, BorderLayout.WEST);

        // Results Table
        String[] cols = {"Option", "Monthly Payment", "Total Interest", "Optimization Score"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void runBankingOptimization() {
        try {
            User user = new User(
                Double.parseDouble(txtProperty.getText()),
                Double.parseDouble(txtDownPayment.getText()),
                Double.parseDouble(txtIncome.getText()),
                "Single", 0, "Private", 5, 2000
            );

            // Step 1: Save to Bank DB
            int id = new UserDAO().saveUser(user);

            // Step 2: Run Engine
            AppController controller = new AppController();
            List<MortgageMix> results = controller.generateRecommendations(user, 100, 50);

            // Step 3: Update Table
            tableModel.setRowCount(0);
            for (int i = 0; i < results.size(); i++) {
                MortgageMix m = results.get(i);
                double costScore = m.getScore("TotalCost");
                double riskScore = m.getScore("RiskScore");
                
                tableModel.addRow(new Object[]{
                    "Plan " + (i + 1),
                    String.format("%,.0f ILS", m.getMonthlyRepayment()),
                    String.format("%,.0f ILS", costScore),
                    String.format("Risk: %.2f", riskScore)
                });
            }
            JOptionPane.showMessageDialog(this, "Profile Registered. Reference ID: " + id);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input Error: " + ex.getMessage());
        }
    }
}