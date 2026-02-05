package model;

/**
 * Building Model Class
 * 
 * Represents a student housing building.
 * Contains building information, address, and manager details.
 */
public class Building {
    private int buildingId;
    private String name;
    private String address;
    private String managerName;

    /**
     * Default constructor
     */
    public Building() {
    }

    /**
     * Constructor with parameters (all fields)
     */
    public Building(int buildingId, String name, String address, String managerName) {
        this.buildingId = buildingId;
        this.name = name;
        this.address = address;
        this.managerName = managerName;
    }

    /**
     * Constructor without ID (for creating new buildings)
     */
    public Building(String name, String address, String managerName) {
        this.name = name;
        this.address = address;
        this.managerName = managerName;
    }

    // Getters and Setters
    public int getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(int buildingId) {
        this.buildingId = buildingId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    /**
     * Display building information
     */
    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Address: %s | Manager: %s",
                buildingId, name, address, managerName);
    }
}
