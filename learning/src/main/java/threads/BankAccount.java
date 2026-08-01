package threads;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class BankAccount {
    private int balance = 100;
    private final Lock lock = new ReentrantLock();

    public void withdraw(int amount) {
        System.out.println(Thread.currentThread().getName()+"Attempting to withdraw " + amount);

        try {
            if(lock.tryLock(1000, TimeUnit.MILLISECONDS)) {
                if(balance>amount){
                    System.out.println(Thread.currentThread().getName()+"proceeding ");
                    try {
                        Thread.sleep(3000);
                    balance-=amount;
                    System.out.println(Thread.currentThread().getName()+"withdraw completed " + amount);
                }
                catch (InterruptedException e) {
                    System.out.println(Thread.currentThread().getName()+" interrupted ");
                    Thread.currentThread().interrupt();
                    }

                finally{
                        lock.unlock();
                }}
                else {
                    System.out.println(Thread.currentThread().getName()+"insufficient balance ");
                }
        }else  {
            System.out.println(Thread.currentThread().getName()+"Sorry the other thread is still executing  ");
        }
        } catch (InterruptedException e) {
            System.out.println(Thread.currentThread().getName()+" interrupted...... ");
            Thread.currentThread().interrupt();
        }

    }
}
