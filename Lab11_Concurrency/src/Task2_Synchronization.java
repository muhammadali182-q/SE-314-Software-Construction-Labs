public class Task2_Synchronization {

    static class Counter {
        private int count = 0;

        // synchronized: only one thread can run this at a time -> no race condition
        public synchronized void increment() {
            count++;
        }

        public int getCount() {
            return count;
        }
    }

    static class IncrementTask implements Runnable {
        private final Counter counter;

        IncrementTask(Counter counter) {
            this.counter = counter;
        }

        @Override
        public void run() {
            for (int i = 0; i < 100; i++) {
                counter.increment();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();

        Thread t1 = new Thread(new IncrementTask(counter), "Thread-1");
        Thread t2 = new Thread(new IncrementTask(counter), "Thread-2");
        Thread t3 = new Thread(new IncrementTask(counter), "Thread-3");

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("Final counter value: " + counter.getCount()); // 300
    }
}