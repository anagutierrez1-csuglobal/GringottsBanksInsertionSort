import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Stack;

/**
 * ============================================================
 *                  UPDATES — PART 1 (CSC372)
 * ------------------------------------------------------------
 * Original improvements made in CSC372:
 * - BigDecimal for precise currency arithmetic
 * - Scrollable transaction history panel
 * - Minimum balance floor added
 * - Cleaner UI structure
 * - Early foundation for future expansion
 * ============================================================
 *
 * ============================================================
 *                  UPDATES — PART 2 (CSC400 — Module 4)
 * ------------------------------------------------------------
 * ADT Stack Integration:
 * - ADDED: Transaction class to represent each action
 * - ADDED: Stack<Transaction> undoStack for LIFO undo behavior
 * - ADDED: Unified transaction creation for stack consistency
 * - EXPLANATION:
 *     Stack chosen because undo operations require LIFO behavior.
 *     The most recent transaction is always the one undone first.
 * ============================================================
 *
 * ============================================================
 *                  UPDATES — PART 3 (CSC400 — Module 6)
 * ------------------------------------------------------------
 * Sorting Algorithm Integration (Insertion Sort):
 * - ADDED: ArrayList<Transaction> transactionList for sortable history
 * - ADDED: insertionSort() method (ascending by amount)
 * - ADDED: "Sort Spending" button to GUI
 * - ADDED: Sorted spending section appended to history log
 * - ADDED: Preloaded magical transactions for demonstration
 *
 * Unified Workflow Redesign:
 * - ADDED: Radio buttons for Deposit/Withdrawal
 * - ADDED: One “Process Transaction” button
 * - ADDED: Dynamic visibility for merchant/source fields
 * - ADDED: GridBagLayout for clean, professional form alignment
 * - ADDED: Medium spacing for readability
 * - ADDED: Auto-sized GUI for immediate usability
 *
 * EXPLANATION:
 *     Insertion sort chosen because dataset is small, nearly sorted,
 *     and user-specific (Harry Potter only). GridBagLayout chosen
 *     for professional form alignment and clean UI structure.
 * ============================================================
 */

/**
 * Transaction class used for:
 * - ADT Stack (Module 4)
 * - Sorting (Module 6)
 * - History logging
 */
class Transaction {
    String type;
    BigDecimal amount;
    String merchant;
    LocalDateTime timestamp;

    Transaction(String type, BigDecimal amount, String merchant) {
        this.type = type;
        this.amount = amount;
        this.merchant = merchant;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return type + " " + amount + " Galleons at " + merchant + " (" + timestamp + ")";
    }
}

public class GringottsBankInsertionSort extends JFrame implements ActionListener {

    // ============================================================
    // Core Account Configuration
    // ============================================================
    private static final String ACCOUNT_HOLDER = "Harry Potter";
    private static final BigDecimal STARTING_BALANCE = new BigDecimal("1000.00");

    private BigDecimal balance;

    // ============================================================
    // Input Fields
    // ============================================================
    private JTextField amountField;
    private JTextField merchantField;
    private JComboBox<String> depositSourceDropdown;

    // ============================================================
    // Radio Buttons (Unified Workflow)
    // ============================================================
    private JRadioButton depositRadio;
    private JRadioButton withdrawRadio;

    // ============================================================
    // Buttons
    // ============================================================
    private JButton processButton;
    private JButton sortButton;
    private JButton exitButton;

    // ============================================================
    // History Area
    // ============================================================
    private JTextArea historyArea;

    // ============================================================
    // ADT Stack + Sorting List
    // ============================================================
    private Stack<Transaction> undoStack = new Stack<>();
    private ArrayList<Transaction> transactionList = new ArrayList<>();

    /**
     * Constructor initializes balance, builds UI, and preloads sample transactions.
     */
    public GringottsBankInsertionSort() {
        balance = STARTING_BALANCE;
        initializeUI();
        preloadSampleTransactions();
    }

