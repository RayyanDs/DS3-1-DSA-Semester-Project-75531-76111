package com.example.DSAProject;

/**
 * Model representing a food donation batch, tracking initial vs. remaining
 * quantity, expiry date, pickup employee assignment, and lifecycle status.
 *
 * @author MUHAMMAD RAYYAN
 */
public class Donation {

    private String donationID;
    private String foodName;
    private String category;
    private double initialQuantity;
    private double quantity;
    private String unit;
    private String expiryDate;
    private String donorName;
    private String assignedEmployee;
    private String status; // "Pending Pickup", "Available", "Allocated", "Expired"

    public Donation(String donationID, String foodName,
                    String category, double quantity,
                    String unit, String expiryDate,
                    String donorName, String status) {
        this.donationID = donationID;
        this.foodName = foodName;
        this.category = category;
        this.initialQuantity = quantity;
        this.quantity = quantity;
        this.unit = unit;
        this.expiryDate = expiryDate;
        this.donorName = donorName;
        this.assignedEmployee = "Unassigned";
        this.status = status;
    }

    public String getDonationID() {
        return donationID;
    }

    public String getFoodName() {
        return foodName;
    }

    public String getCategory() {
        return category;
    }

    public double getInitialQuantity() {
        return initialQuantity;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getDonorName() {
        return donorName;
    }

    public String getAssignedEmployee() {
        return assignedEmployee;
    }

    public String getStatus() {
        return status;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public void setAssignedEmployee(String assignedEmployee) {
        this.assignedEmployee = assignedEmployee;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void displayDonation() {
        System.out.println("Donation ID: " + donationID);
        System.out.println("Food Name: " + foodName);
        System.out.println("Category: " + category);
        System.out.println("Quantity: " + quantity + "/" + initialQuantity + " " + unit);
        System.out.println("Expiry Date: " + expiryDate);
        System.out.println("Donor: " + donorName);
        System.out.println("Pickup Rider: " + assignedEmployee);
        System.out.println("Status: " + status);
    }
}
