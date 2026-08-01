package threads;


/*Your code creates 2 application threads:

main
threads1


run() is executed by the new thread created via start().
NEW = thread object created, not started.
RUNNABLE = ready to run or currently running.
TIMED_WAITING = thread is sleeping/waiting with a timeout.
TERMINATED = run() method completed.
 Thread.sleep() affects only the current thread.*/


public class Threads1 extends Thread {
    @Override
    public void run() {
        System.out.println("Thread1 is running" +Thread.currentThread().getName());
        try {
            Thread.sleep(1000);
            System.out.println("checking after sleep"+Thread.currentThread().getName());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Main method is running "+ Thread.currentThread().getName());
        Threads1 threads1 = new Threads1();
        System.out.println(threads1.getState());
        threads1.start();
        System.out.println(threads1.getState());
        Thread.sleep(800);
        System.out.println(threads1.getState());
        threads1.join(); //waits for threads to finish its work
        System.out.println(threads1.getState());

    }

}
