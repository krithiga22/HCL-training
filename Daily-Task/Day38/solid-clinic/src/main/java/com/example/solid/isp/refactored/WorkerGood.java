package com.example.solid.isp.refactored;

/**
 * ISP REFACTORED:
 * Split into small, focused interfaces so classes implement ONLY what they need.
 */
public class WorkerGood {

    public interface Workable {
        void work();
    }

    public interface Eatable {
        void eat();
    }

    public interface Sleepable {
        void sleep();
    }

    public static class HumanWorker implements Workable, Eatable, Sleepable {
        @Override
        public void work() {
            System.out.println("Human is working.");
        }

        @Override
        public void eat() {
            System.out.println("Human is eating lunch.");
        }

        @Override
        public void sleep() {
            System.out.println("Human is sleeping.");
        }
    }

    public static class RobotWorker implements Workable {
        @Override
        public void work() {
            System.out.println("Robot is working continuously.");
        }
    }
}
