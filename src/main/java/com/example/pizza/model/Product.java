package com.example.pizza.model;

/**
 * Product Class (รวม Pizza, SideDish, Beverage)
 */
public class Product {
    private final String productId;
    private final String name;
    private final double price;
    private final String category;
    private final String description;

    public Product(String productId, String name, double price, String category, String description) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.category = category;
        this.description = description;
    }

    public Product(String productId, String name, double price, String category) {
        this(productId, name, price, category, "");
    }

    public String getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
}