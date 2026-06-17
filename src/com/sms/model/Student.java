package com.sms.model;

public class Student extends Person {
    private static final long serialVersionUID = 1L;
    private String regNo;
    private String fatherName;
    private String department;
    private int semester;
    private String section;
    private String address;

    public Student() {
    }

    public Student(String regNo, String name, String fatherName, String department,
                   int semester, String section, String email, String phone, String address) {
        super(0, name, email, phone);
        this.regNo = regNo;
        this.fatherName = fatherName;
        this.department = department;
        this.semester = semester;
        this.section = section;
        this.address = address;
    }

    public Student(int id, String regNo, String name, String fatherName, String department,
                   int semester, String section, String email, String phone, String address) {
        super(id, name, email, phone);
        this.regNo = regNo;
        this.fatherName = fatherName;
        this.department = department;
        this.semester = semester;
        this.section = section;
        this.address = address;
    }

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String getDisplayName() {
        return getRegNo() + " - " + getName();
    }

    @Override
    public String getRole() {
        return "Student";
    }
}
