package com.example.studentmanagement.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GradeCalculatorTest {

    private GradeCalculator gradeCalculator;

    @BeforeEach
    void setUp() {
        gradeCalculator = new GradeCalculator();
    }

    // --- Task 1: JUnit 5 Unit Tests ---

    @Test
    void shouldReturnGradeAForHighMarks() {
        assertEquals("A", gradeCalculator.calculateGrade(88));
    }

    @Test
    void shouldReturnGradeBForAverageMarks() {
        assertEquals("B", gradeCalculator.calculateGrade(62));
    }

    @Test
    void shouldReturnGradeFForLowMarks() {
        assertEquals("F", gradeCalculator.calculateGrade(35));
    }

    @Test
    void shouldThrowExceptionWhenMarksBelowZero() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> gradeCalculator.calculateGrade(-5)
        );
        assertEquals("Marks must be between 0 and 100, got: -5", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenMarksAboveHundred() {
        assertThrows(
                IllegalArgumentException.class,
                () -> gradeCalculator.calculateGrade(105)
        );
    }

    // --- Task 2: Parameterized Boundary-Value Tests ---

    @ParameterizedTest(name = "Marks {0} should give grade {1}")
    @CsvSource({
            "0, F",
            "49, F",
            "50, B",
            "74, B",
            "75, A",
            "100, A"
    })
    void shouldCalculateExpectedGradeAtBoundaries(int marks, String expectedGrade) {
        assertEquals(expectedGrade, gradeCalculator.calculateGrade(marks));
    }

    @ParameterizedTest(name = "Invalid marks {0} should throw IllegalArgumentException")
    @ValueSource(ints = {-1, -50, 101, 150})
    void shouldRejectInvalidBoundaryMarks(int invalidMarks) {
        assertThrows(
                IllegalArgumentException.class,
                () -> gradeCalculator.calculateGrade(invalidMarks)
        );
    }
}
