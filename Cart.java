/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

import java.util.ArrayList;

public class Cart {

    private ArrayList<CartItem> items;

   
    public Cart() {
        items = new ArrayList<>();
    }


    public ArrayList<CartItem> getItems() {
        return items;
    }

  
    public void addItem(String productCode, int quantity) {

        if (quantity <= 0) {
            return;
        }

        for (CartItem item : items) {

            if (item.getProductCode().equals(productCode)) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }

        items.add(new CartItem(productCode, quantity));
    }

  
    public boolean updateQuantity(String productCode, int newQuantity) {

        if (newQuantity <= 0) {
            return false;
        }

        for (CartItem item : items) {

            if (item.getProductCode().equals(productCode)) {
                item.setQuantity(newQuantity);
                return true;
            }
        }

        return false;
    }


    public boolean removeItem(String productCode) {

        for (int i = 0; i < items.size(); i++) {

            if (items.get(i).getProductCode().equals(productCode)) {
                items.remove(i);
                return true;
            }
        }

        return false;
    }

    public void clear() {
        items.clear();
    }

 
    public boolean isEmpty() {
        return items.isEmpty();
    }

 
    public String toFileLine() {

        String result = "";

        for (CartItem item : items) {

            if (!result.isEmpty()) {
                result += ";";
            }

            result += item.toFileLine();
        }

        return result;
    }
}