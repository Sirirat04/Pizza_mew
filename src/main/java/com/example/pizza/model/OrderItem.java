package com.example.pizza.model;

public class OrderItem {
    private final Product product;
    private int quantity;
    private final double pricePerUnit;
    private int Total;

    public OrderItem(Product product, int quantity) {
        this(product, quantity, product.getPrice());
    }

    public OrderItem(Product product, int quantity, double pricePerUnit) {
        this.product = product;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;

    }
    public int getTotal1() { return Total; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public String getName() { return product.getName(); }
    public double getPrice() { return pricePerUnit; }
    public double getTotal() { return pricePerUnit * quantity; }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setTotal(double total) {
    }
}