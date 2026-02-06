package model;

import java.util.Map;

public class Order {
    private int id;
    private Customer customer;
    private Map<Product , Integer> items;
    private double totalAmount;

    public Order(int id , Customer customer , Map<Product , Integer> items , double totalAmount) {
        this.id = id;
        this.customer = customer;
        this.items = items;
        this.totalAmount = totalAmount;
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
    public double getTotalAmount() {
        return totalAmount;
    }

}
