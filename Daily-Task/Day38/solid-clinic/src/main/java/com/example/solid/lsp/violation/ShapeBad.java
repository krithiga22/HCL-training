package com.example.solid.lsp.violation;

/**
 * LSP VIOLATION:
 * Callers expect Rectangle's width and height to change independently.
 * Square overrides both setters to force width == height, breaking that expectation:
 *   rect.setWidth(5); rect.setHeight(10); -> area expected 50, actual 100!
 */
public class ShapeBad {

    public static class Rectangle {
        protected int width;
        protected int height;

        public void setWidth(int width) {
            this.width = width;
        }

        public void setHeight(int height) {
            this.height = height;
        }

        public int area() {
            return width * height;
        }
    }

    public static class Square extends Rectangle {
        @Override
        public void setWidth(int width) {
            this.width = width;
            this.height = width; // Breaks independent width/height contract
        }

        @Override
        public void setHeight(int height) {
            this.width = height; // Breaks independent width/height contract
            this.height = height;
        }
    }
}
