package Day18.src;

public class ExceptionDebugging {

    public static void main(String[] args) {

        // Error 1: Null Pointer
        String name = null;// changing name as "krithiga"
        System.out.println(name.length());

        // Error 2: Bad Array Index
        int[] numbers = {10, 20, 30};
        System.out.println(numbers[5]);// within range[0-2]

        // Error 3: Wrong Type Casting
        Object value = "Hello";
        Integer number = (Integer) value;// String cannot be cast to Integer value;
        System.out.println(number);
    }
}

