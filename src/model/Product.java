package model;

public class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int stockQuantity;
    private String description;
    private String imagePath;

    public Product(int id , String name , String category , double price, int stockQuantity , String description) {
        this(id , name , category , price , stockQuantity , description , "");
    }

    public Product(int id , String name , String category , double price , int stockQuantity , String description , String imagePath) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.description = description;
        this.imagePath = imagePath;
    }

    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getCategory() {
        return category;
    }
    public double getPrice() {
        return price;
    }
    public int getStockQuantity() {
        return stockQuantity;
    }
    public String getDescription() {
        return description;
    }
    public String getImagePath() {
        return imagePath;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean hasImage() {
        return imagePath != null && !imagePath.trim().isEmpty();
    }

    @Override
    public String toString() {

        return name + " - $" + price + " (" + stockQuantity + " in stock)";
    }

}