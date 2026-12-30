package com.example.solid.isp.violation;

/**
 * ISP VIOLATION:
 * One fat interface forces Robot to implement eat() and sleep(),
 * which make no sense for a robot.
 */
public class WorkerBad {

    public interface Worker {
        void work();

        void eat();

        void sleep();
    }

    public static class Robot implements Worker {
        @Override
        public void work() {
            System.out.println("Robot is working.");
        }

        @Override
        public void eat() {
            throw new UnsupportedOperationException("Robots do not eat!");
        }

        @Override
        public void sleep() {
            throw new UnsupportedOperationException("Robots do not sleep!");
        }
    }
}
