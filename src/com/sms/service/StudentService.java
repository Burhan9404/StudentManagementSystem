package com.sms.service;

import com.sms.dao.StudentDAO;
import com.sms.exception.ValidationException;
import com.sms.model.Student;
import com.sms.util.ValidationUtil;
import java.sql.SQLException;
import java.util.List;

public class StudentService {
    private final StudentDAO studentDAO;

    public StudentService() {
        this.studentDAO = new StudentDAO();
    }

    public boolean addStudent(Student student) throws SQLException, ValidationException {
        // Validation is handled before DAO operations to protect data quality.
        validateStudent(student);
        if (studentDAO.isRegNoExists(student.getRegNo())) {
            throw new ValidationException("Registration number already exists. Please enter a unique registration number.");
        }
        return studentDAO.add(student);
    }

    public boolean updateStudent(Student student) throws SQLException, ValidationException {
        if (student.getId() <= 0) {
            throw new ValidationException("Please select a student record from the table before updating.");
        }
        validateStudent(student);
        if (studentDAO.isRegNoExists(student.getRegNo(), student.getId())) {
            throw new ValidationException("Registration number already exists for another student.");
        }
        return studentDAO.update(student);
    }

    public boolean deleteStudent(int id) throws SQLException, ValidationException {
        if (id <= 0) {
            throw new ValidationException("Please select a student record from the table before deleting.");
        }
        return studentDAO.delete(id);
    }

    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.getAll();
    }

    public List<Student> searchStudents(String keyword) throws SQLException, ValidationException {
        if (ValidationUtil.isEmpty(keyword)) {
            throw new ValidationException("Please enter a search keyword.");
        }
        return studentDAO.searchStudent(keyword.trim());
    }

    public int getTotalStudents() throws SQLException {
        return studentDAO.getTotalStudents();
    }

    private void validateStudent(Student student) throws ValidationException {
        // Central validation for required fields, semester, email, and phone number.
        if (ValidationUtil.isEmpty(student.getRegNo())) {
            throw new ValidationException("Registration number is required.");
        }
        if (ValidationUtil.isEmpty(student.getName())) {
            throw new ValidationException("Student name is required.");
        }
        if (ValidationUtil.isEmpty(student.getFatherName())) {
            throw new ValidationException("Father name is required.");
        }
        if (ValidationUtil.isEmpty(student.getDepartment())) {
            throw new ValidationException("Department is required.");
        }
        if (!ValidationUtil.isValidSemester(student.getSemester())) {
            throw new ValidationException("Semester must be between 1 and 8.");
        }
        if (ValidationUtil.isEmpty(student.getSection())) {
            throw new ValidationException("Section is required.");
        }
        if (!ValidationUtil.isValidEmail(student.getEmail())) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(student.getPhone())) {
            throw new ValidationException("Please enter a valid phone number.");
        }
    }
}
