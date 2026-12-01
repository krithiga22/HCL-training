package Day14.DateTimeAPI.src;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
public class SubscriptionCalculator {    public static void main(String[] args) {
        // 1. LOCALDATE - SUBSCRIPTION DETAILS
        System.out.println("===== SUBSCRIPTION DETAILS =====");
        LocalDate purchaseDate =
                LocalDate.of(2026, 12, 1);
        int subscriptionDays = 30;
        int graceDays = 5;
        LocalDate expiryDate =
                purchaseDate.plusDays(subscriptionDays);
        LocalDate graceEndDate =
                expiryDate.plusDays(graceDays);
        System.out.println("Purchase Date: " + purchaseDate);
        System.out.println("Expiry Date: " + expiryDate);
        System.out.println("Grace Period End: " + graceEndDate);
        // 2. DAYS REMAINING
        System.out.println("\n===== DAYS REMAINING =====");
        LocalDate today =
                LocalDate.of(2026, 12, 20);
        long remainingDays =
                ChronoUnit.DAYS.between(today, expiryDate);
        System.out.println("Today: " + today);
        System.out.println("Days Remaining: " + remainingDays);
        if (today.isBefore(expiryDate)) {
            System.out.println("Subscription is ACTIVE");
        }
        else if (!today.isAfter(graceEndDate)) {
            System.out.println("Subscription is in GRACE PERIOD");
        }
        else {
            System.out.println("Subscription is EXPIRED");
        }
        // 3. PERIOD - DATE DIFFERENCE
        System.out.println("\n===== PERIOD =====");
        LocalDate start =
                LocalDate.of(2026, 1, 1);
        LocalDate end =
                LocalDate.of(2026, 3, 15);
        Period period =
                Period.between(start, end);
        System.out.println("Years: " + period.getYears());
        System.out.println("Months: " + period.getMonths());
        System.out.println("Days: " + period.getDays());
        // 4. DURATION - TIME DIFFERENCE
        System.out.println("\n===== DURATION =====");
        LocalDateTime startTime =
                LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime endTime =
                LocalDateTime.of(2026, 12, 1, 15, 30);
        Duration duration =
                Duration.between(startTime, endTime);
        System.out.println("Hours: " + duration.toHours());
        System.out.println("Minutes: " + duration.toMinutes());
        // 5. DATETIMEFORMATTER
        System.out.println("\n===== DATE FORMATTING =====");
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String formattedDate =
                expiryDate.format(formatter);

        System.out.println("Formatted Expiry: " + formattedDate);

        DateTimeFormatter customFormatter =
                DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

        System.out.println(
                "Custom Format: " + expiryDate.format(customFormatter)
        );
        // 6. ZONEDDATETIME - IST AND UTC
         System.out.println("\n===== TIME ZONE CONVERSION =====");
        ZoneId ist =
                ZoneId.of("Asia/Kolkata");
        ZoneId utc =
                ZoneId.of("UTC");
        ZonedDateTime istTime =
                ZonedDateTime.of(
                    2026, 12, 31,
                    23, 59, 0, 0,
                    ist
                );
        ZonedDateTime utcTime =
                istTime.withZoneSameInstant(utc);
        System.out.println("IST Time: " + istTime);
        System.out.println("UTC Time: " + utcTime);
        // 7. LOCALDATETIME TO ZONEDDATETIME
        System.out.println("\n===== LOCAL TO ZONED =====");
        LocalDateTime localDateTime =
                LocalDateTime.of(2026, 12, 31, 23, 59);
        ZonedDateTime zonedDateTime =
                localDateTime.atZone(ist);
        System.out.println("Local DateTime: " + localDateTime);
        System.out.println("Zoned DateTime: " + zonedDateTime);
        // 8. CHECK SUBSCRIPTION STATUS
        System.out.println("\n===== SUBSCRIPTION STATUS =====");

        LocalDate checkDate =
                LocalDate.of(2027, 1, 3);

        String status;

        if (checkDate.isBefore(expiryDate)) {
            status = "ACTIVE";
        }
        else if (!checkDate.isAfter(graceEndDate)) {
            status = "GRACE PERIOD";
        }
        else {
            status = "EXPIRED";
        }

        System.out.println("Check Date: " + checkDate);
        System.out.println("Status: " + status);
    }
}

