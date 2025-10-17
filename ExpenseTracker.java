import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ExpenseTracker extends JFrame {
    private JTextField amountField, descField;
    private JComboBox<String> categoryBox;
    private JLabel totalLabel;
    private DefaultTableModel tableModel;
    private Connection conn;

    public ExpenseTracker() {
        setTitle("Personal Expense Tracker");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top Panel - Input
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout());

        amountField = new JTextField(8);
        categoryBox = new JComboBox<>(new String[]{"Food", "Travel", "Shopping", "Other"});
        descField = new JTextField(10);
        JButton addButton = new JButton("Add");

        inputPanel.add(new JLabel("Amount:"));
        inputPanel.add(amountField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryBox);
        inputPanel.add(new JLabel("Description:"));
        inputPanel.add(descField);
        inputPanel.add(addButton);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"Description", "Category", "Amount"}, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // Bottom Panel - Total
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel = new JLabel("Total: ₹0");
        bottomPanel.add(totalLabel);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Database setup
        setupDatabase();
        loadExpenses();

        // Add button action
        addButton.addActionListener(e -> addExpense());
    }

    private void setupDatabase() {
        try {
            // SQLite DB
            conn = DriverManager.getConnection("jdbc:sqlite:expenses.db");
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS expenses (id INTEGER PRIMARY KEY AUTOINCREMENT, description TEXT, category TEXT, amount REAL)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadExpenses() {
        try {
            tableModel.setRowCount(0);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM expenses");
            double total = 0;
            while (rs.next()) {
                String desc = rs.getString("description");
                String category = rs.getString("category");
                double amount = rs.getDouble("amount");
                total += amount;
                tableModel.addRow(new Object[]{desc, category, amount});
            }
            totalLabel.setText("Total: ₹" + total);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addExpense() {
        String desc = descField.getText();
        String category = (String) categoryBox.getSelectedItem();
        String amountText = amountField.getText();

        if (desc.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);
            PreparedStatement ps = conn.prepareStatement("INSERT INTO expenses (description, category, amount) VALUES (?, ?, ?)");
            ps.setString(1, desc);
            ps.setString(2, category);
            ps.setDouble(3, amount);
            ps.executeUpdate();

            descField.setText("");
            amountField.setText("");
            loadExpenses();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid amount or database error");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExpenseTracker().setVisible(true));
    }
}
