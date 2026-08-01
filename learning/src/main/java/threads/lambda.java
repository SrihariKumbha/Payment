package threads;

public class lambda {
    public static void main(String[] args){
        Thread t1 = new Thread(()->{
            for(int i=0;i<10;i++){
                System.out.println(Thread.currentThread().getName()+":"+i);
            }
        });
        t1.start();
    }
}
