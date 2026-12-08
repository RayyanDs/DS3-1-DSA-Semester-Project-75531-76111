package com.example.DSAProject;

/**
 * Model representing a food request submitted by a verified recipient organization.
 *
 * @author MUHAMMAD RAYYAN
 */
public class FoodRequest {

    private String requestID;
    private String organizationID;
    private String organizationName;
    private String foodCategory;
    private double requestedQuantity;
    private double allocatedQuantity;
    private String requestDate;
    private int priority;
    private String status; // "Pending", "Approved", "Completed", "Rejected"

    public FoodRequest(String requestID, String organizationID, String organizationName,
                       String foodCategory, double requestedQuantity,
                       String requestDate, int priority) {
        this.requestID = requestID;
        this.organizationID = organizationID;
        this.organizationName = organizationName;
        this.foodCategory = foodCategory;
        this.requestedQuantity = requestedQuantity;
        this.allocatedQuantity = 0;
        this.requestDate = requestDate;
        this.priority = priority;
        this.status = "Pending";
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

    public String getFoodCategory() {
        return foodCategory;
    }

    public double getRequestedQuantity() {
        return requestedQuantity;
    }

    public double getAllocatedQuantity() {
        return allocatedQuantity;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public int getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public void setAllocatedQuantity(double allocatedQuantity) {
        this.allocatedQuantity = allocatedQuantity;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getRemainingQuantity() {
        return requestedQuantity - allocatedQuantity;
    }

    public void displayRequest() {
        System.out.println("Request ID: " + requestID);
        System.out.println("Organization: " + organizationName + " (" + organizationID + ")");
        System.out.println("Food Category: " + foodCategory);
        System.out.println("Requested Quantity: " + requestedQuantity);
        System.out.println("Allocated Quantity: " + allocatedQuantity);
        System.out.println("Remaining Quantity: " + getRemainingQuantity());
        System.out.println("Request Date: " + requestDate);
        System.out.println("Status: " + status);
    }
}
