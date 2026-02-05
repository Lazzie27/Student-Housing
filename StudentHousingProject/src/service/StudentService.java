package service;

import db.DatabaseConnection;
import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentService Class
 * 
 * Provides database operations for Student entities.
 * Handles CRUD operations and queries for students.
 */
public class StudentService {

    /**
     * Retrieves all students from the database
     * 
     * @return List of Student objects
     */
    public static List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM Students ORDER BY name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Student student = mapResultSetToStudent(rs);
                students.add(student);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Retrieves a student by ID
     * 
     * @param studentId the student ID
     * @return Student object or null if not found
     */
    public static Student getStudentById(int studentId) {
        String query = "SELECT * FROM Students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves students on the waitlist (no active contract)
     * 
     * @return List of students without contracts
     */
    public static List<Student> getWaitlistStudents() {
        List<Student> students = new ArrayList<>();
        String query = "SELECT DISTINCT s.* FROM Students s " +
                      "LEFT JOIN Contracts c ON s.student_id = c.student_id " +
                      "WHERE c.contract_id IS NULL " +
                      "ORDER BY s.name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Student student = mapResultSetToStudent(rs);
                students.add(student);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching waitlist: " + e.getMessage());
        }
        return students;
    }

    /**
     * Adds a new student to the database
     * 
     * @param student the Student object to add
     * @return true if successful, false otherwise
     */
    public static boolean addStudent(Student student) {
        String query = "INSERT INTO Students (name, email, phone, course, max_budget) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setString(3, student.getPhone());
            pstmt.setString(4, student.getCourse());
            pstmt.setDouble(5, student.getMaxBudget());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates an existing student
     * 
     * @param student the Student object with updated data
     * @return true if successful, false otherwise
     */
    public static boolean updateStudent(Student student) {
        String query = "UPDATE Students SET name = ?, email = ?, phone = ?, course = ?, max_budget = ? WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setString(3, student.getPhone());
            pstmt.setString(4, student.getCourse());
            pstmt.setDouble(5, student.getMaxBudget());
            pstmt.setInt(6, student.getStudentId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a student from the database
     * 
     * @param studentId the ID of the student to delete
     * @return true if successful, false otherwise
     */
    public static boolean deleteStudent(int studentId) {
        String query = "DELETE FROM Students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, studentId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets students over budget (monthly rent > max budget)
     * 
     * @return List of students exceeding their budget
     */
    public static List<Student> getStudentsOverBudget() {
        List<Student> students = new ArrayList<>();
        String query = "SELECT DISTINCT s.* FROM Students s " +
                      "JOIN Contracts c ON s.student_id = c.student_id " +
                      "WHERE c.monthly_rent > s.max_budget";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Student student = mapResultSetToStudent(rs);
                students.add(student);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching over-budget students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Maps a ResultSet row to a Student object
     * 
     * @param rs ResultSet containing student data
     * @return Student object
     */
    private static Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        return new Student(
            rs.getInt("student_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("course"),
            rs.getDouble("max_budget")
        );
    }
}
