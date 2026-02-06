package model;

public class Customer {
    private int id;
    private String username;
    private String password;
    private String email;
    private double balance;
    private ShoppingCart cart;

    public Customer(int id , String username , String password , String email , double balance) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.balance = balance;
        this.cart = new ShoppingCart();
    }

    public int getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getPassword() {
        return password;
    }
    public String getEmail() {
        return email;
    }
    public double getBalance() {
        return balance;
    }
    public ShoppingCart getCart() {
        return cart;
    }

    public boolean deductBalance(double amount) {
        if(balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;

    }

    public void addBalance(double amount) {

        balance += amount;
    }

    public void setBalance(double balance) {

        this.balance = balance;
    }


}
