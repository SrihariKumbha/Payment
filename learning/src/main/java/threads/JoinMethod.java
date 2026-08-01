package threads;


public class JoinMethod extends Thread {
    @Override
    public void run() {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Threads1 threads1 = new Threads1(); // we have crated the thread for another class and that's why it is executing whatever in the run method
        threads1.start();
        threads1.join(); //waits for threads to finish its work

        JoinMethod joinMethod = new JoinMethod();
        joinMethod.start();
        System.out.println("Before Join : "+joinMethod.currentThread().getState());
        joinMethod.join();
        System.out.println("Main thread end");
        System.out.println("After Join : "+joinMethod.getState()); //WHy it is still Runnable

    }}
