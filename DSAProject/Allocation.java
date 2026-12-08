package com.example.DSAProject;

/**
 * Model representing a matched food allocation linking a Donation batch
 * to an Organization's FoodRequest across Pending -> Dispatched -> Completed stages.
 *
 * @author MUHAMMAD RAYYAN
 */
public class Allocation {

    private String allocationID;
    private String donationID;
    private String requestID;
    private String organizationID;
    private String organizationName;
    private String foodItem;
    private double quantity;
    private String status; // "Pending", "Dispatched", "Completed"
    private String allocationDate;

    public Allocation(String allocationID, String donationID, String requestID,
                      String organizationID, String organizationName, String foodItem,
                      double quantity, String status, String allocationDate) {
        this.allocationID = allocationID;
        this.donationID = donationID;
        this.requestID = requestID;
        this.organizationID = organizationID;
        this.organizationName = organizationName;
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.status = status;
        this.allocationDate = allocationDate;
    }

    public String getAllocationID() {
        return allocationID;
    }

    public String getDonationID() {
        return donationID;
    }

    public String getRequestID() {
        return requestID;
    }

    public String getOrganizationID() {
        return organizationID;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getFoodItem() {
        return foodItem;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public String getAllocationDate() {
        return allocationDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
