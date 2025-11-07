import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

class Transaction implements Serializable {
    String type;
    String description;
    double amount;

    Transaction(String type, String description, double amount) {
        this.type = type;
        this.description = description;
        this.amount = amount;
    }
}

public class FinanceManager extends JFrame {
    private List<Transaction> transactions = new ArrayList<>();
    private double balance = 0.0;

    private JTextField descField, amountField;
    private JLabel balanceLabel;
    private JTextArea historyArea;
    private JPanel chartPanel;

    public FinanceManager() {
        setTitle("💼 Finance Manager for SMEs");
        setSize(650, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);

        // Header
        JLabel header = new JLabel("Finance Manager for SMEs", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setOpaque(true);
        header.setBackground(new Color(40, 70, 120));
        header.setForeground(Color.WHITE);
        add(header, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        inputPanel.add(new JLabel("Description:"));
        descField = new JTextField();
        inputPanel.add(descField);

        inputPanel.add(new JLabel("Amount (₹):"));
        amountField = new JTextField();
        inputPanel.add(amountField);

        JButton addIncomeBtn = new JButton("➕ Add Income");
        JButton addExpenseBtn = new JButton("➖ Add Expense");
        inputPanel.add(addIncomeBtn);
        inputPanel.add(addExpenseBtn);

        add(inputPanel, BorderLayout.WEST);

        // History Panel
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Transaction History"));
        add(scroll, BorderLayout.CENTER);

        // Balance Panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        balanceLabel = new JLabel("Balance: ₹0.00", SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        balanceLabel.setOpaque(true);
        balanceLabel.setBackground(new Color(230, 230, 250));
        bottomPanel.add(balanceLabel, BorderLayout.CENTER);

        JButton saveBtn = new JButton("💾 Save");
        JButton loadBtn = new JButton("📂 Load");
        JPanel btnPanel = new JPanel();
        btnPanel.add(saveBtn);
        btnPanel.add(loadBtn);
        bottomPanel.add(btnPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Chart Panel (Right)
        chartPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawChart(g);
            }
        };
        chartPanel.setPreferredSize(new Dimension(200, 400));
        chartPanel.setBorder(BorderFactory.createTitledBorder("Income vs Expense"));
        add(chartPanel, BorderLayout.EAST);

        // Button actions
        addIncomeBtn.addActionListener(e -> addTransaction("Income"));
        addExpenseBtn.addActionListener(e -> addTransaction("Expense"));
        saveBtn.addActionListener(e -> saveData());
        loadBtn.addActionListener(e -> loadData());
    }

    private void addTransaction(String type) {
        String desc = descField.getText().trim();
        String amtText = amountField.getText().trim();

        if (desc.isEmpty() || amtText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both description and amount!");
            return;
        }

        try {
            double amount = Double.parseDouble(amtText);
            if (type.equals("Expense")) amount = -amount;
            transactions.add(new Transaction(type, desc, amount));

            balance += amount;
            updateUI();
            descField.setText("");
            amountField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount entered!");
        }
    }

    private void updateUI() {
        historyArea.setText("");
        for (Transaction t : transactions) {
            historyArea.append(String.format("%-10s | %-20s | ₹%.2f%n", t.type, t.description, t.amount));
        }
        balanceLabel.setText(String.format("Balance: ₹%.2f", balance));
        chartPanel.repaint();
    }

    private void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("finance_data.dat"))) {
            out.writeObject(transactions);
            JOptionPane.showMessageDialog(this, "Data saved successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + e.getMessage());
        }
    }

    private void loadData() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("finance_data.dat"))) {
            Object obj = in.readObject();
            if (obj instanceof List) {
                List<?> rawList = (List<?>) obj;
                List<Transaction> loaded = new ArrayList<>();
                for (Object o : rawList) {
                    if (o instanceof Transaction) {
                        loaded.add((Transaction) o);
                    } else {
                        throw new IOException("Invalid data in list: expected Transaction");
                    }
                }
                transactions = loaded;
                balance = transactions.stream().mapToDouble(t -> t.amount).sum();
                updateUI();
                JOptionPane.showMessageDialog(this, "Data loaded successfully!");
            } else {
                throw new IOException("Invalid data: expected List");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void drawChart(Graphics g) {
        double income = transactions.stream().filter(t -> t.amount > 0).mapToDouble(t -> t.amount).sum();
        double expense = -transactions.stream().filter(t -> t.amount < 0).mapToDouble(t -> t.amount).sum();

        int total = (int) (income + expense);
        if (total == 0) return;

        int height = getHeight() - 100;
        int incomeBar = (int) (income / total * height);
        int expenseBar = (int) (expense / total * height);

        int baseY = getHeight() - 50;

        g.setColor(new Color(0, 180, 0));
        g.fillRect(50, baseY - incomeBar, 50, incomeBar);
        g.drawString("Income", 45, baseY + 15);

        g.setColor(new Color(200, 50, 50));
        g.fillRect(150, baseY - expenseBar, 50, expenseBar);
        g.drawString("Expense", 145, baseY + 15);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FinanceManager().setVisible(true));
    }
}
