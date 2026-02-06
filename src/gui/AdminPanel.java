package gui;

import model.Product;
import dao.DataPersistence;
import dao.CSVDataPersistence;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;

public class AdminPanel extends JFrame {
    private DataPersistence dataPersistence;
    private List<Product> products;
    private JTable productTable;
    private ProductTableModel tableModel;

    public AdminPanel(DataPersistence dataPersistence) {
        this.dataPersistence = dataPersistence;
        this.products = dataPersistence.loadProducts();

        setTitle("Mall Shopping - Admin Panel");
        setSize(1100, 750);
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
        topPanel.setBackground(new Color(240, 240, 240));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Admin Panel - Product Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
        });

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
    }

    private void createCenterPanel() {
        tableModel = new ProductTableModel(products);
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setRowHeight(80);

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Products"));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addButton = new JButton("Add Product");
        JButton editButton = new JButton("Edit Product");
        JButton deleteButton = new JButton("Delete Product");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> addProduct());
        editButton.addActionListener(e -> editProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        refreshButton.addActionListener(e -> refreshProducts());
        bottomPanel.add(addButton);
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addProduct() {
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);
        JScrollPane descScroll = new JScrollPane(descArea);

        JLabel imageLabel = new JLabel("No image selected");
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JButton browseImageButton = new JButton("Browse Image");
        browseImageButton.addActionListener(e -> {
            File selectedFile = browseImageFile();
            if (selectedFile != null) {
                imageLabel.setText(selectedFile.getName());
                imageLabel.setToolTipText(selectedFile.getAbsolutePath());
            }
        });

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.add(new JLabel("Image:"), BorderLayout.NORTH);
        imagePanel.add(imageLabel, BorderLayout.CENTER);
        imagePanel.add(browseImageButton, BorderLayout.SOUTH);

        Object[] message = {
                "Name:", nameField,
                "Category:", categoryField,
                "Price:", priceField,
                "Stock Quantity:", stockField,
                "Description:", descScroll,
                imagePanel
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add Product", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText();
                String category = categoryField.getText();
                double price = Double.parseDouble(priceField.getText());
                int stock = Integer.parseInt(stockField.getText());
                if (stock < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Please enter a non-negative number.\n",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String description = descArea.getText();

                if (name.isEmpty() || category.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Name and category are required!");
                    return;
                }

                int newId = getNextProductId();
                Product newProduct = new Product(newId, name, category, price, stock, description, "");

                if (!imageLabel.getText().equals("No image selected")) {
                    File imageFile = new File(imageLabel.getToolTipText());
                    String imagePath = dataPersistence.uploadProductImage(imageFile, newId);
                    if (imagePath != null) {
                        newProduct.setImagePath(imagePath);
                    }
                }

                products.add(newProduct);
                dataPersistence.saveProducts(products);
                tableModel.fireTableDataChanged();
                JOptionPane.showMessageDialog(this, "Product added successfully!");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid price or quantity!");
            }
        }
    }

    private void editProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to edit!");
            return;
        }

        Product product = products.get(selectedRow);

        JTextField nameField = new JTextField(product.getName());
        JTextField categoryField = new JTextField(product.getCategory());
        JTextField priceField = new JTextField(String.valueOf(product.getPrice()));
        JTextField stockField = new JTextField(String.valueOf(product.getStockQuantity()));
        JTextArea descArea = new JTextArea(product.getDescription(), 3, 20);
        JScrollPane descScroll = new JScrollPane(descArea);

        JLabel imageLabel = new JLabel(product.hasImage() ? "Has image" : "No image");
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        if (product.hasImage()) {
            imageLabel.setToolTipText(product.getImagePath());
        }

        JButton browseImageButton = new JButton("Change Image");
        browseImageButton.addActionListener(e -> {
            File selectedFile = browseImageFile();
            if (selectedFile != null) {
                imageLabel.setText(selectedFile.getName());
                imageLabel.setToolTipText(selectedFile.getAbsolutePath());
            }
        });

        JButton removeImageButton = new JButton("Remove Image");
        removeImageButton.addActionListener(e -> {
            imageLabel.setText("No image");
            imageLabel.setToolTipText(null);
        });

        JPanel imagePanel = new JPanel(new BorderLayout());
        JPanel imageButtonPanel = new JPanel(new GridLayout(1, 2));
        imageButtonPanel.add(browseImageButton);
        imageButtonPanel.add(removeImageButton);

        imagePanel.add(new JLabel("Image:"), BorderLayout.NORTH);
        imagePanel.add(imageLabel, BorderLayout.CENTER);
        imagePanel.add(imageButtonPanel, BorderLayout.SOUTH);

        Object[] message = {
                "Name:", nameField,
                "Category:", categoryField,
                "Price:", priceField,
                "Stock Quantity:", stockField,
                "Description:", descScroll,
                imagePanel
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Edit Product", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                product.setName(nameField.getText());
                product.setCategory(categoryField.getText());
                product.setPrice(Double.parseDouble(priceField.getText()));
                String stockText = stockField.getText();
                int newStock = Integer.parseInt(stockText);

                if (newStock < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Please enter a non-negative number.\n",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                product.setStockQuantity(newStock);
                product.setDescription(descArea.getText());

                if (imageLabel.getText().equals("No image")) {
                    if (product.hasImage()) {
                        dataPersistence.deleteProductImage(product.getImagePath());
                        product.setImagePath("");
                    }
                } else if (!imageLabel.getText().equals("Has image")) {
                    File imageFile = new File(imageLabel.getToolTipText());
                    String imagePath = dataPersistence.uploadProductImage(imageFile, product.getId());
                    if (imagePath != null) {
                        product.setImagePath(imagePath);
                    }
                }

                dataPersistence.saveProducts(products);
                tableModel.fireTableDataChanged();
                JOptionPane.showMessageDialog(this, "Product updated successfully!");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid price or quantity!");
            }
        }
    }

    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete!");
            return;
        }

        Product product = products.get(selectedRow);

        if (product.hasImage()) {
            dataPersistence.deleteProductImage(product.getImagePath());
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this product?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            products.remove(selectedRow);
            dataPersistence.saveProducts(products);
            tableModel.fireTableDataChanged();
            JOptionPane.showMessageDialog(this, "Product deleted successfully!");
        }
    }

    private void refreshProducts() {
        products = dataPersistence.loadProducts();
        tableModel.setProducts(products);
        tableModel.fireTableDataChanged();
        JOptionPane.showMessageDialog(this, "Products refreshed!");
    }

    private File browseImageFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Product Image");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "Image Files", "jpg", "jpeg", "png", "gif", "bmp"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile();
        }
        return null;
    }

    private int getNextProductId() {
        int maxId = 0;
        for (Product p : products) {
            if (p.getId() > maxId) {
                maxId = p.getId();
            }
        }
        return maxId + 1;
    }


    class ProductTableModel extends javax.swing.table.AbstractTableModel {
        private List<Product> products;
        private String[] columns = {"ID", "Name", "Category", "Price", "Stock", "Description", "Image"};

        public ProductTableModel(List<Product> products) {
            this.products = products;
        }

        public void setProducts(List<Product> products) {
            this.products = products;
        }

        @Override
        public int getRowCount() {
            return products.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Product product = products.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> product.getId();
                case 1 -> product.getName();
                case 2 -> product.getCategory();
                case 3 -> String.format("$%.2f", product.getPrice());
                case 4 -> product.getStockQuantity();
                case 5 -> product.getDescription();
                case 6 -> product.hasImage() ? "Has Image" : "No Image";
                default -> null;
            };
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return String.class;
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                DataPersistence dao = new CSVDataPersistence();
                new AdminPanel(dao);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}