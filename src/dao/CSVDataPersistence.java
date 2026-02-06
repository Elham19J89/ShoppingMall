package dao;

import model.Product;
import model.Customer;
import model.Admin;
import model.Order;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class CSVDataPersistence implements DataPersistence {
    private static final String PRODUCTS_FILE = "data/products.csv";
    private static final String CUSTOMERS_FILE = "data/customers.csv";
    private static final String ADMINS_FILE = "data/admins.csv";
    private static final String ORDERS_FILE = "data/orders.csv";
    private static final String IMAGES_DIR = "images/products/";

    public CSVDataPersistence() {
        createDirectories();
    }

    private void createDirectories() {
        new File("data").mkdirs();
        new File(IMAGES_DIR).mkdirs();
    }

    @Override
    public void saveProducts(List<Product> products) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PRODUCTS_FILE))) {
            writer.write("id,name,category,price,stockQuantity,description,imagePath");
            writer.newLine();

            for (Product p : products) {
                String line = String.format("%d,%s,%s,%.2f,%d,%s,%s",
                        p.getId(),
                        escapeCsv(p.getName()),
                        escapeCsv(p.getCategory()),
                        p.getPrice(),
                        p.getStockQuantity(),
                        escapeCsv(p.getDescription()),
                        escapeCsv(p.getImagePath() != null ? p.getImagePath() : "")
                );
                writer.write(line);
                writer.newLine();
            }

        }
        catch (IOException e) {
            e.printStackTrace();
        }

    }

    @Override
    public List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();
        File file = new File(PRODUCTS_FILE);

        if (!file.exists()) {
            products.add(new Product(1, "Laptop", "Electronics", 999.99, 10,
                    "High-performance laptop", ""));
            products.add(new Product(2, "T-Shirt", "Clothing", 19.99, 50,
                    "Cotton t-shirt", ""));
            products.add(new Product(3, "Java Book", "Books", 49.99, 20,
                    "Learn Java programming", ""));
            products.add(new Product(4, "Smartphone", "Electronics", 699.99, 15,
                    "Latest smartphone", ""));
            products.add(new Product(5, "Chocolate", "Food", 4.99, 100,
                    "Premium chocolate", ""));
            saveProducts(products);
            return products;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                if (line.trim().isEmpty()){
                    continue;
                }

                String[] parts = parseCsvLine(line);
                if (parts.length >= 6) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String category = parts[2];
                    double price = Double.parseDouble(parts[3]);
                    int stock = Integer.parseInt(parts[4]);
                    String description = parts[5];
                    String imagePath = parts.length > 6 ? parts[6] : "";

                    Product p = new Product(id, name, category, price, stock, description, imagePath);
                    products.add(p);

                }
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public String uploadProductImage(File imageFile , int productId) {
        try {
            String fileName = imageFile.getName();
            String extension = "";
            int dotIndex = fileName.lastIndexOf('.');
            if (dotIndex > 0) {
                extension = fileName.substring(dotIndex);
            }

            String newFileName = "product_" + productId + "_" + System.currentTimeMillis() + extension;
            File destination = new File(IMAGES_DIR + newFileName);

            Files.copy(imageFile.toPath() , destination.toPath() , StandardCopyOption.REPLACE_EXISTING);

            return newFileName;
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }

    }

    @Override
    public boolean deleteProductImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return true;
        }

        File imageFile = new File(IMAGES_DIR + imagePath);
        if (imageFile.exists()) {
            return imageFile.delete();
        }
        return true;
    }

    @Override
    public String getImagePathForProduct(int productId) {
        List<Product> products = loadProducts();
        for (Product p : products) {
            if (p.getId() == productId) {
                return p.getImagePath();
            }
        }
        return "";
    }

    @Override
    public void saveCustomers(List<Customer> customers) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CUSTOMERS_FILE))) {
            writer.write("id,username,password,email,balance");
            writer.newLine();

            for (Customer c : customers) {
                String line = String.format("%d,%s,%s,%s,%.2f",
                        c.getId(),
                        escapeCsv(c.getUsername()),
                        escapeCsv(c.getPassword()),
                        escapeCsv(c.getEmail()),
                        c.getBalance()
                );
                writer.write(line);
                writer.newLine();
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }


    }

    @Override
    public List<Customer> loadCustomers() {
        List<Customer> customers = new ArrayList<>();
        File file = new File(CUSTOMERS_FILE);

        if (!file.exists()) {
            Customer c = new Customer(1 , "user1" , "123456" , "user1@example.com" , 1000.0);
            customers.add(c);
            saveCustomers(customers);
            return customers;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                if (line.trim().isEmpty()){
                    continue;
                }

                String[] parts = parseCsvLine(line);
                if (parts.length == 5) {
                    Customer c = new Customer(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            parts[2],
                            parts[3],
                            Double.parseDouble(parts[4])
                    );
                    customers.add(c);
                }

            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }

        return customers;
    }

    @Override
    public void saveAdmins(List<Admin> admins) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ADMINS_FILE))) {
            writer.write("id,username,password");
            writer.newLine();

            for (Admin a : admins) {
                String line = String.format("%d,%s,%s",
                        a.getId(),
                        escapeCsv(a.getUsername()),
                        escapeCsv(a.getPassword())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Admin> loadAdmins() {
        List<Admin> admins = new ArrayList<>();
        File file = new File(ADMINS_FILE);

        if (!file.exists()) {
            admins.add(new Admin(1, "admin", "admin123"));
            saveAdmins(admins);
            return admins;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                if (line.trim().isEmpty()) continue;

                String[] parts = parseCsvLine(line);
                if (parts.length == 3) {
                    Admin a = new Admin(
                            Integer.parseInt(parts[0]),
                            parts[1],
                            parts[2]
                    );
                    admins.add(a);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return admins;
    }

    @Override
    public void saveOrders(List<Order> orders) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ORDERS_FILE))) {
            oos.writeObject(orders);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Order> loadOrders() {
        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Order>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    currentField.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(currentField.toString());
                currentField.setLength(0);
            } else {
                currentField.append(c);
            }
        }

        fields.add(currentField.toString());
        return fields.toArray(new String[0]);
    }

    public void updateProductImage(int productId, String imageFileName) {
        List<Product> products = loadProducts();
        for (Product p : products) {
            if (p.getId() == productId) {
                p.setImagePath(imageFileName);
                break;
            }
        }
        saveProducts(products);
    }
}