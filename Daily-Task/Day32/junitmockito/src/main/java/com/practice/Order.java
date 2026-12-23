package com.practice;
public class Order {

    private int id;
    private String productName;
    private double amount;
    private String status;

    public Order() {
    }

    public Order(int id, String productName, double amount, String status) {
        this.id = id;
        this.productName = productName;
        this.amount = amount;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
