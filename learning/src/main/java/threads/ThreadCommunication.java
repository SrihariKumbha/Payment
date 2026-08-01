package threads;
class Shared{
    private int data;
   private boolean hasData=false;

   public synchronized void producer(int value){
       while(hasData){
           try {
               wait();
           } catch (InterruptedException e) {
               Thread.currentThread().interrupt();
           }
       }
       System.out.println(Thread.currentThread().getName()+" produced value "+value);
       data =value;
       notify();
       hasData=true;

   }
   public synchronized int consumer(){
       while (!hasData){
           try {
               wait();
           } catch (InterruptedException e) {
               Thread.currentThread().interrupt();
           }
       }
       notify();
       hasData=false;
       System.out.println(Thread.currentThread().getName()+"consumed value "+data);
       return data;
   }
}

class Producer implements Runnable{
    private Shared shared;
    public Producer(Shared shared){
        this.shared=shared;
    }
    @Override
    public void run() {
        for(int i=0;i<10;i++){
        shared.producer(i);
    }
    }
}

class Consumer implements Runnable{
    private Shared shared;
    public Consumer(Shared shared){
        this.shared=shared;
    }
    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            int value = shared.consumer();
        }
    }
}

public class ThreadCommunication {
    public static void main(String[] args) {
        Shared shared=new Shared();
        Producer p=new Producer(shared);
        Consumer c=new Consumer(shared);
        new Thread(p).start();
        new Thread(c).start();

    }
}
