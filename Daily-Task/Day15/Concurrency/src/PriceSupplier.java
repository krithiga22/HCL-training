//package Day15.Concurrency.src;
public class PriceSupplier {
    public static String fetchPrice(String supplier, int price, int delay)
            throws InterruptedException {

        System.out.println(supplier + " is fetching price...");

        Thread.sleep(delay);

        System.out.println(supplier + " responded!");

        return supplier + " : Rs." + price;
    }
}