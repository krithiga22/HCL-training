package Day17.IDE.src;


public class NullPointerDemo {

    public static void main(String[] args) {

        String name = null;

        displayName(name);
    }

    public static void displayName(String name) {

            if (name != null) {
            System.out.println("Name length: " + name.length());
        } else {
            System.out.println("Name is not available");
        }

    }
}
