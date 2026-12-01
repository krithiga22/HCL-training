package Day14.StreamAPI.src;
public class Order {

    private int orderId;
    private String customer;
    private String category;
    private String product;
    private String status;
    private double amount;

    // Constructor
    public Order(int orderId, String customer,
                 String category, String product,
                 String status, double amount) {

        this.orderId = orderId;
        this.customer = customer;
        this.category = category;
        this.product = product;
        this.status = status;
        this.amount = amount;
    }

    // Getters
    public int getOrderId() {
        return orderId;
    }

    public String getCustomer() {
        return customer;
    }

    public String getCategory() {
        return category;
    }

    public String getProduct() {
        return product;
    }

    public String getStatus() {
        return status;
    }

    public double getAmount() {
        return amount;
    }
}
