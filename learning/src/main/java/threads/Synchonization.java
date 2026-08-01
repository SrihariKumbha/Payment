package threads;

public class Synchonization {
    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();
        MyThread myThread = new MyThread(counter);
        MyThread myThread2 = new MyThread(counter);
        myThread.start();
        myThread2.start();
        myThread.join();
        myThread2.join();
        System.out.println("Counter: " + counter.getCounter());
    }
}
