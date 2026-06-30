package com.electricity.model;

import java.sql.Date;

/**
 * ElectricityBill class representing electricity usage details and bill calculation.
 * Demonstrates the Object-Oriented concept of Inheritance (extends Customer).
 */
public class ElectricityBill extends Customer {
    private double previousReading;
    private double currentReading;
    private double units;
    private double billAmount;
    private Date billDate;

    // Constructors
    public ElectricityBill() {
        super();
    }

    public ElectricityBill(String customerId, String customerName, String address, String phone,
                           double previousReading, double currentReading, Date billDate) {
        super(customerId, customerName, address, phone);
        this.previousReading = previousReading;
        this.currentReading = currentReading;
        this.billDate = billDate;
        calculateBill();
    }

    // Progressive slab calculation
    public void calculateBill() {
        this.units = this.currentReading - this.previousReading;
        if (this.units < 0) {
            this.units = 0;
            this.billAmount = 0;
            return;
        }

        double tempUnits = this.units;
        double amount = 0;

        // Slab 1: 0 - 100 units at ₹1.50
        if (tempUnits > 100) {
            amount += 100 * 1.50;
            tempUnits -= 100;
        } else {
            amount += tempUnits * 1.50;
            tempUnits = 0;
        }

        // Slab 2: 101 - 200 units (next 100 units) at ₹2.50
        if (tempUnits > 100) {
            amount += 100 * 2.50;
            tempUnits -= 100;
        } else {
            amount += tempUnits * 2.50;
            tempUnits = 0;
        }

        // Slab 3: 201 - 300 units (next 100 units) at ₹4.00
        if (tempUnits > 100) {
            amount += 100 * 4.00;
            tempUnits -= 100;
        } else {
            amount += tempUnits * 4.00;
            tempUnits = 0;
        }

        // Slab 4: Above 300 units at ₹6.00
        if (tempUnits > 0) {
            amount += tempUnits * 6.00;
        }

        this.billAmount = amount;
    }

    // Getters and Setters
    public double getPreviousReading() {
        return previousReading;
    }

    public void setPreviousReading(double previousReading) {
        this.previousReading = previousReading;
        calculateBill();
    }

    public double getCurrentReading() {
        return currentReading;
    }

    public void setCurrentReading(double currentReading) {
        this.currentReading = currentReading;
        calculateBill();
    }

    public double getUnits() {
        return units;
    }

    public void setUnits(double units) {
        this.units = units;
    }

    public double getBillAmount() {
        return billAmount;
    }

    public void setBillAmount(double billAmount) {
        this.billAmount = billAmount;
    }

    public Date getBillDate() {
        return billDate;
    }

    public void setBillDate(Date billDate) {
        this.billDate = billDate;
    }
}
