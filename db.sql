-- Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS electricitydb;
USE electricitydb;

-- Create the customer table
CREATE TABLE IF NOT EXISTS customer (
    customerId VARCHAR(50) PRIMARY KEY,
    customerName VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(20) NOT NULL,
    previousReading DOUBLE NOT NULL,
    currentReading DOUBLE NOT NULL,
    units DOUBLE NOT NULL,
    bill DOUBLE NOT NULL,
    billDate DATE NOT NULL
);
