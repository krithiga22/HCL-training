
# Java Date & Time API – Hands-on

## Overview
Practiced Java 21 Date & Time API by developing a
Subscription Calculator to calculate expiry dates,
remaining days, grace periods and timezone conversions.

## Concepts Covered

### 1. LocalDate
- Represents date without time or timezone.
- of() – Creates a specific date.
- plusDays() – Adds days to a date.
- isBefore() / isAfter() – Compares dates.

### 2. LocalDateTime
- Represents date and time without timezone.
- Used for appointments and event scheduling.
- of() – Creates date and time.

### 3. ZonedDateTime
- Represents date, time and timezone.
- ZoneId.of() – Specifies a timezone.
- withZoneSameInstant() – Converts between timezones
  while maintaining the same instant.

### 4. Period
- Represents date-based differences.
- Calculates years, months and days.
- Period.between() – Finds the difference between dates.

### 5. Duration
- Represents time-based differences.
- Calculates hours, minutes and seconds.
- Duration.between() – Finds the time difference.

### 6. DateTimeFormatter
- Formats dates into readable patterns.
- ofPattern() – Defines a custom date format.
- format() – Converts a date into a formatted string.

### 7. ChronoUnit
- Used to calculate differences between dates.
- ChronoUnit.DAYS.between() – Calculates remaining days.

### 8. Timezone Conversion
- IST – Asia/Kolkata (UTC+05:30).
- UTC – Coordinated Universal Time.
- Used ZonedDateTime for IST/UTC conversion.

## Project Structure

DateTimeHandsOn/
├── bin/
└── src/
    └── SubscriptionCalculator.java

## Execution Commands

Compile:
javac -d bin src\*.java

Run:
java -cp bin SubscriptionCalculator

## Practical Implementation

Developed a Subscription Calculator that:
- Calculates subscription expiry dates.
- Calculates remaining subscription days.
- Adds a grace period of 5 days.
- Checks ACTIVE, GRACE PERIOD and EXPIRED status.
- Calculates date differences using Period.
- Calculates time differences using Duration.
- Formats dates using DateTimeFormatter.
- Converts subscription expiry time from IST to UTC.
- Converts LocalDateTime into ZonedDateTime.

## Key Learning Outcome

Learned how to work with modern Java Date & Time
API to handle date calculations, time differences,
date formatting and timezone conversions
effectively in backend applications.
