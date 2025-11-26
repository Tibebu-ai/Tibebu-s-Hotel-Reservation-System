package com.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Room {
    private int roomId;
    private int hotelId;
    private String roomNumber;
    private String roomType;
    private double pricePerNight;
    private int capacity;
    private String size;
    private String bedType;
    private String status;
    private String features;
    private String images;
    private int maxGuests;
    private Timestamp createdAt;
    
    // Maintenance fields
    private Date maintenanceStartDate;
    private Date maintenanceEndDate;
    private String maintenanceReason;
    private String maintenanceDescription;
    private String maintenanceStatus;
    private Integer maintenanceCreatedBy;
    private Timestamp maintenanceCreatedAt;
    private Timestamp maintenanceUpdatedAt;
    
    // Constructors
    public Room() {
        // Initialize with default values to prevent null issues
        this.status = "free";
        this.maintenanceStatus = "completed";
        this.capacity = 2;
        this.maxGuests = 2;
        this.pricePerNight = 0.0;
    }
    
    public Room(int roomId, int hotelId, String roomNumber, String roomType, 
                double pricePerNight, int capacity, String size, String bedType, 
                String status, String features, String images, int maxGuests) {
        this();
        this.roomId = roomId;
        this.hotelId = hotelId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.capacity = capacity;
        this.size = size;
        this.bedType = bedType;
        setStatus(status); // Use setter to ensure null safety
        this.features = features;
        this.images = images;
        this.maxGuests = maxGuests;
    }
    
    // Getters and setters for all fields with null safety
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    
    public int getHotelId() { return hotelId; }
    public void setHotelId(int hotelId) { this.hotelId = hotelId; }
    
    public String getRoomNumber() { 
        return roomNumber != null ? roomNumber : ""; 
    }
    public void setRoomNumber(String roomNumber) { 
        this.roomNumber = roomNumber != null ? roomNumber.trim() : ""; 
    }
    
    public String getRoomType() { 
        return roomType != null ? roomType : ""; 
    }
    public void setRoomType(String roomType) { 
        this.roomType = roomType != null ? roomType.trim() : ""; 
    }
    
    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { 
        this.pricePerNight = pricePerNight > 0 ? pricePerNight : 0.0; 
    }
    
    public int getCapacity() { return capacity > 0 ? capacity : 1; }
    public void setCapacity(int capacity) { 
        this.capacity = capacity > 0 ? capacity : 1; 
    }
    
    public String getSize() { 
        return size != null ? size : ""; 
    }
    public void setSize(String size) { 
        this.size = size != null ? size.trim() : ""; 
    }
    
    public String getBedType() { 
        return bedType != null ? bedType : ""; 
    }
    public void setBedType(String bedType) { 
        this.bedType = bedType != null ? bedType.trim() : ""; 
    }
    
    // NULL-SAFE STATUS GETTER AND SETTER
    public String getStatus() { 
        return status != null ? status : "free"; 
    }
    public void setStatus(String status) { 
        // Ensure status is one of the valid enum values or default to 'free'
        if (status != null && (status.equals("free") || status.equals("on process") || status.equals("reserved"))) {
            this.status = status;
        } else {
            this.status = "free";
        }
    }
    
    public String getFeatures() { 
        return features != null ? features : ""; 
    }
    public void setFeatures(String features) { 
        this.features = features != null ? features.trim() : ""; 
    }
    
    public String getImages() { 
        return images != null ? images : ""; 
    }
    public void setImages(String images) { 
        this.images = images != null ? images.trim() : ""; 
    }
    
    public int getMaxGuests() { return maxGuests > 0 ? maxGuests : 1; }
    public void setMaxGuests(int maxGuests) { 
        this.maxGuests = maxGuests > 0 ? maxGuests : 1; 
    }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    // Maintenance fields getters and setters with null safety
    public Date getMaintenanceStartDate() { return maintenanceStartDate; }
    public void setMaintenanceStartDate(Date maintenanceStartDate) { 
        this.maintenanceStartDate = maintenanceStartDate; 
    }
    
    public Date getMaintenanceEndDate() { return maintenanceEndDate; }
    public void setMaintenanceEndDate(Date maintenanceEndDate) { 
        this.maintenanceEndDate = maintenanceEndDate; 
    }
    
    public String getMaintenanceReason() { 
        return maintenanceReason != null ? maintenanceReason : ""; 
    }
    public void setMaintenanceReason(String maintenanceReason) { 
        this.maintenanceReason = maintenanceReason != null ? maintenanceReason.trim() : ""; 
    }
    
    public String getMaintenanceDescription() { 
        return maintenanceDescription != null ? maintenanceDescription : ""; 
    }
    public void setMaintenanceDescription(String maintenanceDescription) { 
        this.maintenanceDescription = maintenanceDescription != null ? maintenanceDescription.trim() : ""; 
    }
    
    // NULL-SAFE MAINTENANCE STATUS GETTER AND SETTER
    public String getMaintenanceStatus() { 
        return maintenanceStatus != null ? maintenanceStatus : "completed"; 
    }
    public void setMaintenanceStatus(String maintenanceStatus) { 
        // Ensure maintenance status is one of the valid enum values or default to 'completed'
        if (maintenanceStatus != null && 
            (maintenanceStatus.equals("scheduled") || 
             maintenanceStatus.equals("in_progress") || 
             maintenanceStatus.equals("completed") || 
             maintenanceStatus.equals("cancelled"))) {
            this.maintenanceStatus = maintenanceStatus;
        } else {
            this.maintenanceStatus = "completed";
        }
    }
    
    public Integer getMaintenanceCreatedBy() { return maintenanceCreatedBy; }
    public void setMaintenanceCreatedBy(Integer maintenanceCreatedBy) { 
        this.maintenanceCreatedBy = maintenanceCreatedBy; 
    }
    
    public Timestamp getMaintenanceCreatedAt() { return maintenanceCreatedAt; }
    public void setMaintenanceCreatedAt(Timestamp maintenanceCreatedAt) { 
        this.maintenanceCreatedAt = maintenanceCreatedAt; 
    }
    
    public Timestamp getMaintenanceUpdatedAt() { return maintenanceUpdatedAt; }
    public void setMaintenanceUpdatedAt(Timestamp maintenanceUpdatedAt) { 
        this.maintenanceUpdatedAt = maintenanceUpdatedAt; 
    }
    
    // Helper methods for common checks
    public boolean isAvailable() {
        return "free".equals(getStatus()) && 
               !"in_progress".equals(getMaintenanceStatus());
    }
    
    public boolean isUnderMaintenance() {
        return "in_progress".equals(getMaintenanceStatus()) || 
               "scheduled".equals(getMaintenanceStatus());
    }
    
    public boolean isReserved() {
        return "reserved".equals(getStatus());
    }
    
    public boolean hasImages() {
        return getImages() != null && !getImages().trim().isEmpty();
    }
    
    // Validation methods
    public boolean isValidForCreation() {
        return hotelId > 0 && 
               getRoomNumber() != null && !getRoomNumber().trim().isEmpty() &&
               getRoomType() != null && !getRoomType().trim().isEmpty() &&
               pricePerNight > 0 &&
               capacity > 0;
    }
    
    public boolean isValidForUpdate() {
        return roomId > 0 && isValidForCreation();
    }
    
    // Utility method to get display status (formatted for UI)
    public String getDisplayStatus() {
        String currentStatus = getStatus();
        switch (currentStatus) {
            case "on process": return "On Process";
            case "free": return "Available";
            case "reserved": return "Reserved";
            default: return "Available";
        }
    }
    
    // Utility method to get display maintenance status
    public String getDisplayMaintenanceStatus() {
        String currentStatus = getMaintenanceStatus();
        switch (currentStatus) {
            case "in_progress": return "In Progress";
            case "scheduled": return "Scheduled";
            case "completed": return "Completed";
            case "cancelled": return "Cancelled";
            default: return "None";
        }
    }
    
    @Override
    public String toString() {
        return "Room{" +
                "roomId=" + roomId +
                ", hotelId=" + hotelId +
                ", roomNumber='" + getRoomNumber() + '\'' +
                ", roomType='" + getRoomType() + '\'' +
                ", pricePerNight=" + pricePerNight +
                ", capacity=" + capacity +
                ", status='" + getStatus() + '\'' +
                ", maintenanceStatus='" + getMaintenanceStatus() + '\'' +
                '}';
    }
}