    /**
     * ============================================================
     * UI Initialization (GridBagLayout + Unified Workflow)
     * ============================================================
     */
    private void initializeUI() {

        setTitle("Gringotts Wizarding Bank");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(80, 0, 0));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("Gringotts Wizarding Bank", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titleLabel.setForeground(new Color(218, 165, 32));

        // ============================================================
        // FORM PANEL (GridBagLayout)
        // ============================================================
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(80, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Medium spacing
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // ============================================================
        // Amount Label + Field
        // ============================================================
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel amountLabel = new JLabel("Amount (Galleons):");
        amountLabel.setForeground(new Color(255, 248, 210));
        formPanel.add(amountLabel, gbc);

        gbc.gridy = 1;
        amountField = new JTextField(15);
        formPanel.add(amountField, gbc);

        // ============================================================
        // Transaction Type Label + Radio Buttons
        // ============================================================
        gbc.gridy = 2;
        JLabel typeLabel = new JLabel("Transaction Type:");
        typeLabel.setForeground(new Color(255, 248, 210));
        formPanel.add(typeLabel, gbc);

        gbc.gridy = 3;
        JPanel radioPanel = new JPanel();
        radioPanel.setBackground(new Color(80, 0, 0));

        depositRadio = new JRadioButton("Deposit");
        withdrawRadio = new JRadioButton("Withdrawal");

        depositRadio.setBackground(new Color(80, 0, 0));
        withdrawRadio.setBackground(new Color(80, 0, 0));
        depositRadio.setForeground(new Color(255, 248, 210));
        withdrawRadio.setForeground(new Color(255, 248, 210));

        ButtonGroup group = new ButtonGroup();
        group.add(depositRadio);
        group.add(withdrawRadio);

        radioPanel.add(depositRadio);
        radioPanel.add(withdrawRadio);

        formPanel.add(radioPanel, gbc);

        // ============================================================
        // Deposit Source Label + Dropdown
        // ============================================================
        gbc.gridy = 4;
        JLabel depositSourceLabel = new JLabel("Deposit Source:");
        depositSourceLabel.setForeground(new Color(255, 248, 210));
        formPanel.add(depositSourceLabel, gbc);

        gbc.gridy = 5;
        depositSourceDropdown = new JComboBox<>(new String[]{
                "Gringotts Vault Deposit",
                "Vault Transfer",
                "Gold Deposit in Person",
                "Ministry Wages"
        });
        formPanel.add(depositSourceDropdown, gbc);

        // ============================================================
        // Merchant Label + Field
        // ============================================================
        gbc.gridy = 6;
        JLabel merchantLabel = new JLabel("Merchant:");
        merchantLabel.setForeground(new Color(255, 248, 210));
        formPanel.add(merchantLabel, gbc);

        gbc.gridy = 7;
        merchantField = new JTextField(15);
        formPanel.add(merchantField, gbc);

        // ============================================================
        // Dynamic Visibility Logic
        // ============================================================
        depositSourceLabel.setVisible(false);
        depositSourceDropdown.setVisible(false);
        merchantLabel.setVisible(false);
        merchantField.setVisible(false);

        depositRadio.addActionListener(e -> {
            depositSourceLabel.setVisible(true);
            depositSourceDropdown.setVisible(true);
            merchantLabel.setVisible(false);
            merchantField.setVisible(false);
        });

        withdrawRadio.addActionListener(e -> {
            depositSourceLabel.setVisible(false);
            depositSourceDropdown.setVisible(false);
            merchantLabel.setVisible(true);
            merchantField.setVisible(true);
        });

        // ============================================================
        // BUTTON PANEL
        // ============================================================
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        buttonPanel.setBackground(new Color(80, 0, 0));

        processButton = new JButton("Process Transaction");
        sortButton = new JButton("Sort Spending");
        exitButton = new JButton("Exit Vault");

        processButton.addActionListener(this);
        sortButton.addActionListener(e -> sortTransactions());
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(processButton);
        buttonPanel.add(sortButton);
        buttonPanel.add(exitButton);

        // ============================================================
        // HISTORY PANEL
        // ============================================================
        historyArea = new JTextArea(15, 30);
        historyArea.setEditable(false);
        historyArea.setBackground(new Color(50, 0, 0));
        historyArea.setForeground(new Color(255, 248, 210));

        JScrollPane scrollPane = new JScrollPane(historyArea);

        // ============================================================
        // ASSEMBLE MAIN PANEL
        // ============================================================
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(scrollPane, BorderLayout.EAST);

        add(mainPanel);

        // ============================================================
        // Auto-Sizing Logic
        // ============================================================
        pack(); // Size to fit content
        setSize(650, 600); // Comfortable default size
        setMinimumSize(new Dimension(650, 600)); // Prevent shrinking

        log("Welcome to Gringotts, " + ACCOUNT_HOLDER + ". Starting balance: " + balance);
        setVisible(true);
    }

    /**
     * Preloads sample transactions for demonstration and sorting.
     */
    private void preloadSampleTransactions() {
        addTransaction("Deposit", new BigDecimal("100.00"), "Gringotts Vault Deposit");
        addTransaction("Withdrawal", new BigDecimal("45.00"), "Quality Quidditch Supplies");
        addTransaction("Withdrawal", new BigDecimal("12.50"), "Flourish and Blotts");
        addTransaction("Withdrawal", new BigDecimal("30.00"), "Weasleys' Wizard Wheezes");
        addTransaction("Deposit", new BigDecimal("200.00"), "Ministry Wages");
    }

    /**
     * Adds a transaction to:
     * - transactionList (sorting)
     * - undoStack (ADT stack)
     * - history log
     */
    private void addTransaction(String type, BigDecimal amount, String merchant) {
        Transaction t = new Transaction(type, amount, merchant);
        transactionList.add(t);
        undoStack.push(t);
        log(t.toString());
    }

    /**
     * Unified workflow: one button handles both deposit and withdrawal.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        processTransaction();
    }

    /**
     * Processes deposit or withdrawal based on radio selection.
     */
    private void processTransaction() {
        BigDecimal amount;

        try {
            amount = new BigDecimal(amountField.getText().trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (Exception ex) {
            log("ERROR: Invalid amount.");
            return;
        }

        String type = depositRadio.isSelected() ? "Deposit" : "Withdrawal";
        String merchant;

        if (type.equals("Deposit")) {
            merchant = (String) depositSourceDropdown.getSelectedItem();
            balance = balance.add(amount);
        } else {
            merchant = merchantField.getText().trim();
            if (merchant.isEmpty()) merchant = "Unknown Merchant";

            if (amount.compareTo(balance) > 0) {
                log("ERROR: Insufficient Galleons.");
                return;
            }

            balance = balance.subtract(amount);
        }

        addTransaction(type, amount, merchant);
        amountField.setText("");
        merchantField.setText("");
    }

    /**
     * Sorts transactions using insertion sort (Module 6).
     */
    private void sortTransactions() {
        insertionSort(transactionList);
        log("\nSorted Spending (Ascending):");
        for (Transaction t : transactionList) log(t.toString());
    }

    /**
     * Insertion sort implementation for sorting by amount.
     */
    private void insertionSort(ArrayList<Transaction> list) {
        for (int i = 1; i < list.size(); i++) {
            Transaction key = list.get(i);
            int j = i - 1;

            while (j >= 0 && list.get(j).amount.compareTo(key.amount) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    /**
     * Appends a message to the history log.
     */
    private void log(String msg) {
        historyArea.append(msg + "\n");
    }

    /**
     * Entry point.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GringottsBankInsertionSort::new);
    }
}
