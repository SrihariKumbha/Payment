package threads;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class FairnessLocking {
    private final Lock lock=new ReentrantLock(true);
    public void accessResource(){
        lock.lock();
        try{
        System.out.println(Thread.currentThread().getName()+" accessResource");
        Thread.sleep(1000);
        }
        catch(InterruptedException e){
            System.out.println("interrupted");
            Thread.interrupted();
        }
        finally{
            lock.unlock();
            System.out.println(Thread.currentThread().getName()+" lock released");
        }

    }

    public static void main(String[] args) throws InterruptedException {
        FairnessLocking f=new FairnessLocking();
        Runnable task=new Runnable(){
        public void run(){
           f.accessResource();
        }
        };
        Thread t1=new Thread(task);
        Thread.sleep(30);
        Thread t2=new Thread(task);
        Thread.sleep(30);
        Thread t3=new Thread(task);

        t1.start();
        t2.start();
        t3.start();
    }

}
