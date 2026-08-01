package threads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExecutorFramwork {
    public static void main(String[] args){
        ExecutorService executor = Executors.newFixedThreadPool(2);
        for(int i=0;i<5;i++){
            int task = i;
            executor.execute(()-> System.out.println("Current Thread"+Thread.currentThread().getName()+" " +task));
        }
        executor.shutdown();
    }
}
