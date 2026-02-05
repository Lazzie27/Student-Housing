package service;

import db.DatabaseConnection;
import model.Contract;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ContractService Class
 * 
 * Provides database operations for Contract entities.
 * Handles contract creation, validation, and queries for lease information.
 * Prevents double-booking through database constraints and application logic.
 */
public class ContractService {

    /**
     * Retrieves all contracts from the database
     * 
     * @return List of Contract objects
     */
    public static List<Contract> getAllContracts() {
        List<Contract> contracts = new ArrayList<>();
        String query = "SELECT c.*, s.name as student_name, r.room_number, b.name as building_name " +
                      "FROM Contracts c " +
                      "JOIN Students s ON c.student_id = s.student_id " +
                      "JOIN Rooms r ON c.room_id = r.room_id " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "ORDER BY c.start_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Contract contract = mapResultSetToContract(rs);
                contracts.add(contract);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching contracts: " + e.getMessage());
        }
        return contracts;
    }

    /**
     * Retrieves a contract by ID
     * 
     * @param contractId the contract ID
     * @return Contract object or null if not found
     */
    public static Contract getContractById(int contractId) {
        String query = "SELECT c.*, s.name as student_name, r.room_number, b.name as building_name " +
                      "FROM Contracts c " +
                      "JOIN Students s ON c.student_id = s.student_id " +
                      "JOIN Rooms r ON c.room_id = r.room_id " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "WHERE c.contract_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, contractId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToContract(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching contract: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves contract for a specific student
     * 
     * @param studentId the student ID
     * @return Contract object if student has active contract, null otherwise
     */
    public static Contract getStudentContract(int studentId) {
        String query = "SELECT c.*, s.name as student_name, r.room_number, b.name as building_name " +
                      "FROM Contracts c " +
                      "JOIN Students s ON c.student_id = s.student_id " +
                      "JOIN Rooms r ON c.room_id = r.room_id " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "WHERE c.student_id = ? " +
                      "AND CURDATE() BETWEEN c.start_date AND c.end_date";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToContract(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student contract: " + e.getMessage());
        }
        return null;
    }

    /**
     * Gets contracts expiring within 30 days
     * 
     * @return List of contracts expiring soon
     */
    public static List<Contract> getExpiringContracts(int daysUntilExpiry) {
        List<Contract> contracts = new ArrayList<>();
        String query = "SELECT c.*, s.name as student_name, r.room_number, b.name as building_name " +
                      "FROM Contracts c " +
                      "JOIN Students s ON c.student_id = s.student_id " +
                      "JOIN Rooms r ON c.room_id = r.room_id " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "WHERE c.end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                      "ORDER BY c.end_date ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, daysUntilExpiry);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Contract contract = mapResultSetToContract(rs);
                    contracts.add(contract);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching expiring contracts: " + e.getMessage());
        }
        return contracts;
    }

    /**
     * Adds a new contract (assigns student to room)
     * Validates date range and checks for room availability
     * 
     * @param contract the Contract object to add
     * @return true if successful, false if validation fails
     */
    public static boolean addContract(Contract contract) {
        // Validate date range
        if (!contract.isValidDateRange()) {
            System.err.println("Invalid date range: end date must be after start date");
            return false;
        }

        // Check if room is available for the date range
        if (!RoomService.isRoomAvailableForDates(contract.getRoomId(),
                contract.getStartDate().toString(),
                contract.getEndDate().toString())) {
            System.err.println("Room is already booked for the requested date range");
            return false;
        }

        String query = "INSERT INTO Contracts (student_id, room_id, start_date, end_date, monthly_rent) " +
                      "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, contract.getStudentId());
            pstmt.setInt(2, contract.getRoomId());
            pstmt.setDate(3, java.sql.Date.valueOf(contract.getStartDate()));
            pstmt.setDate(4, java.sql.Date.valueOf(contract.getEndDate()));
            pstmt.setDouble(5, contract.getMonthlyRent());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Contract created successfully!");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding contract: " + e.getMessage());
            if (e.getMessage().contains("double-booking")) {
                System.err.println("Double-booking error: Room is already assigned for this date range");
            }
        }
        return false;
    }

    /**
     * Updates an existing contract
     * 
     * @param contract the Contract object with updated data
     * @return true if successful, false otherwise
     */
    public static boolean updateContract(Contract contract) {
        // Validate date range
        if (!contract.isValidDateRange()) {
            System.err.println("Invalid date range: end date must be after start date");
            return false;
        }

        String query = "UPDATE Contracts SET student_id = ?, room_id = ?, start_date = ?, " +
                      "end_date = ?, monthly_rent = ? WHERE contract_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, contract.getStudentId());
            pstmt.setInt(2, contract.getRoomId());
            pstmt.setDate(3, java.sql.Date.valueOf(contract.getStartDate()));
            pstmt.setDate(4, java.sql.Date.valueOf(contract.getEndDate()));
            pstmt.setDouble(5, contract.getMonthlyRent());
            pstmt.setInt(6, contract.getContractId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating contract: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a contract
     * 
     * @param contractId the ID of the contract to delete
     * @return true if successful, false otherwise
     */
    public static boolean deleteContract(int contractId) {
        String query = "DELETE FROM Contracts WHERE contract_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, contractId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting contract: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets all active contracts (currently valid)
     * 
     * @return List of active contracts
     */
    public static List<Contract> getActiveContracts() {
        List<Contract> contracts = new ArrayList<>();
        String query = "SELECT c.*, s.name as student_name, r.room_number, b.name as building_name " +
                      "FROM Contracts c " +
                      "JOIN Students s ON c.student_id = s.student_id " +
                      "JOIN Rooms r ON c.room_id = r.room_id " +
                      "JOIN Buildings b ON r.building_id = b.building_id " +
                      "WHERE CURDATE() BETWEEN c.start_date AND c.end_date " +
                      "ORDER BY c.start_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Contract contract = mapResultSetToContract(rs);
                contracts.add(contract);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching active contracts: " + e.getMessage());
        }
        return contracts;
    }

    /**
     * Maps a ResultSet row to a Contract object
     * 
     * @param rs ResultSet containing contract data
     * @return Contract object
     */
    private static Contract mapResultSetToContract(ResultSet rs) throws SQLException {
        Contract contract = new Contract(
            rs.getInt("contract_id"),
            rs.getInt("student_id"),
            rs.getInt("room_id"),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate(),
            rs.getDouble("monthly_rent")
        );
        contract.setStudentName(rs.getString("student_name"));
        contract.setRoomNumber(rs.getString("room_number"));
        contract.setBuildingName(rs.getString("building_name"));
        return contract;
    }
}
