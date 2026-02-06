package model;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {
    private Map<Product , Integer> items;

    public ShoppingCart() {
        items = new HashMap<>();
    }

    public void addProduct(Product product , int quantity) {
        if (items.containsKey(product)) {
            int currentQty = items.get(product);
            items.put(product, currentQty + quantity);
        } else {
            items.put(product , quantity);
        }
    }

    public void removeProduct(Product product) {
        items.remove(product);
    }

    public void updateQuantity(Product product , int quantity) {
        if (quantity <= 0) {
            items.remove(product);
        } else {
            items.put(product , quantity);
        }
    }

    public double getTotalPrice() {
        double total = 0;
        for (Map.Entry<Product , Integer> entry : items.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total;
    }

    public Map<Product , Integer> getItems() {
        return items;
    }

    public void clear() {
        items.clear();
    }

    public int getTotalItems() {
        int total = 0;
        for (int quantity : items.values()) {
            total += quantity;
        }
        return total;
    }

}

