package com.electricity.model;

/**
 * Customer class representing basic customer details.
 * Demonstrates the Object-Oriented concept of Encapsulation.
 */
public class Customer {
    private String customerId;
    private String customerName;
    private String address;
    private String phone;

    // Constructors
    public Customer() {
    }

    public Customer(String customerId, String customerName, String address, String phone) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.address = address;
        this.phone = phone;
    }

    // Getters and Setters (Encapsulation)
    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
