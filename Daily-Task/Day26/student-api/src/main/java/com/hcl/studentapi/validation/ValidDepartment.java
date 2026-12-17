package com.hcl.studentapi.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = ValidDepartmentValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDepartment {

    String message() default "Department must be one of: CSE, IT, ECE, EEE, MECH, CIVIL";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
