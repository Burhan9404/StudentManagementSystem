package com.sms.util;

public final class ValidationUtil {
    // Reusable validation helpers used by login and student forms.
    private ValidationUtil() {
    }

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public static boolean isValidPhone(String phone) {
        if (isEmpty(phone)) {
            return false;
        }
        return phone.matches("^[0-9+\\- ]{7,15}$");
    }

    public static boolean isValidSemester(int semester) {
        return semester >= 1 && semester <= 8;
    }
}
