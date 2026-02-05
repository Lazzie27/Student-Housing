package model;

/**
 * Student Model Class
 * 
 * Represents a student in the housing system.
 * Contains personal information, contact details, course enrollment, and budget constraints.
 */
public class Student {
    private int studentId;
    private String name;
    private String email;
    private String phone;
    private String course;
    private double maxBudget;

    /**
     * Default constructor
     */
    public Student() {
    }

    /**
     * Constructor with parameters (all fields)
     */
    public Student(int studentId, String name, String email, String phone, String course, double maxBudget) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.maxBudget = maxBudget;
    }

    /**
     * Constructor without ID (for creating new students)
     */
    public Student(String name, String email, String phone, String course, double maxBudget) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.maxBudget = maxBudget;
    }

    // Getters and Setters
    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public double getMaxBudget() {
        return maxBudget;
    }

    public void setMaxBudget(double maxBudget) {
        this.maxBudget = maxBudget;
    }

    /**
     * Display student information
     */
    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Email: %s | Phone: %s | Course: %s | Max Budget: R%.2f",
                studentId, name, email, phone, course, maxBudget);
    }
}
