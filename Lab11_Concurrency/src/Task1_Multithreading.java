public class Task1_Multithreading {

    // Thread 1: using the Runnable interface - prints numbers 1 to 10
    static class NumberPrinter implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[Numbers] " + i);
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    // Thread 2: extending the Thread class - prints squares 1 to 10
    static class SquarePrinter extends Thread {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[Squares] " + i + "^2 = " + (i * i));
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new Thread(new NumberPrinter(), "NumberThread");
        Thread t2 = new SquarePrinter();
        t2.setName("SquareThread");

        t1.start();
        t2.start();

        // wait for both to finish
        t1.join();
        t2.join();

        System.out.println("Both threads finished.");
    }
}