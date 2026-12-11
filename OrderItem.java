/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

public class OrderItem {
    private String productCode;
    private int quantity;
    private double unitPrice;

    public OrderItem(String productCode, int quantity, double unitPrice) {
        this.productCode = productCode;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getProductCode() {
        return productCode;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
    public double getSubtotal(){
        return quantity *unitPrice;
    }
    
   public String toFileLine(){
       return productCode +":" +quantity +":"+unitPrice;
  }
}
