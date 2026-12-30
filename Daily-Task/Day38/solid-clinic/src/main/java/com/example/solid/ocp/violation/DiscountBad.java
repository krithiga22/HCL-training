package com.example.solid.ocp.violation;

/**
 * OCP VIOLATION:
 * Every time a new discount type (e.g., VIP, STUDENT) is added,
 * we must MODIFY this existing if-else block, risking regressions.
 */
public class DiscountBad {

    public double calculateDiscount(String type, double amount) {
        if ("REGULAR".equalsIgnoreCase(type)) {
            return amount * 0.05;
        } else if ("FESTIVAL".equalsIgnoreCase(type)) {
            return amount * 0.15;
        } else if ("VIP".equalsIgnoreCase(type)) {
            return amount * 0.25;
        }
        return 0;
    }
}
