import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Task3_ConcurrentDataStructures {

    private static final List<Integer> sharedList = new CopyOnWriteArrayList<>();
    private static final Map<String, Integer> sharedMap = new ConcurrentHashMap<>();

    static class Writer implements Runnable {
        private final int id;

        Writer(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            for (int i = 0; i < 5; i++) {
                int value = id * 100 + i;
                sharedList.add(value);
                sharedMap.put("Writer" + id + "-Key" + i, value);
                System.out.println("Writer-" + id + " added " + value);
            }
        }
    }

    static class Reader implements Runnable {
        private final int id;

        Reader(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            for (int i = 0; i < 5; i++) {
                // iterating while other threads modify: no ConcurrentModificationException
                int sum = 0;
                for (int v : sharedList) {
                    sum += v;
                }
                System.out.println("Reader-" + id + " sees list size = "
                        + sharedList.size() + ", map size = " + sharedMap.size()
                        + ", sum = " + sum);
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread[] threads = new Thread[5];
        threads[0] = new Thread(new Writer(1));
        threads[1] = new Thread(new Writer(2));
        threads[2] = new Thread(new Writer(3));
        threads[3] = new Thread(new Reader(1));
        threads[4] = new Thread(new Reader(2));

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        System.out.println("\nFinal list size: " + sharedList.size() + " (expected 15)");
        System.out.println("Final map size: " + sharedMap.size() + " (expected 15)");
        System.out.println("Final list: " + sharedList);
    }
}