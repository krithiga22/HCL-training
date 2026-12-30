package com.example.solid;

import com.example.solid.dip.refactored.OrderServiceGood;
import com.example.solid.dip.violation.OrderServiceBad;
import com.example.solid.isp.refactored.WorkerGood;
import com.example.solid.isp.violation.WorkerBad;
import com.example.solid.lsp.refactored.ShapeGood;
import com.example.solid.lsp.violation.ShapeBad;
import com.example.solid.ocp.refactored.DiscountGood;
import com.example.solid.ocp.violation.DiscountBad;
import com.example.solid.srp.refactored.EmployeeGood;
import com.example.solid.srp.violation.EmployeeBad;

/**
 * Simple runner comparing every SOLID violation vs. its refactored version.
 */
public class SolidClinicMain {

    public static void main(String[] args) {
        System.out.println("=== 1. SRP (Single Responsibility) ===");
        EmployeeBad badEmp = new EmployeeBad("Arun", 50000);
        badEmp.saveToDatabase();
        System.out.println("[Violation] " + badEmp.generateReport());

        EmployeeGood.Employee emp = new EmployeeGood.Employee("Arun", 50000);
        double salary = new EmployeeGood.SalaryCalculator().calculate(emp);
        new EmployeeGood.EmployeeRepository().save(emp);
        System.out.println("[Refactored] " + new EmployeeGood.EmployeeReportGenerator().generate(emp, salary));

        System.out.println("\n=== 2. OCP (Open/Closed) ===");
        DiscountBad badDiscount = new DiscountBad();
        System.out.println("[Violation] Festival discount on 1000: " + badDiscount.calculateDiscount("FESTIVAL", 1000));

        DiscountGood.DiscountCalculator calculator = new DiscountGood.DiscountCalculator();
        System.out.println("[Refactored] Festival discount on 1000: "
                + calculator.calculate(new DiscountGood.FestivalDiscount(), 1000));
        System.out.println("[Refactored] VIP discount on 1000: "
                + calculator.calculate(new DiscountGood.VipDiscount(), 1000));

        System.out.println("\n=== 3. LSP (Liskov Substitution) ===");
        ShapeBad.Rectangle badSquare = new ShapeBad.Square();
        badSquare.setWidth(5);
        badSquare.setHeight(10);
        System.out.println("[Violation] Expected area 50, got: " + badSquare.area());

        ShapeGood.Shape goodRect = new ShapeGood.Rectangle(5, 10);
        ShapeGood.Shape goodSquare = new ShapeGood.Square(5);
        System.out.println("[Refactored] Rectangle area: " + goodRect.area() + ", Square area: " + goodSquare.area());

        System.out.println("\n=== 4. ISP (Interface Segregation) ===");
        WorkerBad.Worker badRobot = new WorkerBad.Robot();
        badRobot.work();
        try {
            badRobot.eat();
        } catch (UnsupportedOperationException ex) {
            System.out.println("[Violation] " + ex.getMessage());
        }

        WorkerGood.Workable robot = new WorkerGood.RobotWorker();
        robot.work();
        WorkerGood.HumanWorker human = new WorkerGood.HumanWorker();
        human.work();
        human.eat();

        System.out.println("\n=== 5. DIP (Dependency Inversion) ===");
        new OrderServiceBad.OrderService().placeOrder("Laptop");
        new OrderServiceGood.OrderService(new OrderServiceGood.EmailSender()).placeOrder("Laptop");
        new OrderServiceGood.OrderService(new OrderServiceGood.SmsSender()).placeOrder("Phone");
    }
}
