package Day15.Concurrency.src;
import java.util.concurrent.CompletableFuture;

public class CompletableFutureAggregator {
    public static void main(String[] args) {
        long startTime = System.currentTimeMillis();
        System.out.println("===== COMPLETABLE FUTURE PRICE AGGREGATOR =====");
        // Step 1: Execute supplier tasks asynchronously
        CompletableFuture<String> amazonFuture =
                CompletableFuture.supplyAsync(() ->
                        fetchSafely("Amazon", 55000, 2000));
        CompletableFuture<String> flipkartFuture =
                CompletableFuture.supplyAsync(() ->
                        fetchSafely("Flipkart", 53000, 1500));
        CompletableFuture<String> relianceFuture =
                CompletableFuture.supplyAsync(() ->
                        fetchSafely("Reliance Digital", 54000, 1000));
        // Step 2: Wait for all tasks
        CompletableFuture<Void> allFutures =
                CompletableFuture.allOf(
                        amazonFuture,
                        flipkartFuture,
                        relianceFuture
                );
        // Step 3: Collect results after all tasks complete
        CompletableFuture<Void> result = allFutures.thenRun(() -> {
            String amazon = amazonFuture.join();
            String flipkart = flipkartFuture.join();
            String reliance = relianceFuture.join();
            System.out.println("\n===== SUPPLIER PRICES =====");
            System.out.println(amazon);
            System.out.println(flipkart);
            System.out.println(reliance);
        });
        // Step 4: Wait for final result
        result.join();
        long endTime = System.currentTimeMillis();
        System.out.println("\nTotal execution time: "
                + (endTime - startTime) + " ms");
    }
    // Step 5: Handle supplier failures
    public static String fetchSafely(
            String supplier, int price, int delay) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return PriceSupplier.fetchPrice(
                        supplier, price, delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }).exceptionally(ex -> {
            System.out.println(
                    supplier + " failed: " + ex.getMessage());
            return supplier + " : Price unavailable";
        }).join();
    }
}

