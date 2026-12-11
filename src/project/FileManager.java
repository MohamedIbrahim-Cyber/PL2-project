/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */
package project;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
/**
 *
 * @author user
 */
public class FileManager {

    public static ArrayList<Product> loadProducts() {
ArrayList<Product> products = new ArrayList<>();
try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCTS_FILE))) {
String line;
while ((line = reader.readLine()) != null) {
if (line.trim().isEmpty()) continue;
String[] p = line.split(",");
products.add(new Product(p[0], p[1], p[2],
Double.parseDouble(p[3]),
Integer.parseInt(p[4]),
p[5]));
}
} catch (IOException e) {
System.out.println("Error loading products");
}
return products;
}}

