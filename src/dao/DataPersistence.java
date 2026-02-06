package dao;

import model.Product;
import model.Customer;
import model.Admin;
import model.Order;
import java.util.List;
import java.io.File;

public interface DataPersistence {
    void saveProducts(List<Product> products);
    List<Product> loadProducts();
    void saveCustomers(List<Customer> customers);
    List<Customer> loadCustomers();
    void saveAdmins(List<Admin> admins);
    List<Admin> loadAdmins();
    void saveOrders(List<Order> orders);
    List<Order> loadOrders();

    String uploadProductImage(File imageFile, int productId);
    boolean deleteProductImage(String imagePath);
    String getImagePathForProduct(int productId);
}