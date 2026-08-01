package threads;

public class Yeild extends Thread{
    @Override
    public void run() {
        for (int i=0; i<5; i++){
            System.out.println(Thread.currentThread().getName()+" "+i);
            Thread.yield();
        }
        }
    public static void main(String[] args) throws InterruptedException {
        Yeild thread1 = new Yeild();
        Yeild thread2 = new Yeild();
        thread1.start();
        thread2.start();

    }
}
