package threads;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class InvokeAll {
    public static void main(String[] args) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(10); // No matter what, it will definatly use 10 threds for sure
        try {
            List<Callable<Integer>> jobs = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                final int value = i;
                jobs.add(() -> {
                    System.out.println(Thread.currentThread().getName() + " " + value);
                    return value;
                });
            }
            List<Future<Integer>> tasks = executor.invokeAll(jobs);
            List<Future<Integer>> task2 = executor.invokeAll(jobs);
            for (Future<Integer> task : tasks) {
                System.out.println("Result: " + task.get());
            }
        } catch (java.util.concurrent.ExecutionException e) {
            throw new RuntimeException("A task failed", e);
        } finally {
            executor.shutdown();
        }
    }
}
