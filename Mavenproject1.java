/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject1;
import java.util.ArrayList;
import java.util.Scanner;


public class Mavenproject1 {

    public static void main(String[] args) {

        Category category = new Category(
            "C1", "Electronics", "Electronic products"
        );

        System.out.println("Category ID: " + category.getCategoryId());
        System.out.println("Category Name: " + category.getName());
        System.out.println("Category Description: " + category.getDescription());
  
        Cart cart = new Cart();
        cart.addItem("P1", 2);
        cart.addItem("P2", 1);
        System.out.println("Cart Items:");

    
ArrayList<CartItem> list = cart.getItems();

for (int i = 0; i < list.size(); i++) {
    CartItem item = list.get(i); 
    System.out.println("Product Code: " + item.getProductCode());
    System.out.println("Quantity: " + item.getQuantity());
}

  

    
        cart.updateQuantity("P1", 3);

        System.out.println("After Update:");

        for (CartItem item : cart.getItems()) {
            System.out.println(
                item.getProductCode() + " - " + item.getQuantity()
            );
        }
        cart.removeItem("P2");

        System.out.println("After Remove:");

        for (CartItem item : cart.getItems()) {
            System.out.println(
                item.getProductCode() + " - " + item.getQuantity()
            );
        }
        OrderItem orderItem = new OrderItem("P1", 3, 100.0);

        System.out.println("Order Item:");
        System.out.println("Product Code: " + orderItem.getProductCode());
        System.out.println("Quantity: " + orderItem.getQuantity());
        System.out.println("Unit Price: " + orderItem.getUnitPrice());
        System.out.println("Subtotal: " + orderItem.getSubtotal());
    }
}
