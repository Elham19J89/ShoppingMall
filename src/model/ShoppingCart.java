package model;

import java.util.HashMap;
import java.util.Map;

public class ShoppingCart {
    private Map<Product , Integer> items = new HashMap<>();

    public Map<Product , Integer> getItems(){

        return items;
    }

    public void addProduct(Product product){
        if(items.containsKey(product)){
            int currentQuantity = items.get(product);
            items.put(product , currentQuantity + 1);
        }
        else{
            items.put(product , 1);
        }

    }


    public void removeProduct(Product product){
        if(items.containsKey(product)){
            int currentQuantity = items.get(product);
            if(currentQuantity > 1){
                items.put(product , currentQuantity-1);
            }
            else{
                items.remove(product);
            }

        }

    }



    public double getTotalPrice(){
        double total = 0;

        for(Map.Entry<Product , Integer> entry : items.entrySet()){
            Product product = entry.getKey();
            int quantity = entry.getValue();
            total = total + product.getPrice()*quantity;
        }
        return total;
    }


}


