package threads;

public class First {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("sequesntial calls");
        Thread thread=new Thread(()->{
            for(int i=0;i<=100;i++){
            System.out.println("Thread name "+Thread.currentThread().getName());
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }});
        thread.setName("First");
        thread.setPriority(Thread.MAX_PRIORITY);
        thread.getUncaughtExceptionHandler();

        System.out.println("Main thread start "+Thread.currentThread().getName());
        thread.start();
        System.out.println("Main thread end "+Thread.currentThread().getName());
        System.out.println("thread priority:"+thread.getPriority()+"thread name "+Thread.currentThread().getName());
        System.out.println("thread after sleep "+Thread.currentThread().getName());


    }
}
