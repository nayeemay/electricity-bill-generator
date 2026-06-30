package com.electricity.gui;

import com.electricity.dao.CustomerDAO;
import com.electricity.model.ElectricityBill;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Modern Swing User Interface for the Electricity Bill Generator application.
 */
public class BillGeneratorGUI extends JFrame {

    // Color Palette
    private static final Color PRIMARY_COLOR = new Color(30, 58, 138); // Deep Blue #1E3A8A
    private static final Color SECONDARY_COLOR = Color.WHITE;
    private static final Color ACCENT_COLOR = new Color(219, 234, 254); // Light Blue #DBEAFE
    private static final Color BG_COLOR = new Color(243, 244, 246); // Neutral Light #F3F4F6
    private static final Color TEXT_DARK = new Color(31, 41, 55); // Dark Gray #1F2937
    private static final Color TEXT_MUTED = new Color(75, 85, 99); // Medium Gray #4B5563

    // Button Colors
    private static final Color COLOR_CALCULATE = PRIMARY_COLOR;
    private static final Color COLOR_SAVE = new Color(16, 185, 129); // Green
    private static final Color COLOR_VIEW = new Color(37, 99, 235); // Blue
    private static final Color COLOR_UPDATE = new Color(245, 158, 11); // Orange
    private static final Color COLOR_DELETE = new Color(239, 68, 68); // Red
    private static final Color COLOR_CLEAR = new Color(107, 114, 128); // Gray
    private static final Color COLOR_EXIT = new Color(55, 65, 81); // Dark Gray

    // DAO Layer
    private final CustomerDAO dao;

    // Components
    private JTextField txtId, txtName, txtAddress, txtPhone, txtPrevReading, txtCurrReading, txtUnits, txtBillAmount;
    private JTextArea areaReceipt;
    private JTable tableCustomers;
    private DefaultTableModel tableModel;
    private JLabel lblTime;

    public BillGeneratorGUI() {
        // Initialize DAO
        dao = new CustomerDAO();

        // Setup Frame Properties
        setTitle("Electricity Bill Generator");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG_COLOR);

