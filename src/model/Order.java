package model;

import java.time.LocalDateTime;
import java.util.Map;

public class Order {
    private int id;
    private Customer customer;
    private Map<Product , Integer> items;
    private LocalDateTime orderDate;
    private double totalAmount;
    private String status;

    public Order(int id , Customer customer , Map<Product , Integer> items , double totalAmount) {
        this.id = id;
        this.customer = customer;
        this.items = items;
        this.totalAmount = totalAmount;
        this.orderDate = LocalDateTime.now();
        this.status = "Completed";
    }

    public int getId() {
        return id;
    }
    public Customer getCustomer() {
        return customer;
    }
    public Map<Product, Integer> getItems() {
        return items;
    }
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    public double getTotalAmount() {
        return totalAmount;
    }
    public String getStatus() {
        return status;
    }

}