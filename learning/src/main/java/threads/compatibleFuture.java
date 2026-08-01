package threads;

import java.awt.desktop.SystemEventListener;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

// problems with future
//chaining
//blocking

public class compatibleFuture {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        CompletableFuture<Integer> completableFuture =
                CompletableFuture.supplyAsync(()-> 10).
                thenApply(x -> x*x).
                        thenApply(sum -> sum+10);
        System.out.println(completableFuture.get());

        CompletableFuture<Integer> completableFuture2 =
                CompletableFuture.supplyAsync(()-> 10).
                        thenApply(x -> x*x).
                        thenApply(sum -> sum+10);
        System.out.println(completableFuture2.get());

        CompletableFuture<Void> cf2 = CompletableFuture.supplyAsync(()-> 10).
                thenAccept(x -> System.out.println(x*x*x));

        CompletableFuture <Void> cf3 = CompletableFuture.supplyAsync(()-> 10).
                thenRun(()->  System.out.println("Done"));

        CompletableFuture<Void> combine = completableFuture
                .thenCombine(completableFuture2, (x, y) -> x + y)
                .thenAccept(result -> System.out.println("combine "+result));
    }

}
