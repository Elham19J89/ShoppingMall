package model;

public class Customer extends User {
    private ShoppingCart shoppingCart;
    private double balance;

    public Customer(int id , String username , double balance){
        super(id , username);
        this.balance = balance;
        this.shoppingCart = new ShoppingCart();
    }

    public ShoppingCart getShoppingCart(){

        return shoppingCart;
    }

    public double getBalance(){

        return balance;
    }

    public void setBalance(double balance){

        this.balance = balance;
    }

}
