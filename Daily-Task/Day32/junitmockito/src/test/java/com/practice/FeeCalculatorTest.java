package com.practice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class FeeCalculatorTest {

    FeeCalculator calculator = new FeeCalculator();

    // 1. Normal test
    @Test
    @DisplayName("Calculate fee for normal credits")
    void shouldCalculateNormalFee() {

        int actual = calculator.calculateFee(5);

        assertEquals(2500, actual);
    }

    // 2. Minimum boundary
    @Test
    @DisplayName("Calculate fee for minimum credits")
    void shouldCalculateMinimumFee() {

        assertEquals(500, calculator.calculateFee(1));
    }

    // 3. Maximum boundary
    @Test
    @DisplayName("Calculate fee for maximum credits")
    void shouldCalculateMaximumFee() {

        assertEquals(15000, calculator.calculateFee(30));
    }

    // 4. Exception for zero credits
    @Test
    @DisplayName("Throw exception for zero credits")
    void shouldThrowExceptionForZeroCredits() {

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> calculator.calculateFee(0)
        );

        assertEquals(
            "Credits must be between 1 and 30",
            exception.getMessage()
        );
    }

    // 5. Exception for credits above maximum
    @Test
    @DisplayName("Throw exception for credits above maximum")
    void shouldThrowExceptionForInvalidCredits() {

        assertThrows(
            IllegalArgumentException.class,
            () -> calculator.calculateFee(31)
        );
    }

    // 6. Parameterized test with 10 cases
    @ParameterizedTest
    @DisplayName("Calculate fee for different credit values")
    @CsvSource({
        "1, 500",
        "2, 1000",
        "3, 1500",
        "5, 2500",
        "8, 4000",
        "10, 5000",
        "15, 7500",
        "20, 10000",
        "25, 12500",
        "30, 15000"
    })
    void shouldCalculateFeeForMultipleCreditValues(
            int credits, int expectedFee) {

        int actual = calculator.calculateFee(credits);

        assertEquals(expectedFee, actual);
    }
}
