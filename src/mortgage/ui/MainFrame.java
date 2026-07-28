package mortgage.ui;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import mortgage.app.AppController;
import mortgage.db.UserDAO;
import mortgage.model.MortgageMix;
import mortgage.model.User;


public class MainFrame extends JFrame {
    
    private JTextField txtPropValue, txtDownPayment, txtIncome;
    private JComboBox<String> cbFamilyStatus;
    private JButton btnCalculate;
    private JTextArea txtResults;

    public MainFrame() {
        setTitle("AI Mortgage Optimizer - Partner Edition");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Create the Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        inputPanel.add(new JLabel(" Property Value:"));
        txtPropValue = new JTextField("2500000");
        inputPanel.add(txtPropValue);

        inputPanel.add(new JLabel(" Down Payment:"));
        txtDownPayment = new JTextField("1000000");
        inputPanel.add(txtDownPayment);

        inputPanel.add(new JLabel(" Monthly Income:"));
        txtIncome = new JTextField("25000");
        inputPanel.add(txtIncome);

        inputPanel.add(new JLabel(" Family Status:"));
        cbFamilyStatus = new JComboBox<>(new String[]{"Single", "Married", "Married+1", "Married+2"});
        inputPanel.add(cbFamilyStatus);

        btnCalculate = new JButton("Run Optimizer & Save to DB");
        
        // Add components to Frame
        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(txtResults = new JTextArea()), BorderLayout.CENTER);
        add(btnCalculate, BorderLayout.SOUTH);

        // Link logic to button (We will fill this in next)
        setupEvents();
    }

    private void setupEvents() {
        btnCalculate.addActionListener(e -> {
            try {
                // Capture UI data
                double propVal = Double.parseDouble(txtPropValue.getText());
                double downPay = Double.parseDouble(txtDownPayment.getText());
                double income = Double.parseDouble(txtIncome.getText());
                String status = (String) cbFamilyStatus.getSelectedItem();

                // 1. Initialize User (Ensure you use 'user' consistently)
                User user = new User(propVal, downPay, income, status, 2, "High-Tech", 5, 8000.0);

                // 2. Initialize Controller
                AppController controller = new AppController();
                
                // 3. FIX: Ensure results is a List (requires import java.util.List)
                java.util.List<mortgage.model.MortgageMix> results = controller.generateRecommendations(user, 100, 50);

                txtResults.setText("--- Optimization Complete ---\n");
                
                // 4. This loop will now work because 'results' is a List
                for (mortgage.model.MortgageMix mix : results) {
                    txtResults.append("Recommendation Found - Interest Index: " + mix.getTotalInterest() + "\n");
                }

                // 5. Save to DB (Only one declaration needed)
                mortgage.db.UserDAO dao = new mortgage.db.UserDAO();
                dao.saveUser(user);
                
                JOptionPane.showMessageDialog(this, "Success! Saved and Optimized.");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
