// BankFormGUI.java
package two;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.Period;

public class BankFormGUI extends JFrame {
    // UI Input Elements
    private JTextField txtFirst, txtLast, txtNIN, txtEmail, txtConfirmEmail, txtPhone, txtDeposit;
    private JPasswordField txtPIN, txtConfirmPIN;
    private JComboBox<Integer> cmbYear, cmbDay;
    private JComboBox<String> cmbMonth, cmbType, cmbBranch;
    private JTextArea txtSummary;
    
    // Virtual mock counter for sequential account generation
    private static int sequentialCounter = 142; 

    private final String[] MONTHS = {"January", "February", "March", "April", "May", "June", 
                                     "July", "August", "September", "October", "November", "December"};

    public BankFormGUI() {
        setTitle("First Bank Uganda - New Account Application Form");
        setSize(850, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Form Fields Grid Panel
        JPanel pnlFields = new JPanel(new GridLayout(13, 2, 10, 10));
        pnlFields.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        pnlFields.add(new JLabel("First Name:")); txtFirst = new JTextField(); pnlFields.add(txtFirst);
        pnlFields.add(new JLabel("Last Name:")); txtLast = new JTextField(); pnlFields.add(txtLast);
        pnlFields.add(new JLabel("National ID (NIN):")); txtNIN = new JTextField(); pnlFields.add(txtNIN);
        pnlFields.add(new JLabel("Email:")); txtEmail = new JTextField(); pnlFields.add(txtEmail);
        pnlFields.add(new JLabel("Confirm Email:")); txtConfirmEmail = new JTextField(); pnlFields.add(txtConfirmEmail);
        pnlFields.add(new JLabel("Phone (+256...):")); txtPhone = new JTextField(); pnlFields.add(txtPhone);
        pnlFields.add(new JLabel("PIN (4-6 Digits):")); txtPIN = new JPasswordField(); pnlFields.add(txtPIN);
        pnlFields.add(new JLabel("Confirm PIN:")); txtConfirmPIN = new JPasswordField(); pnlFields.add(txtConfirmPIN);

        // Date of Birth Dropdowns Panel
        pnlFields.add(new JLabel("Date of Birth:"));
        JPanel pnlDOB = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        cmbYear = new JComboBox<>();
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear; y >= 1930; y--) cmbYear.addItem(y);
        cmbMonth = new JComboBox<>(MONTHS);
        cmbDay = new JComboBox<>();
        pnlDOB.add(new JLabel("YY:")); pnlDOB.add(cmbYear);
        pnlDOB.add(new JLabel("MM:")); pnlDOB.add(cmbMonth);
        pnlDOB.add(new JLabel("DD:")); pnlDOB.add(cmbDay);
        pnlFields.add(pnlDOB);

        // Selection Combo Boxes
        pnlFields.add(new JLabel("Account Type:"));
        cmbType = new JComboBox<>(new String[]{"Savings", "Current", "Fixed Deposit", "Student", "Joint"}); 
        pnlFields.add(cmbType);

        pnlFields.add(new JLabel("Branch Location:"));
        cmbBranch = new JComboBox<>(new String[]{"Kampala", "Gulu", "Mbarara", "Jinja", "Mbale"});
        pnlFields.add(cmbBranch);

        pnlFields.add(new JLabel("Opening Deposit (UGX):")); txtDeposit = new JTextField(); pnlFields.add(txtDeposit);

        // Action Buttons
        JButton btnSubmit = new JButton("Submit Application");
        JButton btnReset = new JButton("Reset Form");
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        pnlButtons.add(btnSubmit); pnlButtons.add(btnReset);

        // Bottom Display Summary Section
        JPanel pnlBottom = new JPanel(new BorderLayout(5, 5));
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        pnlBottom.add(new JLabel("Account Summary Is Below:"), BorderLayout.NORTH); 
        txtSummary = new JTextArea(5, 60);
        txtSummary.setEditable(false);
        pnlBottom.add(new JScrollPane(txtSummary), BorderLayout.CENTER);

        add(pnlFields, BorderLayout.CENTER);
        add(pnlButtons, BorderLayout.SOUTH);
        add(pnlBottom, BorderLayout.NORTH); // Adjust layout stack hierarchy flexibly

        // Rearrange sections elegantly
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.add(pnlFields, BorderLayout.CENTER);
        mainContent.add(pnlButtons, BorderLayout.SOUTH);
        add(mainContent, BorderLayout.CENTER);
        add(pnlBottom, BorderLayout.SOUTH);

        // Setup Leap Year Listener Triggers
        ActionListener dateValidator = e -> updateDayComboBox();
        cmbYear.addActionListener(dateValidator);
        cmbMonth.addActionListener(dateValidator);
        updateDayComboBox(); // Baseline initial load execution

        // Submit Button Event Trigger Action
        btnSubmit.addActionListener(e -> processFormSubmission());

        // Reset Button Event Action
        btnReset.addActionListener(e -> resetAllFields());
    }

