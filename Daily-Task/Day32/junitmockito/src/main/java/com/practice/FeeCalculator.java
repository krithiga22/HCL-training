package com.practice;

public class FeeCalculator {

    public int calculateFee(int credits) {

        if (credits < 1 || credits > 30) {
            throw new IllegalArgumentException(
                "Credits must be between 1 and 30"
            );
        }

        return credits * 500;
    }
}
