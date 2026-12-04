import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Task4_BankSimulation {

    static class BankAccount {
        private int balance;
        // atomic counters used only to verify the final balance
        private final AtomicInteger totalDeposited = new AtomicInteger(0);
        private final AtomicInteger totalWithdrawn = new AtomicInteger(0);

        BankAccount(int initialBalance) {
            this.balance = initialBalance;
        }

        public synchronized void deposit(int amount) {
            balance += amount;
            totalDeposited.addAndGet(amount);
            System.out.println(Thread.currentThread().getName()
                    + " deposited " + amount + " -> balance = " + balance);
        }

        public synchronized boolean withdraw(int amount) {
            if (amount <= balance) {
                balance -= amount;
                totalWithdrawn.addAndGet(amount);
                System.out.println(Thread.currentThread().getName()
                        + " withdrew " + amount + " -> balance = " + balance);
                return true;
            }
            System.out.println(Thread.currentThread().getName()
                    + " FAILED to withdraw " + amount + " (insufficient funds, balance = " + balance + ")");
            return false;
        }

        public synchronized int getBalance() {
            return balance;
        }

        public int getTotalDeposited() {
            return totalDeposited.get();
        }

        public int getTotalWithdrawn() {
            return totalWithdrawn.get();
        }
    }

    static class Client implements Runnable {
        private final BankAccount account;
        private final Random random = new Random();

        Client(BankAccount account) {
            this.account = account;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                int amount = random.nextInt(500) + 1; // 1..500
                if (random.nextBoolean()) {
                    account.deposit(amount);
                } else {
                    account.withdraw(amount);
                }
                try {
                    Thread.sleep(random.nextInt(20));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        final int initialBalance = 1000;
        BankAccount account = new BankAccount(initialBalance);

        int numClients = 5;
        Thread[] clients = new Thread[numClients];
        for (int i = 0; i < numClients; i++) {
            clients[i] = new Thread(new Client(account), "Client-" + (i + 1));
            clients[i].start();
        }
        for (Thread t : clients) {
            t.join();
        }

        int expected = initialBalance + account.getTotalDeposited() - account.getTotalWithdrawn();
        System.out.println("\n----- Summary -----");
        System.out.println("Initial balance : " + initialBalance);
        System.out.println("Total deposited : " + account.getTotalDeposited());
        System.out.println("Total withdrawn : " + account.getTotalWithdrawn());
        System.out.println("Expected balance: " + expected);
        System.out.println("Actual balance  : " + account.getBalance());
        System.out.println(expected == account.getBalance()
                ? "Result: balance is CORRECT (thread-safe)"
                : "Result: MISMATCH (race condition!)");
    }
}