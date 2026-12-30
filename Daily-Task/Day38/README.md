# Day 38 – SOLID Principles  + Design Pattern 

## Objective
Practice the **5 SOLID principles** (violation vs. refactored side-by-side) and **4 core design patterns** (**Strategy** with Spring bean `Map`, **Factory**, **Adapter**, and **Builder**) in a clean, minimal, beginner-friendly setup.

## Project Structure
```text
Day38/
├── solid-clinic/                 # Pure Java 21 (no dependencies)
│   ├── pom.xml
│   └── src/main/java/com/example/solid/
│       ├── srp/{violation,refactored}/
│       ├── ocp/{violation,refactored}/
│       ├── lsp/{violation,refactored}/
│       ├── isp/{violation,refactored}/
│       ├── dip/{violation,refactored}/
│       └── SolidClinicMain.java
│
├── pattern-lab/                  # Spring Boot 3.4.4 (console runner, no DB/web/auth)
│   ├── pom.xml
│   └── src/main/java/com/example/payment/
│       ├── model/PaymentModels.java
│       ├── strategy/{PaymentStrategy,Card,Upi,Wallet}PaymentStrategy.java
│       ├── factory/PaymentProviderFactory.java
│       ├── adapter/ThirdPartyGatewayAdapter.java
│       ├── builder/PaymentReceipt.java
│       ├── service/PaymentService.java
│       └── PaymentLabApplication.java
│
├── SOLID_LEARNINGS.md
├── DESIGN_PATTERN_LEARNINGS.md
└── README.md
```

## Prerequisites
- Java 21
- Maven

## How to Build and Run

### Part 1 — SOLID Principles Clinic
```powershell
cd D:\hcl-training\Daily-Task\Day38\solid-clinic
mvn -o compile
java -cp target\classes com.example.solid.SolidClinicMain
```

### Part 2 — Design Pattern Lab (Payment Module)
```powershell
cd D:\hcl-training\Daily-Task\Day38\pattern-lab
mvn -o spring-boot:run
```

## Key Learnings
- See [SOLID_LEARNINGS.md](SOLID_LEARNINGS.md) for all 5 SOLID principles and a comparison table.
- See [DESIGN_PATTERN_LEARNINGS.md](DESIGN_PATTERN_LEARNINGS.md) for Strategy, Spring bean `Map`, Factory, Adapter, Builder, and the full payment flow.
