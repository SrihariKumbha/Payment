package Scalar.Threads;


//Dont's




public class Basics implements Runnable{

    public static void main(String[] args) throws InterruptedException {
        Basics basics=new Basics();
        basics.display();
        Thread thread=new Thread(basics);
        Thread thread1=new Thread(basics);
        thread.start();
        Thread.sleep(2000);
        System.out.println(thread.getId());
        thread1.start();
    }
    @Override
    public void run() {
        System.out.println("Thread is running "+Thread.currentThread().getId());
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
