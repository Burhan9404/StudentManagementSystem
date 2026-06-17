# Manual Test Cases - Student Management System

| Test Case | Input/Action | Expected Result |
|---|---|---|
| Login valid admin | admin / admin123 | Dashboard opens |
| Login invalid user | wrong / wrong | Error message appears |
| Add student valid data | Fill all required fields | Student is added in table |
| Add duplicate reg no | Use existing reg no | Validation message appears |
| Add invalid email | abc | Email validation error appears |
| Add invalid phone | abc | Phone validation error appears |
| Add invalid semester | 9 or text | Semester validation error appears |
| Search student | Enter name/reg no/department/semester | Matching records appear |
| Update student | Select row, edit fields, click Update | Selected record updates |
| Delete student | Select row, click Delete | Selected record is removed |
| Refresh records | Click View All / Refresh | All records are displayed |
| Logout | Click Logout | Login screen opens |
