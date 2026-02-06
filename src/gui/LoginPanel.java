package gui;

import model.Customer;
import model.Admin;
import dao.DataPersistence;
import dao.CSVDataPersistence;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class LoginPanel extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private DataPersistence dataPersistence;
    private List<Customer> customers;
    private List<Admin> admins;

    public LoginPanel() {
        dataPersistence = new CSVDataPersistence();
        customers = dataPersistence.loadCustomers();
        admins = dataPersistence.loadAdmins();

        setTitle("Mall Shopping - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Mall Shopping System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        JLabel usernameLabel = new JLabel("Username:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(usernameLabel, gbc);

        usernameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(usernameField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        JButton exitButton = new JButton("Exit");

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);


        setVisible(true);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password!");
            return;
        }

        for (Admin admin : admins) {
            if (admin.getUsername().equals(username) && admin.getPassword().equals(password)) {
                new AdminPanel(dataPersistence).setVisible(true);
                dispose();
                return;
            }
        }

        for (Customer customer : customers) {
            if (customer.getUsername().equals(username) && customer.getPassword().equals(password)) {
                new CustomerPanel(customer, dataPersistence).setVisible(true);
                dispose();
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "Invalid username or password!");
    }

    private void handleRegister() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();
        JTextField emailField = new JTextField();
        JTextField initialBalanceField = new JTextField("1000.0");

        Object[] message = {
                "Username:", usernameField,
                "Password:", passwordField,
                "Confirm Password:", confirmPasswordField,
                "Email:", emailField,
                "Initial Balance:", initialBalanceField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Register", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String email = emailField.getText();
            String balanceStr = initialBalanceField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and password are required!");
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match!");
                return;
            }

            double balance;
            try {
                balance = Double.parseDouble(balanceStr);
                if (balance < 0) {
                    JOptionPane.showMessageDialog(this, "Balance cannot be negative!");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid balance amount!");
                return;
            }

            for (Customer customer : customers) {
                if (customer.getUsername().equals(username)) {
                    JOptionPane.showMessageDialog(this, "Username already exists!");
                    return;
                }
            }

            int newId = getNextCustomerId();
            Customer newCustomer = new Customer(newId, username, password, email, balance);
            customers.add(newCustomer);

            dataPersistence.saveCustomers(customers);

            JOptionPane.showMessageDialog(this,
                    "Registration successful!\nUsername: " + username +
                            "\nInitial Balance: $" + balance);
        }
    }

    private int getNextCustomerId() {
        int maxId = 0;
        for (Customer customer : customers) {
            if (customer.getId() > maxId) {
                maxId = customer.getId();
            }
        }
        return maxId + 1;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new LoginPanel();
            } catch (Exception e) {
                e.printStackTrace();
                new LoginPanel();
            }
        });
    }
}