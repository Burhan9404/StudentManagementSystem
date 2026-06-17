package com.sms.ui;

import com.sms.exception.ValidationException;
import com.sms.model.Student;
import com.sms.model.User;
import com.sms.service.StudentService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class DashboardFrame extends BaseFrame {
    private final User loggedInUser;
    private final StudentService studentService;
    private JTextField idField;
    private JTextField regNoField;
    private JTextField nameField;
    private JTextField fatherNameField;
    private JTextField departmentField;
    private JTextField semesterField;
    private JTextField sectionField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextArea addressArea;
    private JTextField searchField;
    private JLabel totalStudentsLabel;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    public DashboardFrame(User loggedInUser) {
        super("Student Management System - Dashboard");
        this.loggedInUser = loggedInUser;
        this.studentService = new StudentService();
        buildUI();
        applyCommonSettings(1120, 700);
        loadStudents();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(lightColor);
        mainPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createFormPanel(), BorderLayout.WEST);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel header = createCardPanel();
        header.setLayout(new BorderLayout());
        JLabel title = createTitleLabel("Student Management Dashboard");
        totalStudentsLabel = new JLabel("Total Students: 0 | Logged in as: " + loggedInUser.getDisplayName());
        totalStudentsLabel.setForeground(new Color(90, 90, 90));
        JButton logoutButton = createButton("Logout", e -> logout());
        header.add(title, BorderLayout.WEST);
        header.add(totalStudentsLabel, BorderLayout.CENTER);
        header.add(logoutButton, BorderLayout.EAST);
        return header;
    }

    private JPanel createFormPanel() {
        JPanel panel = createCardPanel();
        panel.setLayout(new GridBagLayout());
        panel.setPreferredSize(new Dimension(360, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(createTitleLabel("Student Form"), gbc);

        idField = new JTextField();
        idField.setEditable(false);
        regNoField = new JTextField();
        nameField = new JTextField();
        fatherNameField = new JTextField();
        departmentField = new JTextField();
        semesterField = new JTextField();
        sectionField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        addressArea = new JTextArea(3, 18);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);

        addLabelAndField(panel, gbc, 1, "ID", idField);
        addLabelAndField(panel, gbc, 2, "Reg No *", regNoField);
        addLabelAndField(panel, gbc, 3, "Name *", nameField);
        addLabelAndField(panel, gbc, 4, "Father Name *", fatherNameField);
        addLabelAndField(panel, gbc, 5, "Department *", departmentField);
        addLabelAndField(panel, gbc, 6, "Semester 1-8 *", semesterField);
        addLabelAndField(panel, gbc, 7, "Section *", sectionField);
        addLabelAndField(panel, gbc, 8, "Email *", emailField);
        addLabelAndField(panel, gbc, 9, "Phone *", phoneField);

        gbc.gridy = 10;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Address"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(addressArea), gbc);

        JPanel buttonPanel = new JPanel(new java.awt.GridLayout(2, 2, 8, 8));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(createButton("Add", e -> addStudent()));
        buttonPanel.add(createButton("Update", e -> updateStudent()));
        buttonPanel.add(createButton("Delete", e -> deleteStudent()));
        buttonPanel.add(createButton("Clear", e -> clearForm()));

        gbc.gridy = 11;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = createCardPanel();
        panel.setLayout(new BorderLayout(8, 8));

        JPanel searchPanel = new JPanel(new BorderLayout(8, 8));
        searchPanel.setBackground(Color.WHITE);
        searchField = new JTextField();
        JButton searchButton = createButton("Search", e -> searchStudents());
        JButton refreshButton = createButton("View All / Refresh", e -> loadStudents());
        searchPanel.add(new JLabel("Search by Reg No, Name, Department or Semester:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(new java.awt.GridLayout(1, 2, 6, 6));
        searchButtons.setBackground(Color.WHITE);
        searchButtons.add(searchButton);
        searchButtons.add(refreshButton);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        tableModel = new DefaultTableModel(new Object[]{
                "ID", "Reg No", "Name", "Father Name", "Department", "Semester", "Section", "Email", "Phone", "Address"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(24);
        studentTable.getTableHeader().setReorderingAllowed(false);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        return panel;
    }

    private void addLabelAndField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(labelText), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void addStudent() {
        // Add button flow: read form, validate through service, save, then refresh table.
        try {
            Student student = getStudentFromForm(false);
            if (studentService.addStudent(student)) {
                showMessage("Success", "Student record added successfully.", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadStudents();
            }
        } catch (ValidationException ex) {
            showMessage("Validation Error", ex.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showMessage("Database Error", ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudent() {
        try {
            Student student = getStudentFromForm(true);
            if (studentService.updateStudent(student)) {
                showMessage("Success", "Student record updated successfully.", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadStudents();
            }
        } catch (ValidationException ex) {
            showMessage("Validation Error", ex.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showMessage("Database Error", ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent() {
        try {
            int id = parseId();
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this student record?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION && studentService.deleteStudent(id)) {
                showMessage("Success", "Student record deleted successfully.", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadStudents();
            }
        } catch (ValidationException ex) {
            showMessage("Validation Error", ex.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showMessage("Database Error", ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchStudents() {
        try {
            List<Student> students = studentService.searchStudents(searchField.getText());
            populateTable(students);
        } catch (ValidationException ex) {
            showMessage("Validation Error", ex.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showMessage("Database Error", ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStudents() {
        try {
            populateTable(studentService.getAllStudents());
            totalStudentsLabel.setText("Total Students: " + studentService.getTotalStudents()
                    + " | Logged in as: " + loggedInUser.getDisplayName());
        } catch (SQLException ex) {
            showMessage("Database Error", ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateTable(List<Student> students) {
        // JTable is refreshed from the latest student list after CRUD/search operations.
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getId(), s.getRegNo(), s.getName(), s.getFatherName(), s.getDepartment(),
                    s.getSemester(), s.getSection(), s.getEmail(), s.getPhone(), s.getAddress()
            });
        }
    }

    private Student getStudentFromForm(boolean includeId) throws ValidationException {
        int semester;
        try {
            semester = Integer.parseInt(semesterField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("Semester must be a number between 1 and 8.");
        }

        Student student = new Student(
                regNoField.getText().trim(),
                nameField.getText().trim(),
                fatherNameField.getText().trim(),
                departmentField.getText().trim(),
                semester,
                sectionField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                addressArea.getText().trim()
        );
        if (includeId) {
            student.setId(parseId());
        }
        return student;
    }

    private int parseId() throws ValidationException {
        try {
            return Integer.parseInt(idField.getText().trim());
        } catch (Exception ex) {
            throw new ValidationException("Please select a student record from the table first.");
        }
    }

    private void fillFormFromSelectedRow() {
        int row = studentTable.getSelectedRow();
        if (row >= 0) {
            idField.setText(tableModel.getValueAt(row, 0).toString());
            regNoField.setText(tableModel.getValueAt(row, 1).toString());
            nameField.setText(tableModel.getValueAt(row, 2).toString());
            fatherNameField.setText(tableModel.getValueAt(row, 3).toString());
            departmentField.setText(tableModel.getValueAt(row, 4).toString());
            semesterField.setText(tableModel.getValueAt(row, 5).toString());
            sectionField.setText(tableModel.getValueAt(row, 6).toString());
            emailField.setText(tableModel.getValueAt(row, 7).toString());
            phoneField.setText(tableModel.getValueAt(row, 8).toString());
            addressArea.setText(tableModel.getValueAt(row, 9) == null ? "" : tableModel.getValueAt(row, 9).toString());
        }
    }

    private void clearForm() {
        idField.setText("");
        regNoField.setText("");
        nameField.setText("");
        fatherNameField.setText("");
        departmentField.setText("");
        semesterField.setText("");
        sectionField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressArea.setText("");
        searchField.setText("");
        studentTable.clearSelection();
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}
