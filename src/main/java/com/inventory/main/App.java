package com.inventory.main;

import com.inventory.dao.ProductDAO;
import com.inventory.entity.Product;

public class App 
{
    public static void main(String[] args) 
    {
        ProductDAO dao = new ProductDAO();

        // Insert products
        Product p1 = new Product("Laptop", "Gaming Laptop", 75000, 10);
        Product p2 = new Product("Mouse", "Wireless Mouse", 1200, 50);

        dao.saveProduct(p1);
        dao.saveProduct(p2);

        System.out.println("Products inserted successfully.");

        // Retrieve product by id
        Product product = dao.getProduct(1);
        if (product != null) 
        {
            System.out.println("Retrieved Product:");
            System.out.println("ID: " + product.getId());
            System.out.println("Name: " + product.getName());
            System.out.println("Description: " + product.getDescription());
            System.out.println("Price: " + product.getPrice());
            System.out.println("Quantity: " + product.getQuantity());
        } 
        else 
        {
            System.out.println("Product not found.");
        }

        // Update product
        dao.updateProduct(1, 72000, 8);

        // Delete product
        dao.deleteProduct(2);
    }
}