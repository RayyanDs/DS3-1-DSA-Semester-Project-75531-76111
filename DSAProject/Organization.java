package com.example.DSAProject;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Model representing a recipient welfare organization with verification status
 * and post-delivery cooldown tracking to ensure fair food distribution.
 *
 * @author MUHAMMAD RAYYAN
 */
public class Organization {

    private String organizationID;
    private String organizationName;
    private String registrationNumber;
    private String address;
    private String contactNumber;
    private boolean verified;
    private LocalDateTime lastServedTime;

    public Organization(String organizationID, String organizationName,
                        String registrationNumber, String address,
                        String contactNumber, boolean verified) {
        this.organizationID = organizationID;
        this.organizationName = organizationName;
        this.registrationNumber = registrationNumber;
        this.address = address;
        this.contactNumber = contactNumber;
        this.verified = verified;
        this.lastServedTime = null;
    }

    public String getOrganizationID() {
        return organizationID;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getAddress() {
        return address;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public LocalDateTime getLastServedTime() {
        return lastServedTime;
    }

    public void markServedNow() {
        this.lastServedTime = LocalDateTime.now();
    }

    public boolean isOnCooldown(long cooldownSeconds) {
        if (lastServedTime == null) {
            return false;
        }
        long elapsed = Duration.between(lastServedTime, LocalDateTime.now()).getSeconds();
        return elapsed < cooldownSeconds;
    }

    public long getRemainingCooldownSeconds(long cooldownSeconds) {
        if (lastServedTime == null) {
            return 0;
        }
        long elapsed = Duration.between(lastServedTime, LocalDateTime.now()).getSeconds();
        return Math.max(0, cooldownSeconds - elapsed);
    }

    public String getEligibilitySummary(long cooldownSeconds) {
        if (!verified) {
            return "Unverified";
        }
        if (isOnCooldown(cooldownSeconds)) {
            return "Cooldown (" + getRemainingCooldownSeconds(cooldownSeconds) + "s)";
        }
        return "Verified";
    }

    public void displayOrganization() {
        System.out.println("Organization ID: " + organizationID);
        System.out.println("Organization Name: " + organizationName);
        System.out.println("Registration No: " + registrationNumber);
        System.out.println("Address: " + address);
        System.out.println("Contact Number: " + contactNumber);
        System.out.println("Verified: " + verified);
    }
}
