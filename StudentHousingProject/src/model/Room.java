package model;

/**
 * Room Model Class
 * 
 * Represents a room in a student housing building.
 * Contains room details, capacity, rent, and building reference.
 */
public class Room {
    private int roomId;
    private String roomNumber;
    private int capacity;
    private double rent;
    private int buildingId;
    private String buildingName;  // For display purposes

    /**
     * Default constructor
     */
    public Room() {
    }

    /**
     * Constructor with parameters (all fields including building name)
     */
    public Room(int roomId, String roomNumber, int capacity, double rent, int buildingId, String buildingName) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.rent = rent;
        this.buildingId = buildingId;
        this.buildingName = buildingName;
    }

    /**
     * Constructor without ID (for creating new rooms)
     */
    public Room(String roomNumber, int capacity, double rent, int buildingId, String buildingName) {
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.rent = rent;
        this.buildingId = buildingId;
        this.buildingName = buildingName;
    }

    // Getters and Setters
    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getRent() {
        return rent;
    }

    public void setRent(double rent) {
        this.rent = rent;
    }

    public int getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(int buildingId) {
        this.buildingId = buildingId;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    /**
     * Display room information
     */
    @Override
    public String toString() {
        return String.format("ID: %d | Room: %s | Building: %s | Capacity: %d | Rent: R%.2f",
                roomId, roomNumber, buildingName, capacity, rent);
    }
}
