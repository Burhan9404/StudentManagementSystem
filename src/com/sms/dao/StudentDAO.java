package com.sms.dao;

import com.sms.db.DatabaseConnection;
import com.sms.model.Student;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO implements CrudDAO<Student> {
    // Main data access class: uses MySQL first and falls back to local storage if needed.
    private final FileStudentDAO fallbackDAO;

    public StudentDAO() {
        this.fallbackDAO = new FileStudentDAO();
    }

    @Override
    public boolean add(Student student) throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return addToDatabase(student);
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.add(student);
    }

    @Override
    public boolean update(Student student) throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return updateInDatabase(student);
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.update(student);
    }

    @Override
    public boolean delete(int id) throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return deleteFromDatabase(id);
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.delete(id);
    }

    @Override
    public List<Student> getAll() throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return getAllFromDatabase();
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.getAll();
    }

    public List<Student> searchStudent(String keyword) throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return searchFromDatabase(keyword);
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.searchStudent(keyword);
    }

    public List<Student> searchStudent(String regNo, int semester) throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return searchFromDatabase(regNo, semester);
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.searchStudent(regNo, semester);
    }

    public boolean isRegNoExists(String regNo) throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return isRegNoExistsInDatabase(regNo);
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.isRegNoExists(regNo);
    }

    public boolean isRegNoExists(String regNo, int excludeId) throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return isRegNoExistsInDatabase(regNo, excludeId);
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.isRegNoExists(regNo, excludeId);
    }

    public int getTotalStudents() throws SQLException {
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                return getTotalStudentsFromDatabase();
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return fallbackDAO.getTotalStudents();
    }

    private boolean addToDatabase(Student student) throws SQLException {
        // PreparedStatement is used to safely insert validated student data.
        String sql = "INSERT INTO students (reg_no, name, father_name, department, semester, section, email, phone, address) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setStudentParameters(ps, student);
            return ps.executeUpdate() > 0;
        }
    }

    private boolean updateInDatabase(Student student) throws SQLException {
        String sql = "UPDATE students SET reg_no=?, name=?, father_name=?, department=?, semester=?, section=?, "
                + "email=?, phone=?, address=? WHERE id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setStudentParameters(ps, student);
            ps.setInt(10, student.getId());
            return ps.executeUpdate() > 0;
        }
    }

    private boolean deleteFromDatabase(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Student> getAllFromDatabase() throws SQLException {
        String sql = "SELECT * FROM students ORDER BY id DESC";
        List<Student> students = new ArrayList<Student>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        }
        return students;
    }

    private List<Student> searchFromDatabase(String keyword) throws SQLException {
        // Search supports registration number, name, department, and semester.
        String sql = "SELECT * FROM students WHERE reg_no LIKE ? OR name LIKE ? OR department LIKE ? "
                + "OR CAST(semester AS CHAR) LIKE ? ORDER BY id DESC";
        List<Student> students = new ArrayList<Student>();
        String searchValue = "%" + keyword + "%";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, searchValue);
            ps.setString(2, searchValue);
            ps.setString(3, searchValue);
            ps.setString(4, searchValue);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    private List<Student> searchFromDatabase(String regNo, int semester) throws SQLException {
        String sql = "SELECT * FROM students WHERE reg_no LIKE ? AND semester=? ORDER BY id DESC";
        List<Student> students = new ArrayList<Student>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + regNo + "%");
            ps.setInt(2, semester);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    private boolean isRegNoExistsInDatabase(String regNo) throws SQLException {
        String sql = "SELECT id FROM students WHERE reg_no=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean isRegNoExistsInDatabase(String regNo, int excludeId) throws SQLException {
        String sql = "SELECT id FROM students WHERE reg_no=? AND id<>?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, regNo);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int getTotalStudentsFromDatabase() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM students";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    private void setStudentParameters(PreparedStatement ps, Student student) throws SQLException {
        ps.setString(1, student.getRegNo());
        ps.setString(2, student.getName());
        ps.setString(3, student.getFatherName());
        ps.setString(4, student.getDepartment());
        ps.setInt(5, student.getSemester());
        ps.setString(6, student.getSection());
        ps.setString(7, student.getEmail());
        ps.setString(8, student.getPhone());
        ps.setString(9, student.getAddress());
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        // Converts database rows into Student objects used by the GUI layer.
        return new Student(
                rs.getInt("id"),
                rs.getString("reg_no"),
                rs.getString("name"),
                rs.getString("father_name"),
                rs.getString("department"),
                rs.getInt("semester"),
                rs.getString("section"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address")
        );
    }
}
