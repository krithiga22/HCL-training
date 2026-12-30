package com.example.solid.lsp.refactored;

/**
 * LSP REFACTORED:
 * Both Rectangle and Square implement Shape cleanly.
 * Neither subtype violates the contract of its supertype.
 */
public class ShapeGood {

    public interface Shape {
        int area();
    }

    public static class Rectangle implements Shape {
        private final int width;
        private final int height;

        public Rectangle(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override
        public int area() {
            return width * height;
        }
    }

    public static class Square implements Shape {
        private final int side;

        public Square(int side) {
            this.side = side;
        }

        @Override
        public int area() {
            return side * side;
        }
    }
}