    private void updateDayComboBox() {
        if (cmbYear.getSelectedItem() == null || cmbMonth.getSelectedItem() == null) return;
        
        int year = (int) cmbYear.getSelectedItem();
        int monthIndex = cmbMonth.getSelectedIndex() + 1;

        // Use built-in Java LocalDate framework to extract lengths instantly
        LocalDate tempDate = LocalDate.of(year, monthIndex, 1);
        int daysInMonth = tempDate.lengthOfMonth(); 

        // Smoothly adjust values without clearing selections unexpectedly
        int currentSelection = (cmbDay.getSelectedItem() != null) ? (int) cmbDay.getSelectedItem() : 1;
        cmbDay.removeAllItems();
        for (int d = 1; d <= daysInMonth; d++) {
            cmbDay.addItem(d);
        }
        if (currentSelection <= daysInMonth) {
            cmbDay.setSelectedItem(currentSelection);
        }
    }

    private void processFormSubmission() {
        StringBuilder errors = new StringBuilder();

        // 1. Inputs Sanitation Extraction
        String fName = txtFirst.getText().trim(); 
        String lName = txtLast.getText().trim();
        String nin = txtNIN.getText().trim().toUpperCase(); 
        String email = txtEmail.getText().trim(); 
        String confirmEmail = txtConfirmEmail.getText().trim(); 
        String phone = txtPhone.getText().trim(); 
        String pin = new String(txtPIN.getPassword()).trim();
        String confirmPin = new String(txtConfirmPIN.getPassword()).trim(); 
        String accType = (String) cmbType.getSelectedItem();
        String branch = (String) cmbBranch.getSelectedItem();
        String depositRaw = txtDeposit.getText().trim(); 

        // 2. Comprehensive System Input Validation Checks
        if (!fName.matches("[A-Za-z]{2,30}")) errors.append("- First Name must be letters only (2-30 chars).\n");
        if (!lName.matches("[A-Za-z]{2,30}")) errors.append("- Last Name must be letters only (2-30 chars).\n");
        if (!nin.matches("[A-Z0-9]{14}")) errors.append("- NIN must be exactly 14 alphanumeric uppercase characters.\n"); 
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$") || !email.equals(confirmEmail)) errors.append("- Emails must be valid and match.\n");
        if (!phone.matches("\\+256\\d{9}")) errors.append("- Phone must follow Ugandan format (+256XXXXXXXXX).\n"); 
        if (!pin.matches("\\d{4,6}") || pin.equals("0000") || !pin.equals(confirmPin)) errors.append("- PIN must be 4-6 unmatched digits and match confirmation.\n"); 

        // Derive Age & Validate Boundary Constraint Rules
        int birthYear = (int) cmbYear.getSelectedItem();
        int birthMonth = cmbMonth.getSelectedIndex() + 1;
        int birthDay = (int) cmbDay.getSelectedItem();
        LocalDate dob = LocalDate.of(birthYear, birthMonth, birthDay);
        int age = Period.between(dob, LocalDate.now()).getYears();

        if (age < 18 || age > 75) {
            errors.append("- Account holder age must be between 18 and 75.\n");
        }
        if (accType.equals("Student") && (age < 18 || age > 25)) {
            errors.append("- Student account access requires an age bracket of 18-25.\n"); 
        }

        // Parse and check currency amount via account polymorphism bounds
        double depositValue = 0;
        try {
            depositValue = Double.parseDouble(depositRaw);
        } catch (NumberFormatException ex) {
            errors.append("- Opening Deposit must be a valid numeric amount.\n"); 
        }

        // If validation errors are present, show error dialog and halt
        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this, errors.toString(), "Input Validation Errors Found", JOptionPane.ERROR_MESSAGE); 
            return;
        }

        // 3. Polymorphic Object Instantiation Matching Subtype Form Selections
        Account userAccount;
        switch (accType) {
            case "Savings": userAccount = new SavingsAccount(fName, lName, nin, email, phone, dob.toString(), branch, depositValue); break; 
            case "Current": userAccount = new CurrentAccount(fName, lName, nin, email, phone, dob.toString(), branch, depositValue); break; 
            case "Fixed Deposit": userAccount = new FixedDepositAccount(fName, lName, nin, email, phone, dob.toString(), branch, depositValue); break; 
            case "Student": userAccount = new StudentAccount(fName, lName, nin, email, phone, dob.toString(), branch, depositValue); break; 
            default: userAccount = new JointAccount(fName, lName, nin, email, phone, dob.toString(), branch, depositValue, ""); break; 
        }

        // Polymorphic check executing subclass overrides cleanly
        if (!userAccount.hasValidDeposit()) {
            JOptionPane.showMessageDialog(this, "Rejected! Minimum deposit required for " + accType + " is " + userAccount.getMinimumDeposit() + " UGX.", "Deposit Violation", JOptionPane.ERROR_MESSAGE); 
            return;
        }

        // 4. Generate Unique Sequential Account Number Sequence String Layout
        String branchCode = "KLA";
        if (branch.equals("Gulu")) branchCode = "GUL";
        else if (branch.equals("Mbarara")) branchCode = "MBR";
        else if (branch.equals("Jinja")) branchCode = "JNJ";
        else if (branch.equals("Mbale")) branchCode = "MBL";

        String finalGeneratedAccNum = branchCode + "-" + LocalDate.now().getYear() + "-" + String.format("%06d", sequentialCounter++);

        // 5. Append To Local Storage and Render UI Reports Text String Summary
        boolean saveSuccessful = DatabaseManager.saveAccount(userAccount, finalGeneratedAccNum); 

        if (saveSuccessful) {
            String outputReport = String.format("ACC: %s | %s %s | %s | %s | DOB %s | %s | Deposit %,.0f | %s",
                    finalGeneratedAccNum, fName, lName, accType, branch, dob.toString(), phone, depositValue, email); 
            
            txtSummary.setText(outputReport); 
            JOptionPane.showMessageDialog(this, "Account Successfully Created and Saved to MS Access Database!", "Transaction Approved", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save account to local database.", "Database Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetAllFields() {
        txtFirst.setText(""); txtLast.setText(""); txtNIN.setText("");
        txtEmail.setText(""); txtConfirmEmail.setText(""); txtPhone.setText("");
        txtPIN.setText(""); txtConfirmPIN.setText(""); txtDeposit.setText("");
        cmbYear.setSelectedIndex(0); cmbMonth.setSelectedIndex(0);
        cmbType.setSelectedIndex(0); cmbBranch.setSelectedIndex(0);
        txtSummary.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankFormGUI().setVisible(true));
    }
}