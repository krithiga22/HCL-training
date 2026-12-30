package com.example.solid.ocp.refactored;

/**
 * OCP REFACTORED:
 * DiscountCalculator is CLOSED for modification.
 * To add a new discount (e.g., StudentDiscount), create a new class
 * implementing DiscountPolicy without changing existing code.
 */
public class DiscountGood {

    public interface DiscountPolicy {
        double calculate(double amount);
    }

    public static class RegularDiscount implements DiscountPolicy {
        @Override
        public double calculate(double amount) {
            return amount * 0.05;
        }
    }

    public static class FestivalDiscount implements DiscountPolicy {
        @Override
        public double calculate(double amount) {
            return amount * 0.15;
        }
    }

    public static class VipDiscount implements DiscountPolicy {
        @Override
        public double calculate(double amount) {
            return amount * 0.25;
        }
    }

    public static class DiscountCalculator {
        public double calculate(DiscountPolicy policy, double amount) {
            return policy.calculate(amount);
        }
    }
}
