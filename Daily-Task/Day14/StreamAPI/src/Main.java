package Day14.StreamAPI.src;
import java.util.*;
import java.util.stream.Collectors;
public class Main {
    public static void main(String[] args) {

        System.out.println("Sales Analytics Application");

        List<Order> orders = new ArrayList<>();
        // Adding sample orders
        orders.add(new Order(1, "Arun", "Electronics",
                "Laptop", "DELIVERED", 50000));

        orders.add(new Order(2, "Bala", "Clothing",
                "Shirt", "PENDING", 1500));

        orders.add(new Order(3, "Arun", "Electronics",
                "Mouse", "DELIVERED", 1000));

        orders.add(new Order(4, "Priya", "Furniture",
                "Chair", "CANCELLED", 5000));

        orders.add(new Order(5, "Bala", "Clothing",
                "Shoes", "DELIVERED", 3000));

        orders.add(new Order(6, "Kumar", "Electronics",
                "Mobile", "DELIVERED", 20000));

        System.out.println("Total Orders: " + orders.size());

        System.out.println("Orders list created successfully!");
        //Calculate revenue by category
        Map<String, Double> revenueByCategory =
        orders.stream()
        .filter(o -> !o.getStatus().equals("CANCELLED"))
        .collect(Collectors.groupingBy(
            Order::getCategory,
            Collectors.summingDouble(Order::getAmount)
        ));

        revenueByCategory.forEach((category, revenue) ->
            System.out.println(category + " : " + revenue)
        );
        //Find top 3 customers by order value
        Map<String, Double> customerTotals =
        orders.stream()
        .filter(o -> !o.getStatus().equals("CANCELLED"))
        .collect(Collectors.groupingBy(
            Order::getCustomer,
            Collectors.summingDouble(Order::getAmount)
        ));
        customerTotals.entrySet().stream()        
        .sorted(Map.Entry.<String, Double>comparingByValue()
        .reversed()).limit(3).forEach(System.out::println);  
        //Partition orders by status
         Map<Boolean, List<Order>> partition =
        orders.stream()
        .collect(Collectors.partitioningBy(
            o -> o.getStatus().equals("DELIVERED")
        ));  
        Map<String, List<Order>> ordersByStatus =
        orders.stream()
        .collect(Collectors.groupingBy(Order::getStatus));
        //Calculate average basket size
        double averageBasket =
        orders.stream()
            .filter(o -> !o.getStatus().equals("CANCELLED"))
            .mapToDouble(Order::getAmount)
            .average()
            .orElse(0.0);

        System.out.println(averageBasket);
        //Get a comma-separated product list
        String products =
        orders.stream()
            .map(Order::getProduct)
            .distinct()
            .collect(Collectors.joining(", "));

        System.out.println(products);
        }
}
