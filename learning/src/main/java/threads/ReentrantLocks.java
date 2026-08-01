package threads;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLocks {
    private final Lock lock=new ReentrantLock();

    public void outerMethod(){
        lock.lock();
        try{
        System.out.println("outerMethod");
            innerMethod();
        }finally {
            lock.unlock();
        }


    }

    private void innerMethod() {
        lock.lock();
       try{
        System.out.println("innerMethod");}
       finally{
        lock.unlock();
    }}

    public static void main(String[] args) {
        ReentrantLocks re=new ReentrantLocks();
        re.outerMethod();
        }

    }
