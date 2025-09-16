package com.reliaquest.api.validation;

public class InputValidationUtil {

    public static void validateInput(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be null or empty");
        }
    }

    public static void validateEmployeeData(String name, int salary, int age, String title) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee name must not be null or empty");
        }
        if (salary <= 0) {
            throw new IllegalArgumentException("Employee salary must be greater than zero");
        }
        if (age < 16) {
            throw new IllegalArgumentException("Employee age must be greater than 16");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee title must not be null or empty");
        }
    }
}
