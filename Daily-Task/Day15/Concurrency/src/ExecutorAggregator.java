//package Day15.Concurrency.src;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ExecutorAggregator {
        public static void main(String[] args) throws Exception {
        long startTime = System.currentTimeMillis();
        System.out.println("===== CONCURRENT PRICE AGGREGATOR =====");
        // Step 1: Create a thread pool
        ExecutorService pool =
                Executors.newFixedThreadPool(3);
        try {
            // Step 2: Create Callable tasks
            Callable<String> amazonTask = () ->
                    PriceSupplier.fetchPrice(
                            "Amazon", 55000, 2000);
            Callable<String> flipkartTask = () ->
                    PriceSupplier.fetchPrice(
                            "Flipkart", 53000, 1500);
            Callable<String> relianceTask = () ->
                    PriceSupplier.fetchPrice(
                            "Reliance Digital", 54000, 1000);
            // Step 3: Submit tasks to ExecutorService
            Future<String> amazonFuture =
                    pool.submit(amazonTask);

            Future<String> flipkartFuture =
                    pool.submit(flipkartTask);

            Future<String> relianceFuture =
                    pool.submit(relianceTask);

            // Step 4: Retrieve results

            String amazon = amazonFuture.get();

            String flipkart = flipkartFuture.get();

            String reliance = relianceFuture.get();

            // Step 5: Display results

            System.out.println("\n===== SUPPLIER PRICES =====");

            System.out.println(amazon);
            System.out.println(flipkart);
            System.out.println(reliance);

            long endTime = System.currentTimeMillis();

            System.out.println("\nTotal execution time: "
                    + (endTime - startTime) + " ms");
        } finally {
            // Step 6: Shut down thread pool
            pool.shutdown();
        }
    }
}
