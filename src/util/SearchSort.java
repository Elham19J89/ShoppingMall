package util;

import model.Product;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class SearchSort {

    public static List<Product> searchByName(List<Product> products , String name) {
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public static List<Product> searchByCategory(List<Product> products, String category) {
    if (category == null || category.trim().isEmpty()) {
        return products;
    }
    
    String searchCategory = category.trim().toLowerCase();
    
    return products.stream()
        .filter(p -> {
            if (p.getCategory() == null) return false;
            return p.getCategory().trim().toLowerCase().contains(searchCategory);
        })
        .collect(Collectors.toList());
}

    public static List<Product> searchByNameAndCategory(List<Product> products , String name , String category) {
        return products.stream().filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()) &&
                        p.getCategory().equalsIgnoreCase(category)).collect(Collectors.toList());
    }

    public static List<Product> sortByName(List<Product> products , boolean ascending) {
        products.sort(Comparator.comparing(Product::getName));
        if (!ascending) {
            Collections.reverse(products);
        }
        return products;
    }

    public static List<Product> sortByPrice(List<Product> products , boolean ascending) {
        products.sort(Comparator.comparing(Product::getPrice));
        if (!ascending) {
            Collections.reverse(products);
        }
        return products;
    }

    public static List<Product> sortByCategory(List<Product> products , boolean ascending) {
        products.sort(Comparator.comparing(Product::getCategory));
        if (!ascending) {
            Collections.reverse(products);
        }
        return products;
    }

    public static List<Product> filterByPriceRange(List<Product> products , double minPrice , double maxPrice) {
        return products.stream()
                .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }

    public static List<Product> filterByStock(List<Product> products , boolean inStockOnly) {
        if (inStockOnly) {
            return products.stream().filter(p -> p.getStockQuantity() > 0).collect(Collectors.toList());
        }
        return products;
    }

}
