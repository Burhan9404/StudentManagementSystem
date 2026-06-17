# Student Management System

**Student Name:** Muhammad Burhan  
**Registration No.:** L1F23BSSE0383  
**Course:** Software Construction & Development  
**Technology:** Java Swing, Core Java, JDBC, MySQL

## Project Description

Student Management System is a desktop-based Java application developed for managing student records in an organized way. The system provides admin login, dashboard, CRUD operations, student search, input validation, exception handling, and report/summary information.

## Main Features

- Admin login system
- Dashboard screen
- Add new student record
- View all student records in JTable
- Update selected student record
- Delete selected student record
- Search by registration number, name, department, or semester
- Input validation for required fields, email, phone, semester, and duplicate registration number
- JDBC-based MySQL database connectivity
- Local storage fallback for demo safety if MySQL is unavailable
- OOP concepts: classes, objects, encapsulation, inheritance, polymorphism, abstraction, constructors, method overloading, and method overriding

## IDE Compatibility

This is a plain Java project and is compatible with:

- Eclipse IDE
- IntelliJ IDEA

Main class:

```text
com.sms.Main
```

## Project Structure

```text
StudentManagementSystem_Eclipse_IntelliJ_Final/
├── src/                  Java source code
├── database/             MySQL database SQL file
├── docs/                 Documentation report DOCX/PDF
├── screenshots/          Project screenshots
├── lib/                  Optional MySQL Connector/J folder
├── README.md
├── REQUIREMENTS_CHECKLIST.md
├── TEST_CASES.md
└── .gitignore
```

## Default Login

```text
Username: admin
Password: admin123
```

## Future Enhancements

- Teacher and course management
- Printable PDF reports
- Role-based admin/staff access
- Backup and restore option
- Dashboard charts and analytics
