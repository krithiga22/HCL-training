//package Day15.Concurrency.src;
public class SequentialAggregator {
    public static void main(String[] args) throws InterruptedException {

        long startTime = System.currentTimeMillis();
        System.out.println("===== PRICE AGGREGATOR =====");
        // Fetch prices one by one
        String amazon = PriceSupplier.fetchPrice(
                "Amazon", 55000, 2000);
        String flipkart = PriceSupplier.fetchPrice(
                "Flipkart", 53000, 1500);
        String reliance = PriceSupplier.fetchPrice(
                "Reliance Digital", 54000, 1000);
        // Display results
        System.out.println("\n===== SUPPLIER PRICES =====");
        System.out.println(amazon);
        System.out.println(flipkart);
        System.out.println(reliance);
        long endTime = System.currentTimeMillis();
        System.out.println("\nTotal execution time: "
                + (endTime - startTime) + " ms");
    }
}
