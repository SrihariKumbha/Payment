package threads;

public class MainThread {
    public static void main(String[] args) {
        BankAccount sbi= new BankAccount();
                Runnable task = new Runnable() {
                    @Override
                    public void run() {
                        sbi.withdraw(50);
                    }
                };
        Thread thread1 = new Thread(task);
        Thread thread2 = new Thread(task);
        thread1.start();
        thread2.start();
        thread2.interrupt();
    }
}
