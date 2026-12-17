package com.hcl.studentapi.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Locale;
import java.util.Set;

public class ValidDepartmentValidator implements ConstraintValidator<ValidDepartment, String> {

    private static final Set<String> ALLOWED_DEPARTMENTS = Set.of(
            "CSE", "IT", "ECE", "EEE", "MECH", "CIVIL"
    );

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            // Let @NotBlank report empty/null department values without duplicate errors
            return true;
        }
        return ALLOWED_DEPARTMENTS.contains(value.trim().toUpperCase(Locale.ROOT));
    }
}
