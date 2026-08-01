package threads;

public class Daemon extends Thread {
    @Override
    public void run() {
        while (true) {
            System.out.println("Hello World");
        }

    }
    public static void main(String[] args) throws InterruptedException {
        System.out.println("main start");
        Daemon thread1 = new Daemon();
        thread1.setDaemon(true);
        Daemon thread2 = new Daemon();
        thread2.setDaemon(true);
        thread1.start();
        thread2.start();
        System.out.println("Main Done");

    }
}
