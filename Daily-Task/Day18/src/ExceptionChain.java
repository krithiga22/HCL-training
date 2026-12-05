package Day18.src;


public class ExceptionChain {

    public static void main(String[] args) {

        try {
            processData();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void processData() {
        try {
            readData();

        } catch (Exception e) {
            throw new RuntimeException(
                "Data processing failed", e);
        }
    }

    static void readData() {
        String data = null;
        System.out.println(data.length());
    }
}
