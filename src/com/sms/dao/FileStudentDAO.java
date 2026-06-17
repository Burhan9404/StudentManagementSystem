package com.sms.dao;

import com.sms.model.Student;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FileStudentDAO implements CrudDAO<Student> {
    // Local fallback keeps CRUD/search usable when MySQL is not installed.
    private final File dataFile;

    public FileStudentDAO() {
        File dir = new File(System.getProperty("user.home"), "StudentManagementSystemData");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.dataFile = new File(dir, "students.dat");
        ensureDefaultData();
    }

    @Override
    public synchronized boolean add(Student student) throws SQLException {
        List<Student> students = readStudents();
        student.setId(nextId(students));
        students.add(student);
        writeStudents(students);
        return true;
    }

    @Override
    public synchronized boolean update(Student student) throws SQLException {
        List<Student> students = readStudents();
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == student.getId()) {
                students.set(i, student);
                writeStudents(students);
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized boolean delete(int id) throws SQLException {
        List<Student> students = readStudents();
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == id) {
                students.remove(i);
                writeStudents(students);
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized List<Student> getAll() throws SQLException {
        List<Student> students = readStudents();
        List<Student> reversed = new ArrayList<Student>();
        for (int i = students.size() - 1; i >= 0; i--) {
            reversed.add(students.get(i));
        }
        return reversed;
    }

    public synchronized List<Student> searchStudent(String keyword) throws SQLException {
        String value = keyword == null ? "" : keyword.toLowerCase();
        List<Student> result = new ArrayList<Student>();
        for (Student s : readStudents()) {
            if (contains(s.getRegNo(), value)
                    || contains(s.getName(), value)
                    || contains(s.getDepartment(), value)
                    || String.valueOf(s.getSemester()).contains(value)) {
                result.add(s);
            }
        }
        return result;
    }

    public synchronized List<Student> searchStudent(String regNo, int semester) throws SQLException {
        String value = regNo == null ? "" : regNo.toLowerCase();
        List<Student> result = new ArrayList<Student>();
        for (Student s : readStudents()) {
            if (contains(s.getRegNo(), value) && s.getSemester() == semester) {
                result.add(s);
            }
        }
        return result;
    }

    public synchronized boolean isRegNoExists(String regNo) throws SQLException {
        for (Student s : readStudents()) {
            if (s.getRegNo().equalsIgnoreCase(regNo)) {
                return true;
            }
        }
        return false;
    }

    public synchronized boolean isRegNoExists(String regNo, int excludeId) throws SQLException {
        for (Student s : readStudents()) {
            if (s.getRegNo().equalsIgnoreCase(regNo) && s.getId() != excludeId) {
                return true;
            }
        }
        return false;
    }

    public synchronized int getTotalStudents() throws SQLException {
        return readStudents().size();
    }

    private boolean contains(String text, String keyword) {
        return text != null && text.toLowerCase().contains(keyword);
    }

    private int nextId(List<Student> students) {
        int max = 0;
        for (Student s : students) {
            if (s.getId() > max) {
                max = s.getId();
            }
        }
        return max + 1;
    }

    @SuppressWarnings("unchecked")
    private List<Student> readStudents() throws SQLException {
        if (!dataFile.exists() || dataFile.length() == 0) {
            return new ArrayList<Student>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(dataFile))) {
            return (List<Student>) in.readObject();
        } catch (EOFException ex) {
            return new ArrayList<Student>();
        } catch (IOException ex) {
            throw new SQLException("Unable to read local student data.", ex);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Unable to load local student data.", ex);
        }
    }

    private void writeStudents(List<Student> students) throws SQLException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(dataFile))) {
            out.writeObject(students);
        } catch (IOException ex) {
            throw new SQLException("Unable to save local student data.", ex);
        }
    }

    private void ensureDefaultData() {
        try {
            // Sample records help demonstrate the dashboard immediately after login.
            if (!dataFile.exists() || dataFile.length() == 0) {
                List<Student> students = new ArrayList<Student>();
                students.add(new Student(1, "L1F23BSSE0383", "Muhammad Burhan", "Muhammad Akram",
                        "BS Software Engineering", 5, "A", "burhan@example.com", "03001234567", "Lahore, Pakistan"));
                students.add(new Student(2, "L1F23BSSE0410", "Ali Hassan", "Hassan Raza",
                        "BS Software Engineering", 5, "A", "ali@example.com", "03007654321", "Lahore, Pakistan"));
                students.add(new Student(3, "L1F23BSCS0220", "Ayesha Khan", "Imran Khan",
                        "BS Computer Science", 3, "B", "ayesha@example.com", "03111234567", "Islamabad, Pakistan"));
                writeStudents(students);
            }
        } catch (SQLException ignored) {
            // Default data is optional; failure here should not stop the application.
        }
    }
}
