package Scalar.Threads;

public class Basics1 implements Runnable{
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Main thread started");
        Basics1 basics1=new Basics1();
        Thread thread=new Thread(basics1);
        thread.start();
        Thread.sleep(2000);
        System.out.println("Main thread ended");
    }

    @Override
    public void run() {
        System.out.println("Thread is running");
        try {
            Thread.sleep(1000);
            doSomething();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private void doSomething() throws InterruptedException {
        Thread.sleep(1000);
        System.out.println("doing something");
    }
}
