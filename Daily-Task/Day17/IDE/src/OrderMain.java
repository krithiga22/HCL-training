package Day17.IDE.src;

public class OrderMain {

    public static void main(String[] args) {

        OrderService service = new OrderService();

        service.processOrders();

        System.out.println("All orders completed!");
    }
}