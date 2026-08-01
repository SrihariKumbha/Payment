package Scalar.Threads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//Each time through the loop, a new Thread object is created and assigned to the thread variable. The previous reference is overwritten, but each thread starts independently with thread.start(). The variable just holds the reference temporarily; the threads themselves run regardless of the variable name or reuse. This works because the thread's lifecycle is managed by the JVM after start() is called.
public class PrintNumbers {
/*    public static void main(String[] args) {
        for(int i=1;i<=10;i++){
           *//* Thread thread=new Thread(new Runnable() {
                @Override
                public void run() {
                    // Empty run method
                    System.out.println("Thread is running"+ Thread.currentThread());
                }
            });*//*

            Thread thread = new Thread(() -> System.out.println("Thread is running" + Thread.currentThread()));
            thread.start();
            System.out.println(i);

        }
    }*/
}


class AnotherApproch implements Runnable{
    int n;
    AnotherApproch(int n){
        this.n=n;
    }

    public static void main(String[] args) {
        ExecutorService executorService= Executors.newFixedThreadPool(5);
        for(int i=1;i<=20;i++){
            executorService.execute(new AnotherApproch(i));
           /* Thread thread=new Thread(new AnotherApproch(i));
            thread.start();*/
        }
    }

    @Override
    public void run() {
        System.out.println("Number to Print "+n+"Thread is running "+ Thread.currentThread().getName());
    }


    public synchronized void display(){
        for(int i=0;i<5;i++){
            try{
                Thread.sleep(1000);
            }catch (InterruptedException e){
                System.out.println("interrupted exception "+e);
            }
            System.out.println("value of i is "+i+"Current thread "+Thread.currentThread().getId());
        }
    }

}



//Basic flow -> create class -> implement runnable -> override run method -> create thread object with class object -> start the thread
//bullet point is -> each thread has its own call stack -> threads share heap memory -> synchronization needed for shared resources -> thread lifecycle management by JVM
//you don't have to call run method, whatever is in run method will be executed then you pass object of that class to thread constructor and call start method on thread object.
