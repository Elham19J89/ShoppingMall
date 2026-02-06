package gui;

import model.Customer;
import model.Product;
import dao.DataPersistence;
import util.SearchSort;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;


public class CustomerPanel extends JFrame {
    private Customer customer;
    private DataPersistence dataPersistence;
    private List<Product> products;
    private JPanel cardsPanel;
    private JLabel balanceLabel;
    private JLabel cartTotalLabel;
    private JLabel selectedImageLabel;
    private JPanel cartPanel;

    public CustomerPanel(Customer customer, DataPersistence dataPersistence) {
        this.customer = customer;
        this.dataPersistence = dataPersistence;
        this.products = dataPersistence.loadProducts();

        setTitle("Mall Shopping - Welcome, " + customer.getUsername() + "!");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        createTopPanel();
        createCenterPanel();
        createBottomPanel();

        setVisible(true);
    }

    private void createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(50, 100, 150));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        userPanel.setBackground(new Color(50, 100, 150));

        JLabel welcomeLabel = new JLabel("Welcome, " + customer.getUsername() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);

        balanceLabel = new JLabel("Balance: $" + String.format("%.2f", customer.getBalance()));
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        balanceLabel.setForeground(new Color(255, 255, 200));

        userPanel.add(welcomeLabel);
        userPanel.add(Box.createHorizontalStrut(30));
        userPanel.add(balanceLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(new Color(50, 100, 150));

        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Logout");

        styleButton(refreshButton, new Color(45, 177, 56));
        styleButton(logoutButton, new Color(195, 54, 54));

        refreshButton.addActionListener(e -> refreshProducts());
        logoutButton.addActionListener(e -> logout());

        buttonPanel.add(refreshButton);
        buttonPanel.add(logoutButton);

        topPanel.add(userPanel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
    }

    private void createCenterPanel() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(800);
        splitPane.setDividerSize(5);
        splitPane.setContinuousLayout(true);

        JPanel productsPanel = createProductsPanel();
        JPanel rightPanel = createRightPanel();

        splitPane.setLeftComponent(productsPanel);
        splitPane.setRightComponent(rightPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        TitledBorder titleBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
                "Browse Products",
                TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION,
                new Font("Arial", Font.BOLD, 16),
                new Color(49, 99, 149)
        );
        titleBorder.setTitleJustification(TitledBorder.CENTER);
        panel.setBorder(titleBorder);

        cardsPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        cardsPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        cardsPanel.setBackground(new Color(245, 248, 250));

        loadProductCards();

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);

        JPanel searchPanel = createSearchPanel();

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
        panel.setBorder(new EmptyBorder(10, 15, 10, 15));
        panel.setBackground(new Color(240, 245, 250));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchRow.setBackground(new Color(240, 245, 250));

        JTextField searchField = new JTextField(18);
        searchField.setFont(new Font("Arial", Font.PLAIN, 12));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        JButton searchButton = new JButton("Search");
        styleButton(searchButton, new Color(70, 130, 180));

        JButton resetButton = new JButton("Reset");
        styleButton(resetButton, new Color(150, 150, 150));

        searchRow.add(new JLabel("Search:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(Box.createHorizontalStrut(10));
        searchRow.add(resetButton);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        filterRow.setBackground(new Color(240, 245, 250));

        JComboBox<String> categoryCombo = new JComboBox<>(new String[]{
                "All Categories", "Electronics", "Clothing",
                "Books", "Food"
        });
        categoryCombo.setFont(new Font("Arial", Font.PLAIN, 11));
        categoryCombo.setPreferredSize(new Dimension(140, 25));
        categoryCombo.setBackground(Color.WHITE);

        JComboBox<String> sortCombo = new JComboBox<>(new String[]{
                "Sort by", "Price: Low to High", "Price: High to Low",
                "Name: A-Z", "Name: Z-A"
        });
        sortCombo.setFont(new Font("Arial", Font.PLAIN, 11));
        sortCombo.setPreferredSize(new Dimension(140, 25));
        sortCombo.setBackground(Color.WHITE);


        filterRow.add(new JLabel("Category:"));
        filterRow.add(categoryCombo);
        filterRow.add(Box.createHorizontalStrut(10));
        filterRow.add(new JLabel("Sort by:"));
        filterRow.add(sortCombo);

        panel.add(searchRow);
        panel.add(filterRow);

        searchButton.addActionListener(e -> {
            String query = searchField.getText();
            String category = (String) categoryCombo.getSelectedItem();
            String sortOption = (String) sortCombo.getSelectedItem();

            List<Product> filtered = products;

            if (!query.isEmpty() && !query.equals("All Categories")) {
                filtered = SearchSort.searchByName(filtered, query);
            }

            if (category != null && !category.equals("All Categories")) {
                String cleanCategory = category.substring(2).trim();
                filtered = SearchSort.searchByCategory(filtered, cleanCategory);
            }

            if (sortOption != null && !sortOption.equals("Sort by")) {
                if (sortOption.contains("Price: Low to High")) {
                    filtered = SearchSort.sortByPrice(filtered, true);
                } else if (sortOption.contains("Price: High to Low")) {
                    filtered = SearchSort.sortByPrice(filtered, false);
                } else if (sortOption.contains("Name: A-Z")) {
                    filtered = SearchSort.sortByName(filtered, true);
                } else if (sortOption.contains("Name: Z-A")) {
                    filtered = SearchSort.sortByName(filtered, false);
                }
            }

            updateProductCards(filtered);
        });

        resetButton.addActionListener(e -> {
            searchField.setText("");
            categoryCombo.setSelectedIndex(0);
            sortCombo.setSelectedIndex(0);
            loadProductCards();
        });

        return panel;
    }

    private JPanel createRightPanel() {
        JSplitPane rightSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        rightSplitPane.setDividerLocation(300);
        rightSplitPane.setDividerSize(3);

        JPanel imagePanel = createImagePanel();
        cartPanel = createCartPanel();

        rightSplitPane.setTopComponent(imagePanel);
        rightSplitPane.setBottomComponent(cartPanel);

        JPanel container = new JPanel(new BorderLayout());
        container.add(rightSplitPane, BorderLayout.CENTER);
        return container;
    }

    private JPanel createImagePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                "Product Image",
                TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION,
                new Font("Arial", Font.BOLD, 14),
                new Color(80, 80, 80)
        );
        panel.setBorder(border);

        selectedImageLabel = new JLabel("Select a product", JLabel.CENTER);
        selectedImageLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        selectedImageLabel.setForeground(Color.GRAY);
        selectedImageLabel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.add(selectedImageLabel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                "Shopping Cart",
                TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION,
                new Font("Arial", Font.BOLD, 14),
                new Color(80, 80, 80)
        );
        panel.setBorder(border);

        DefaultListModel<String> cartListModel = new DefaultListModel<>();
        updateCartListModel(cartListModel);
        JList<String> cartList = new JList<>(cartListModel);
        cartList.setFont(new Font("Arial", Font.PLAIN, 12));
        cartList.setBackground(new Color(250, 250, 250));
        JScrollPane scrollPane = new JScrollPane(cartList);

        cartTotalLabel = new JLabel("Total: $" + String.format("%.2f", customer.getCart().getTotalPrice()));
        cartTotalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        cartTotalLabel.setForeground(new Color(0, 100, 0));

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(new JLabel("🛒 "));
        totalPanel.add(cartTotalLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton removeButton = new JButton("Remove");
        JButton updateQtyButton = new JButton("Update Qty");
        JButton clearButton = new JButton("Clear");
        JButton checkoutButton = new JButton("Checkout");

        styleButton(removeButton, new Color(220, 100, 100));
        styleButton(updateQtyButton, new Color(100, 150, 200));
        styleButton(clearButton, new Color(180, 180, 180));
        styleButton(checkoutButton, new Color(100, 180, 100));

        removeButton.addActionListener(e -> removeFromCart(cartList, cartListModel));
        updateQtyButton.addActionListener(e -> updateQuantity(cartList, cartListModel));
        clearButton.addActionListener(e -> clearCart(cartListModel));
        checkoutButton.addActionListener(e -> checkout());

        buttonPanel.add(removeButton);
        buttonPanel.add(updateQtyButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(checkoutButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(totalPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(new EmptyBorder(10, 20, 15, 20));
        bottomPanel.setBackground(new Color(240, 240, 240));

        JButton addBalanceButton = new JButton("Add Balance");
        styleButton(addBalanceButton, new Color(150, 120, 200));

        addBalanceButton.addActionListener(e -> addBalance());

        bottomPanel.add(addBalanceButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }


    class ProductCard extends JPanel {
        private Product product;
        private JLabel imageLabel;
        private JButton addToCartButton;

        public ProductCard(Product product) {
            this.product = product;
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(220, 320));

            createCard();
            setupHoverEffects();
        }

        private void createCard() {
            JLabel nameLabel = new JLabel(product.getName(), JLabel.CENTER);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 15));
            nameLabel.setForeground(new Color(40, 40, 40));

            imageLabel = new JLabel("", JLabel.CENTER);
            imageLabel.setPreferredSize(new Dimension(160, 160));
            imageLabel.setBackground(new Color(250, 250, 250));
            imageLabel.setOpaque(true);
            imageLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(240, 240, 240), 1),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));

            if (product.hasImage()) {
                loadProductImage();
            } else {
                imageLabel.setText("No Image");
                imageLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                imageLabel.setForeground(Color.GRAY);
            }

            JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
            infoPanel.setBackground(Color.WHITE);
            infoPanel.setBorder(new EmptyBorder(5, 0, 5, 0));

            JLabel categoryLabel = new JLabel("📁 " + product.getCategory(), JLabel.CENTER);
            categoryLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            categoryLabel.setForeground(new Color(100, 100, 100));

            JLabel priceLabel = new JLabel("💰 $" + String.format("%.2f", product.getPrice()), JLabel.CENTER);
            priceLabel.setFont(new Font("Arial", Font.BOLD, 14));
            priceLabel.setForeground(new Color(0, 120, 0));

            JLabel stockLabel = new JLabel("Stock: " + product.getStockQuantity(), JLabel.CENTER);
            stockLabel.setFont(new Font("Arial", Font.PLAIN, 11));
            stockLabel.setForeground(product.getStockQuantity() < 5 ? new Color(220, 0, 0) :
                    product.getStockQuantity() < 10 ? new Color(220, 140, 0) :
                            new Color(0, 100, 0));

            infoPanel.add(categoryLabel);
            infoPanel.add(priceLabel);
            infoPanel.add(stockLabel);

            JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 5, 5));

            addToCartButton = new JButton("Add to Cart");
            addToCartButton.setBackground(new Color(70, 130, 180));
            addToCartButton.setForeground(Color.black);
            addToCartButton.setFocusPainted(false);
            addToCartButton.setFont(new Font("Arial", Font.BOLD, 12));
            addToCartButton.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

            JButton detailsButton = new JButton("Details");
            detailsButton.setBackground(new Color(140, 75, 75));
            detailsButton.setFocusPainted(false);
            detailsButton.setFont(new Font("Arial", Font.BOLD, 12));

            buttonPanel.add(addToCartButton);
            buttonPanel.add(detailsButton);

            add(nameLabel, BorderLayout.NORTH);
            add(imageLabel, BorderLayout.CENTER);
            add(infoPanel, BorderLayout.SOUTH);
            add(buttonPanel, BorderLayout.EAST);

            addToCartButton.addActionListener(e -> addProductToCart(product));
            detailsButton.addActionListener(e -> {
                viewProductDetails(product);
                selectedImageLabel.setText(product.getName());
                if (product.hasImage()) {
                    loadImageForPanel(product);
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectedImageLabel.setText(product.getName());
                    if (product.hasImage()) {
                        loadImageForPanel(product);
                    }
                }
            });
        }

        private void setupHoverEffects() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(100, 150, 200), 2),
                            BorderFactory.createEmptyBorder(14, 14, 14, 14)
                    ));
                    setBackground(new Color(248, 250, 252));
                    addToCartButton.setBackground(new Color(90, 150, 210));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)
                    ));
                    setBackground(Color.WHITE);
                    addToCartButton.setBackground(new Color(70, 130, 180));
                }
            });
        }

        private void loadProductImage() {
            SwingWorker<ImageIcon, Void> worker = new SwingWorker<>() {
                @Override
                protected ImageIcon doInBackground() {
                    try {
                        String imagePath = "images/products/" + product.getImagePath();
                        File imageFile = new File(imagePath);
                        if (imageFile.exists()) {
                            ImageIcon originalIcon = new ImageIcon(imageFile.getAbsolutePath());
                            Image scaledImage = originalIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                            return new ImageIcon(scaledImage);
                        }
                    } catch (Exception e) {
                        System.err.println("Error loading image: " + e.getMessage());
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        ImageIcon icon = get();
                        if (icon != null) {
                            imageLabel.setIcon(icon);
                            imageLabel.setText("");
                        } else {
                            imageLabel.setText("Image Error");
                        }
                    } catch (Exception e) {
                        imageLabel.setText("Load Error");
                    }
                }
            };
            worker.execute();
        }
    }


    private void loadProductCards() {
        cardsPanel.removeAll();
        for (Product product : products) {
            ProductCard card = new ProductCard(product);
            cardsPanel.add(card);
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void updateProductCards(List<Product> productList) {
        cardsPanel.removeAll();
        for (Product product : productList) {
            ProductCard card = new ProductCard(product);
            cardsPanel.add(card);
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void addProductToCart(Product product) {
        String qtyStr = JOptionPane.showInputDialog(this,
                "How many '" + product.getName() + "' do you want to add?",
                "Add to Cart", JOptionPane.QUESTION_MESSAGE);

        if (qtyStr != null && !qtyStr.trim().isEmpty()) {
            try {
                int quantity = Integer.parseInt(qtyStr);
                if (quantity <= 0) {
                    showMessage("Quantity must be positive!", "Error");
                } else if (quantity > product.getStockQuantity()) {
                    showMessage("Only " + product.getStockQuantity() + " available in stock!", "Insufficient Stock");
                } else {
                    customer.getCart().addProduct(product, quantity);
                    showMessage("Added " + quantity + " x " + product.getName() + " to cart!", "Success");
                    updateCartDisplay();
                }
            } catch (NumberFormatException e) {
                showMessage("Please enter a valid number!", "Error");
            }
        }
    }

    private void updateCartListModel(DefaultListModel<String> model) {
        model.clear();
        customer.getCart().getItems().forEach((product, quantity) -> {
            String item = String.format("%s x%d = $%.2f",
                    product.getName(), quantity, product.getPrice() * quantity);
            model.addElement(item);
        });
    }

    private void removeFromCart(JList<String> cartList, DefaultListModel<String> model) {
        int selectedIndex = cartList.getSelectedIndex();
        if (selectedIndex == -1) {
            showMessage("Please select an item to remove!", "Error");
            return;
        }

        Object[] productsArray = customer.getCart().getItems().keySet().toArray();
        if (selectedIndex < productsArray.length) {
            Product product = (Product) productsArray[selectedIndex];
            customer.getCart().removeProduct(product);
            updateCartDisplay();
            showMessage("Removed " + product.getName() + " from cart!", "Success");
        }
    }

    private void updateQuantity(JList<String> cartList, DefaultListModel<String> model) {
        int selectedIndex = cartList.getSelectedIndex();
        if (selectedIndex == -1) {
            showMessage("Please select an item to update!", "Error");
            return;
        }

        Object[] productsArray = customer.getCart().getItems().keySet().toArray();
        if (selectedIndex < productsArray.length) {
            Product product = (Product) productsArray[selectedIndex];
            int currentQty = customer.getCart().getItems().getOrDefault(product, 0);

            String newQtyStr = JOptionPane.showInputDialog(this,
                    "Enter new quantity for " + product.getName() + ":",
                    String.valueOf(currentQty));

            if (newQtyStr != null) {
                try {
                    int newQty = Integer.parseInt(newQtyStr);
                    if (newQty <= 0) {
                        customer.getCart().removeProduct(product);
                    } else {
                        if (newQty > product.getStockQuantity()) {
                            showMessage("Only " + product.getStockQuantity() + " available!", "Error");
                            return;
                        }
                        customer.getCart().updateQuantity(product, newQty);
                    }
                    updateCartDisplay();
                } catch (NumberFormatException e) {
                    showMessage("Invalid quantity!", "Error");
                }
            }
        }
    }

    private void clearCart(DefaultListModel<String> model) {
        if (customer.getCart().getItems().isEmpty()) {
            showMessage("Your cart is already empty!", "Info");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear all items from your cart?",
                "Clear Cart", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            customer.getCart().clear();
            updateCartDisplay();
            showMessage("Cart cleared successfully!", "Success");
        }
    }

    private void checkout() {
        if (customer.getCart().getItems().isEmpty()) {
            showMessage("Your cart is empty! Add some products first.", "Empty Cart");
            return;
        }

        double total = customer.getCart().getTotalPrice();
        String message = String.format(
                "Checkout Summary\n\n" +
                        "Items: %d\n" +
                        "Total: $%.2f\n" +
                        "Your Balance: $%.2f\n\n" +
                        "Proceed with checkout?",
                customer.getCart().getTotalItems(), total, customer.getBalance()
        );

        int confirm = JOptionPane.showConfirmDialog(this, message,
                "Checkout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (customer.deductBalance(total)) {
                for (var entry : customer.getCart().getItems().entrySet()) {
                    Product product = entry.getKey();
                    int quantity = entry.getValue();
                    if (quantity > product.getStockQuantity()) {
                        showMessage("StockQuantity '" + product.getName() + "' not enough!", "Error");
                        return;
                    }
                    product.setStockQuantity(product.getStockQuantity() - quantity);
                }

                dataPersistence.saveProducts(products);

                List<Customer> customers = dataPersistence.loadCustomers();
                for (Customer c : customers) {
                    if (c.getId() == customer.getId()) {
                        c.setBalance(customer.getBalance());
                        break;
                    }
                }
                dataPersistence.saveCustomers(customers);

                showMessage(
                        "Checkout successful!\n\n" +
                                "Order Total: $" + total + "\n" +
                                "New Balance: $" + customer.getBalance() + "\n" +
                                "Thank you for your purchase!",
                        "Order Complete"
                );

                customer.getCart().clear();
                updateCartDisplay();
                balanceLabel.setText("Balance: $" + String.format("%.2f", customer.getBalance()));
                refreshProducts();
            } else {
                showMessage(
                        "Insufficient balance!\n\n" +
                                "You need: $" + total + "\n" +
                                "You have: $" + customer.getBalance() + "\n" +
                                "Missing: $" + (total - customer.getBalance()),
                        "Payment Failed"
                );
            }
        }
    }

    private void addBalance() {
        String amountStr = JOptionPane.showInputDialog(this,
                "Enter amount to add to your balance:", "100");

        if (amountStr != null && !amountStr.trim().isEmpty()) {
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    showMessage("Amount must be positive!", "Error");
                    return;
                }

                customer.addBalance(amount);

                List<Customer> customers = dataPersistence.loadCustomers();
                for (Customer c : customers) {
                    if (c.getId() == customer.getId()) {
                        c.setBalance(customer.getBalance());
                        break;
                    }
                }
                dataPersistence.saveCustomers(customers);

                balanceLabel.setText("Balance: $" + String.format("%.2f", customer.getBalance()));
                showMessage("$" + amount + " added to your balance!", "Success");
            } catch (NumberFormatException e) {
                showMessage("Invalid amount! Please enter a number.", "Error");
            }
        }
    }

    private void viewProductDetails(Product product) {
        JDialog dialog = new JDialog(this, "Product Details: " + product.getName(), true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel bigImageLabel = new JLabel("", JLabel.CENTER);
        bigImageLabel.setPreferredSize(new Dimension(200, 200));

        if (product.hasImage()) {
            loadBigImage(product, bigImageLabel);
        } else {
            bigImageLabel.setText("No Image Available");
            bigImageLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            bigImageLabel.setForeground(Color.GRAY);
        }

        JPanel infoPanel = new JPanel(new GridLayout(5, 1, 8, 8));
        infoPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        infoPanel.add(createDetailRow("Name:", product.getName()));
        infoPanel.add(createDetailRow("Category:", product.getCategory()));
        infoPanel.add(createDetailRow("Price:", "$" + String.format("%.2f", product.getPrice())));
        infoPanel.add(createDetailRow("Stock:", String.valueOf(product.getStockQuantity())));
        infoPanel.add(createDetailRow("Description:", product.getDescription()));

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());

        content.add(bigImageLabel, BorderLayout.NORTH);
        content.add(infoPanel, BorderLayout.CENTER);
        content.add(closeButton, BorderLayout.SOUTH);

        dialog.add(content);
        dialog.setVisible(true);
    }

    private JPanel createDetailRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Arial", Font.PLAIN, 12));
        row.add(labelComp, BorderLayout.WEST);
        row.add(valueComp, BorderLayout.CENTER);
        return row;
    }

    private void loadBigImage(Product product, JLabel label) {
        SwingWorker<ImageIcon, Void> worker = new SwingWorker<>() {
            @Override
            protected ImageIcon doInBackground() {
                try {
                    String imagePath = "images/products/" + product.getImagePath();
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {
                        ImageIcon originalIcon = new ImageIcon(imageFile.getAbsolutePath());
                        Image scaledImage = originalIcon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                        return new ImageIcon(scaledImage);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        label.setIcon(icon);
                        label.setText("");
                    } else {
                        label.setText("Image not found");
                    }
                } catch (Exception e) {
                    label.setText("Error loading image");
                }
            }
        };
        worker.execute();
    }

    private void loadImageForPanel(Product product) {
        SwingWorker<ImageIcon, Void> worker = new SwingWorker<>() {
            @Override
            protected ImageIcon doInBackground() {
                try {
                    String imagePath = "images/products/" + product.getImagePath();
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {
                        ImageIcon originalIcon = new ImageIcon(imageFile.getAbsolutePath());
                        Image scaledImage = originalIcon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                        return new ImageIcon(scaledImage);
                    }
                } catch (Exception e) {
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        selectedImageLabel.setIcon(icon);
                        selectedImageLabel.setText("");
                    } else {
                        selectedImageLabel.setIcon(null);
                        selectedImageLabel.setText("Image not available");
                    }
                } catch (Exception e) {
                    selectedImageLabel.setIcon(null);
                    selectedImageLabel.setText("Error loading");
                }
            }
        };
        worker.execute();
    }

    private void refreshProducts() {
        products = dataPersistence.loadProducts();
        loadProductCards();
        showMessage("Products refreshed!", "Success");
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
        }
    }

    private void updateCartDisplay() {
        DefaultListModel<String> model = new DefaultListModel<>();
        updateCartListModel(model);

        if (cartPanel != null) {
            for (Component comp : cartPanel.getComponents()) {
                if (comp instanceof JScrollPane) {
                    JScrollPane scrollPane = (JScrollPane) comp;
                    JViewport viewport = scrollPane.getViewport();
                    if (viewport.getView() instanceof JList) {
                        ((JList<String>) viewport.getView()).setModel(model);
                    }
                }
            }
        }

        cartTotalLabel.setText("Total: $" + String.format("%.2f", customer.getCart().getTotalPrice()));
    }


    private void styleButton(JButton button, Color backgroundColor) {
        button.setBackground(backgroundColor);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(backgroundColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(backgroundColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(backgroundColor);
            }
        });
    }

    private void showMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}