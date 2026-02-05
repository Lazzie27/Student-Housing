package service;

import db.DatabaseConnection;
import model.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * RoomService Class
 * 
 * Provides database operations for Room entities.
 * Handles queries for room availability, building information, and room details.
 */
public class RoomService {

    /**
     * Retrieves all rooms from the database
     * 
     * @return List of Room objects
     */
    public static List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String query = "SELECT r.*, b.name as building_name FROM Rooms r " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "ORDER BY b.name, r.room_number";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Room room = mapResultSetToRoom(rs);
                rooms.add(room);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching rooms: " + e.getMessage());
        }
        return rooms;
    }

    /**
     * Retrieves a specific room by ID
     * 
     * @param roomId the room ID
     * @return Room object or null if not found
     */
    public static Room getRoomById(int roomId) {
        String query = "SELECT r.*, b.name as building_name FROM Rooms r " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "WHERE r.room_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, roomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching room: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves all rooms in a specific building
     * 
     * @param buildingId the building ID
     * @return List of Room objects in that building
     */
    public static List<Room> getRoomsByBuilding(int buildingId) {
        List<Room> rooms = new ArrayList<>();
        String query = "SELECT r.*, b.name as building_name FROM Rooms r " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "WHERE r.building_id = ? " +
                      "ORDER BY r.room_number";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, buildingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Room room = mapResultSetToRoom(rs);
                    rooms.add(room);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching rooms by building: " + e.getMessage());
        }
        return rooms;
    }

    /**
     * Gets available rooms (no active contract for today)
     * 
     * @return List of available Room objects
     */
    public static List<Room> getAvailableRooms() {
        List<Room> rooms = new ArrayList<>();
        String query = "SELECT DISTINCT r.*, b.name as building_name FROM Rooms r " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "WHERE r.room_id NOT IN (" +
                      "  SELECT DISTINCT room_id FROM Contracts " +
                      "  WHERE CURDATE() BETWEEN start_date AND end_date" +
                      ") " +
                      "ORDER BY b.name, r.room_number";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Room room = mapResultSetToRoom(rs);
                rooms.add(room);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching available rooms: " + e.getMessage());
        }
        return rooms;
    }

    /**
     * Gets available rooms in a specific building
     * 
     * @param buildingId the building ID
     * @return List of available Room objects in that building
     */
    public static List<Room> getAvailableRoomsByBuilding(int buildingId) {
        List<Room> rooms = new ArrayList<>();
        String query = "SELECT DISTINCT r.*, b.name as building_name FROM Rooms r " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "WHERE r.building_id = ? " +
                      "AND r.room_id NOT IN (" +
                      "  SELECT DISTINCT room_id FROM Contracts " +
                      "  WHERE CURDATE() BETWEEN start_date AND end_date" +
                      ") " +
                      "ORDER BY r.room_number";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, buildingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Room room = mapResultSetToRoom(rs);
                    rooms.add(room);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching available rooms by building: " + e.getMessage());
        }
        return rooms;
    }

    /**
     * Checks if a specific room is available for a date range
     * 
     * @param roomId the room ID
     * @param startDate the desired start date (format: "YYYY-MM-DD")
     * @param endDate the desired end date (format: "YYYY-MM-DD")
     * @return true if room is available, false if booked
     */
    public static boolean isRoomAvailableForDates(int roomId, String startDate, String endDate) {
        String query = "SELECT COUNT(*) as conflict_count FROM Contracts " +
                      "WHERE room_id = ? " +
                      "AND start_date < ? " +
                      "AND end_date > ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, roomId);
            pstmt.setString(2, endDate);
            pstmt.setString(3, startDate);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("conflict_count") == 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking room availability: " + e.getMessage());
        }
        return false;
    }

    /**
     * Maps a ResultSet row to a Room object
     * 
     * @param rs ResultSet containing room data
     * @return Room object
     */
    private static Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        return new Room(
            rs.getInt("room_id"),
            rs.getString("room_number"),
            rs.getInt("capacity"),
            rs.getDouble("rent"),
            rs.getInt("building_id"),
            rs.getString("building_name")
        );
    }
}
