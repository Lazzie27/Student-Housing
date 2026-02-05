package model;

import java.time.LocalDate;

/**
 * Contract Model Class
 * 
 * Represents a lease contract between a student and a room.
 * Contains contract details including dates, rent, and related entity IDs.
 */
public class Contract {
    private int contractId;
    private int studentId;
    private int roomId;
    private LocalDate startDate;
    private LocalDate endDate;
    private double monthlyRent;
    
    // Additional fields for display
    private String studentName;
    private String roomNumber;
    private String buildingName;

    /**
     * Default constructor
     */
    public Contract() {
    }

    /**
     * Constructor with parameters (all fields)
     */
    public Contract(int contractId, int studentId, int roomId, LocalDate startDate, 
                   LocalDate endDate, double monthlyRent) {
        this.contractId = contractId;
        this.studentId = studentId;
        this.roomId = roomId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyRent = monthlyRent;
    }

    /**
     * Constructor without ID (for creating new contracts)
     */
    public Contract(int studentId, int roomId, LocalDate startDate, LocalDate endDate, double monthlyRent) {
        this.studentId = studentId;
        this.roomId = roomId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyRent = monthlyRent;
    }

    // Getters and Setters
    public int getContractId() {
        return contractId;
    }

    public void setContractId(int contractId) {
        this.contractId = contractId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(double monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    /**
     * Validate contract dates:
     * - End date must be after start date
     * 
     * @return true if valid, false otherwise
     */
    public boolean isValidDateRange() {
        return endDate.isAfter(startDate);
    }

    /**
     * Check if contract is currently active
     * 
     * @return true if today is between start and end dates
     */
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && !today.isAfter(endDate);
    }

    /**
     * Display contract information
     */
    @Override
    public String toString() {
        return String.format("Contract ID: %d | Student: %s | Room: %s | Building: %s | " +
                           "Period: %s to %s | Rent: R%.2f",
                contractId, studentName, roomNumber, buildingName, startDate, endDate, monthlyRent);
    }
}