        // Window closing handler to confirm exit
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                confirmExit();
            }
        });

        // Initialize Panels
        createHeaderPanel();
        createMainPanel();
        createBottomPanel();

        // Populate initial table data
        refreshTableData();
    }

    /**
     * Creates the Header Panel (large top banner with live digital clock).
     */
    private void createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Title and Subtitle container
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 2, 2));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("⚡ Electricity Bill Generator");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(SECONDARY_COLOR);

        JLabel lblSub = new JLabel("Customer Billing Management System");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(ACCENT_COLOR);

        titlePanel.add(lblTitle);
        titlePanel.add(lblSub);

        // Date and Time Label on Top-Right
        lblTime = new JLabel();
        lblTime.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTime.setForeground(SECONDARY_COLOR);
        lblTime.setHorizontalAlignment(SwingConstants.RIGHT);

        // Live Clock Timer (updates every 1000ms)
        Timer timer = new Timer(1000, e -> {
            SimpleDateFormat df = new SimpleDateFormat("hh:mm:ss a | EEE, dd MMM yyyy");
            lblTime.setText(df.format(new java.util.Date()));
        });
        timer.start();

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(lblTime, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Creates the Central Panel housing Customer Input and Bill Summary Receipt.
     */
    private void createMainPanel() {
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        // Left Container: Customer Form
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBackground(SECONDARY_COLOR);
        formContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel formTitle = new JLabel("Customer Information");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(PRIMARY_COLOR);
        formTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        formContainer.add(formTitle, BorderLayout.NORTH);

        // Form Fields (GridBagLayout)
        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Custom inputs styling
        txtId = createStyledTextField();
        txtName = createStyledTextField();
        txtAddress = createStyledTextField();
        txtPhone = createStyledTextField();
        txtPrevReading = createStyledTextField();
        txtCurrReading = createStyledTextField();
        
        txtUnits = createStyledTextField();
        txtUnits.setEditable(false);
        txtUnits.setBackground(new Color(243, 244, 246));
        txtUnits.setForeground(TEXT_MUTED);

        txtBillAmount = createStyledTextField();
        txtBillAmount.setEditable(false);
        txtBillAmount.setBackground(new Color(243, 244, 246));
        txtBillAmount.setForeground(TEXT_MUTED);

        // Layout labels and inputs
        String[] labels = {
                "Customer ID:", "Customer Name:", "Address:",
                "Phone Number:", "Previous Meter Reading:",
                "Current Meter Reading:", "Units Consumed:", "Bill Amount (₹):"
        };
        JComponent[] inputs = {
                txtId, txtName, txtAddress, txtPhone,
                txtPrevReading, txtCurrReading, txtUnits, txtBillAmount
        };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0.3;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lbl.setForeground(TEXT_DARK);
            formFields.add(lbl, gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.7;
            if (i == 0) {
                // Add search button next to ID field
                JPanel idPanel = new JPanel(new BorderLayout(5, 0));
                idPanel.setOpaque(false);
                idPanel.add(inputs[i], BorderLayout.CENTER);

                RoundedButton btnSearch = new RoundedButton("Search", COLOR_VIEW, SECONDARY_COLOR);
                btnSearch.setPreferredSize(new Dimension(85, 30));
                btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 11));
                btnSearch.addActionListener(e -> searchCustomerRecord());
                idPanel.add(btnSearch, BorderLayout.EAST);

                formFields.add(idPanel, gbc);
            } else {
                formFields.add(inputs[i], gbc);
            }
        }
        formContainer.add(formFields, BorderLayout.CENTER);
        mainPanel.add(formContainer);

        // Right Container: Bill Summary Receipt JTextArea
        JPanel receiptContainer = new JPanel(new BorderLayout());
        receiptContainer.setBackground(SECONDARY_COLOR);
        receiptContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel receiptTitle = new JLabel("Bill Summary Preview");
        receiptTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        receiptTitle.setForeground(PRIMARY_COLOR);
        receiptTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        receiptContainer.add(receiptTitle, BorderLayout.NORTH);

        areaReceipt = new JTextArea();
        areaReceipt.setEditable(false);
        areaReceipt.setFont(new Font("Consolas", Font.PLAIN, 13));
        areaReceipt.setBackground(new Color(249, 250, 251)); // Neutral Light #F9FAFB
        areaReceipt.setForeground(TEXT_DARK);
        areaReceipt.setMargin(new Insets(10, 10, 10, 10));
        areaReceipt.setText(getEmptyReceiptTemplate());

        JScrollPane receiptScroll = new JScrollPane(areaReceipt);
        receiptScroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        receiptContainer.add(receiptScroll, BorderLayout.CENTER);

        mainPanel.add(receiptContainer);
        add(mainPanel, BorderLayout.CENTER);
    }

    /**
     * Creates the Bottom Panel including the horizontal CRUD Button Panel and Customer Table.
     */
    private void createBottomPanel() {
        JPanel bottomContainer = new JPanel(new BorderLayout(10, 10));
        bottomContainer.setOpaque(false);
        bottomContainer.setBorder(new EmptyBorder(0, 15, 15, 15));

        // Horizontal Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttonPanel.setOpaque(false);

        RoundedButton btnCalculate = new RoundedButton("Calculate Bill", COLOR_CALCULATE, SECONDARY_COLOR);
        RoundedButton btnSave = new RoundedButton("Save", COLOR_SAVE, SECONDARY_COLOR);
        RoundedButton btnView = new RoundedButton("View Records", COLOR_VIEW, SECONDARY_COLOR);
        RoundedButton btnUpdate = new RoundedButton("Update", COLOR_UPDATE, SECONDARY_COLOR);
        RoundedButton btnDelete = new RoundedButton("Delete", COLOR_DELETE, SECONDARY_COLOR);
        RoundedButton btnClear = new RoundedButton("Clear", COLOR_CLEAR, SECONDARY_COLOR);
        RoundedButton btnExit = new RoundedButton("Exit", COLOR_EXIT, SECONDARY_COLOR);

        // Register Button Events
        btnCalculate.addActionListener(e -> calculateLocalBill());
        btnSave.addActionListener(e -> saveCustomerRecord());
        btnView.addActionListener(e -> {
            refreshTableData();
            JOptionPane.showMessageDialog(this, "Records refreshed successfully!", "Database Refreshed", JOptionPane.INFORMATION_MESSAGE);
        });
        btnUpdate.addActionListener(e -> updateCustomerRecord());
        btnDelete.addActionListener(e -> deleteCustomerRecord());
        btnClear.addActionListener(e -> clearFormFields());
        btnExit.addActionListener(e -> confirmExit());

        buttonPanel.add(btnCalculate);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnView);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnExit);

        bottomContainer.add(buttonPanel, BorderLayout.NORTH);

        // Table panel config
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(SECONDARY_COLOR);
        tableContainer.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true));

        String[] columns = {"Customer ID", "Customer Name", "Phone", "Units Consumed", "Bill Amount (₹)", "Bill Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Non-editable cells
            }
        };

        tableCustomers = new JTable(tableModel);
        tableCustomers.setRowHeight(28);
        tableCustomers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableCustomers.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableCustomers.setGridColor(new Color(243, 244, 246));

        // Format JTable Header
        JTableHeader header = tableCustomers.getTableHeader();
        header.setBackground(PRIMARY_COLOR);
        header.setForeground(SECONDARY_COLOR);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setReorderingAllowed(false);

        // Custom Cell Renderer to center-align some columns and color alternate rows
        tableCustomers.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFoc, row, col);
                if (isSel) {
                    c.setBackground(ACCENT_COLOR);
                    c.setForeground(PRIMARY_COLOR);
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else {
                    c.setForeground(TEXT_DARK);
                    c.setBackground(row % 2 == 0 ? SECONDARY_COLOR : new Color(249, 250, 251));
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }
                
                // Align columns
                if (col == 0 || col == 2 || col == 5) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else if (col == 3 || col == 4) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        });

        // Add table row selection listener
        tableCustomers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowToForm();
            }
        });

        JScrollPane tableScroll = new JScrollPane(tableCustomers);
        tableScroll.setPreferredSize(new Dimension(1160, 200));
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableContainer.add(tableScroll, BorderLayout.CENTER);

        bottomContainer.add(tableContainer, BorderLayout.CENTER);
        add(bottomContainer, BorderLayout.SOUTH);
    }

    /**
     * Styles a text field to give a modern, premium look.
     */
    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(TEXT_DARK);
        tf.setCaretColor(PRIMARY_COLOR);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(209, 213, 219), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return tf;
    }

    /**
     * Helper to return standard receipt layout before any inputs are added.
     */
    private String getEmptyReceiptTemplate() {
        return "==================================================\n" +
               "               ELECTRICITY BILL RECEIPT           \n" +
               "==================================================\n\n" +
               " Enter Customer Information on the left panel,\n" +
               " then click 'Calculate Bill' to preview receipt.\n\n" +
               "--------------------------------------------------\n\n\n\n\n\n\n" +
               "==================================================";
    }

    /**
     * Refreshes customer records from MySQL database to the JTable.
     */
    private void refreshTableData() {
        tableModel.setRowCount(0);
        try {
            List<ElectricityBill> list = dao.getAllCustomers();
            for (ElectricityBill bill : list) {
                tableModel.addRow(new Object[]{
                        bill.getCustomerId(),
                        bill.getCustomerName(),
                        bill.getPhone(),
                        bill.getUnits(),
                        String.format("%.2f", bill.getBillAmount()),
                        bill.getBillDate()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to connect to database. Please ensure MySQL is running.\nDetails: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads selected JTable row details into the form inputs on the left.
     */
    private void loadSelectedRowToForm() {
        int selectedRow = tableCustomers.getSelectedRow();
        if (selectedRow == -1) return;

        String id = (String) tableModel.getValueAt(selectedRow, 0);
        try {
            ElectricityBill bill = dao.searchCustomer(id);
            if (bill != null) {
                txtId.setText(bill.getCustomerId());
                txtName.setText(bill.getCustomerName());
                txtAddress.setText(bill.getAddress());
                txtPhone.setText(bill.getPhone());
                txtPrevReading.setText(String.valueOf(bill.getPreviousReading()));
                txtCurrReading.setText(String.valueOf(bill.getCurrentReading()));
                txtUnits.setText(String.valueOf(bill.getUnits()));
                txtBillAmount.setText(String.format("%.2f", bill.getBillAmount()));

                // Display receipt in JTextArea
                areaReceipt.setText(generateReceiptText(bill));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to retrieve record: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Gathers form text fields data and instantiates an ElectricityBill model.
     */
    private ElectricityBill getBillFromForm() throws NumberFormatException {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String address = txtAddress.getText().trim();
        String phone = txtPhone.getText().trim();
        double prev = Double.parseDouble(txtPrevReading.getText().trim());
        double curr = Double.parseDouble(txtCurrReading.getText().trim());
        Date date = new Date(System.currentTimeMillis()); // Auto-generate date

        return new ElectricityBill(id, name, address, phone, prev, curr, date);
    }

    /**
     * Event action: Computes units and bill amount locally, showing calculations on UI and Receipt JTextArea.
     */
    private void calculateLocalBill() {
        // Read Previous Reading and Current Reading
        String prevStr = txtPrevReading.getText().trim();
        String currStr = txtCurrReading.getText().trim();

        // Validate that both are numeric and present
        if (prevStr.isEmpty() || currStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Meter reading fields cannot be empty for calculation!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double prev, curr;
        try {
            prev = Double.parseDouble(prevStr);
            curr = Double.parseDouble(currStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Meter readings must be valid numeric values!", "Invalid Number", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate negative readings
        if (prev < 0 || curr < 0) {
            JOptionPane.showMessageDialog(this, "Meter readings cannot be negative values!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Current Reading must be greater than or equal to Previous Reading
        if (curr < prev) {
            JOptionPane.showMessageDialog(this, "Current meter reading cannot be less than previous meter reading!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Calculate Units
        double units = curr - prev;

        // Display the Units in the read-only Units Consumed field
        txtUnits.setText(String.format("%.2f", units));

        // Use the model to calculate progressive bill amount
        try {
            // Get temporary Customer details for the model construction
            String id = txtId.getText().trim().isEmpty() ? "TEMP" : txtId.getText().trim();
            String name = txtName.getText().trim().isEmpty() ? "Temporary Customer" : txtName.getText().trim();
            String address = txtAddress.getText().trim().isEmpty() ? "N/A" : txtAddress.getText().trim();
            String phone = txtPhone.getText().trim().isEmpty() ? "0000000000" : txtPhone.getText().trim();
            Date date = new Date(System.currentTimeMillis());

            ElectricityBill bill = new ElectricityBill(id, name, address, phone, prev, curr, date);
            
            // Display Bill Amount in the Bill Amount field
            txtBillAmount.setText(String.format("%.2f", bill.getBillAmount()));

            // Generate a formatted bill summary in the Bill Summary text area
            areaReceipt.setText(generateReceiptText(bill));

            // Show confirmation dialog
            JOptionPane.showMessageDialog(this, "Bill Calculated Successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Calculation Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Event action: Saves a new bill record into MySQL database.
     */
    private void saveCustomerRecord() {
        // Validate inputs (including duplicate customer ID checks)
        if (!validateFormInputs(true)) return;

        try {
            ElectricityBill bill = getBillFromForm();
            boolean success = dao.insertCustomer(bill);
            if (success) {
                JOptionPane.showMessageDialog(this, "Customer Saved Successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTableData();
                clearFormFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Database connection failure. Please make sure MySQL is running.\nDetails: " + e.getMessage(), 
                "Database Connection Failure", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Event action: Searches for a customer by Customer ID in MySQL.
     */
    private void searchCustomerRecord() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Customer ID to search.", "Search Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ElectricityBill bill = dao.searchCustomer(id);
            if (bill != null) {
                txtName.setText(bill.getCustomerName());
                txtAddress.setText(bill.getAddress());
                txtPhone.setText(bill.getPhone());
                txtPrevReading.setText(String.valueOf(bill.getPreviousReading()));
                txtCurrReading.setText(String.valueOf(bill.getCurrentReading()));
                txtUnits.setText(String.valueOf(bill.getUnits()));
                txtBillAmount.setText(String.format("%.2f", bill.getBillAmount()));
                areaReceipt.setText(generateReceiptText(bill));

                // Find and select row in table
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    if (tableModel.getValueAt(i, 0).equals(id)) {
                        tableCustomers.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "No record found for Customer ID: " + id, "Not Found", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Database connection failure. Please make sure MySQL is running.\nDetails: " + e.getMessage(), 
                "Database Connection Failure", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Event action: Updates an existing customer bill record in MySQL.
     */
    private void updateCustomerRecord() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please specify a Customer ID or select a record to update.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!dao.isCustomerIdExists(id)) {
                JOptionPane.showMessageDialog(this, "Record does not exist in database to update.", "Not Found", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Database connection failure. Please make sure MySQL is running.\nDetails: " + e.getMessage(), 
                "Database Connection Failure", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate input fields without checking for duplicate customer IDs since it is an update
        if (!validateFormInputs(false)) return;

        try {
            ElectricityBill bill = getBillFromForm();
            boolean success = dao.updateCustomer(bill);
            if (success) {
                JOptionPane.showMessageDialog(this, "Record Updated Successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTableData();
                clearFormFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Database connection failure. Please make sure MySQL is running.\nDetails: " + e.getMessage(), 
                "Database Connection Failure", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Event action: Deletes the selected customer record from MySQL.
     */
    private void deleteCustomerRecord() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select or specify a Customer ID to delete.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!dao.isCustomerIdExists(id)) {
                JOptionPane.showMessageDialog(this, "Customer ID does not exist in the database.", "Not Found", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int response = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete customer record " + id + "?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (response == JOptionPane.YES_OPTION) {
                boolean success = dao.deleteCustomer(id);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Record Deleted Successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshTableData();
                    clearFormFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete record.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Database connection failure. Please make sure MySQL is running.\nDetails: " + e.getMessage(), 
                "Database Connection Failure", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Event action: Resets all UI form inputs and receipt area to empty state.
     */
    private void clearFormFields() {
        txtId.setText("");
        txtName.setText("");
        txtAddress.setText("");
        txtPhone.setText("");
        txtPrevReading.setText("");
        txtCurrReading.setText("");
        txtUnits.setText("");
        txtBillAmount.setText("");
        areaReceipt.setText(getEmptyReceiptTemplate());
        tableCustomers.clearSelection();
    }

    /**
     * Validates input values.
     * @param checkDuplicate checks for duplicate ID (only true when saving a new record)
     */
    private boolean validateFormInputs(boolean checkDuplicate) {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String address = txtAddress.getText().trim();
        String phone = txtPhone.getText().trim();
        String prevStr = txtPrevReading.getText().trim();
        String currStr = txtCurrReading.getText().trim();

        // Check for empty fields
        if (id.isEmpty() || name.isEmpty() || address.isEmpty() || phone.isEmpty() || prevStr.isEmpty() || currStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All input fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Phone numbers validation (numbers only)
        if (!phone.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Phone number must contain digits only!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validate numbers syntax
        double prev, curr;
        try {
            prev = Double.parseDouble(prevStr);
            curr = Double.parseDouble(currStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Meter readings must be valid numbers!", "Invalid Numbers", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate negative values
        if (prev < 0 || curr < 0) {
            JOptionPane.showMessageDialog(this, "Meter readings cannot be negative values!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Current reading less than previous validation
        if (curr < prev) {
            JOptionPane.showMessageDialog(this, "Current meter reading cannot be less than previous meter reading!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validate duplicate Customer ID
        if (checkDuplicate) {
            try {
                if (dao.isCustomerIdExists(id)) {
                    JOptionPane.showMessageDialog(this, "Customer ID already exists in the database! Please use a unique ID.", "Duplicate ID Error", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, 
                    "Database connection failure. Please make sure MySQL is running.\nDetails: " + e.getMessage(), 
                    "Database Connection Failure", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        return true;
    }

    /**
     * Renders invoice layout text for display in JTextArea receipt view.
     */
    private String generateReceiptText(ElectricityBill bill) {
        StringBuilder sb = new StringBuilder();
        sb.append("=====================================\n");
        sb.append("          ELECTRICITY BILL           \n");
        sb.append("=====================================\n\n");
        sb.append(String.format("Customer ID:       %s\n", bill.getCustomerId()));
        sb.append(String.format("Customer Name:     %s\n", bill.getCustomerName()));
        sb.append(String.format("Address:           %s\n", bill.getAddress()));
        sb.append(String.format("Phone Number:      %s\n", bill.getPhone()));
        sb.append(String.format("Previous Reading:  %.2f kWh\n", bill.getPreviousReading()));
        sb.append(String.format("Current Reading:   %.2f kWh\n", bill.getCurrentReading()));
        sb.append(String.format("Units Consumed:    %.2f kWh\n", bill.getUnits()));
        
        sb.append("Rate Applied:      Progressive Slabs:\n");
        sb.append("                   - 0 to 100 units  @ ₹1.50\n");
        sb.append("                   - 101 to 200 units @ ₹2.50\n");
        sb.append("                   - 201 to 300 units @ ₹4.00\n");
        sb.append("                   - Above 300 units  @ ₹6.00\n");
        
        sb.append(String.format("Bill Amount:       ₹%.2f\n", bill.getBillAmount()));
        
        // Auto-generate current date and time
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateTimeStr = sdf.format(new java.util.Date());
        sb.append(String.format("Bill Date & Time:  %s\n\n", dateTimeStr));
        sb.append("=====================================\n");
        
        return sb.toString();
    }

    /**
     * Prompts for confirmation prior to exiting application.
     */
    private void confirmExit() {
        int response = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (response == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /**
     * Custom JButton class with rounded corner capabilities and interactive hover effects.
     */
    private static class RoundedButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;

        public RoundedButton(String text, Color bg, Color fg) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = bg.brighter(); // Generates hover color
            
            setForeground(fg);
            setBackground(bg);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);

            // Add Mouse Hover Listeners
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(hoverBg);
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(normalBg);
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            super.paintComponent(g2);
            g2.dispose();
        }
    }
}
