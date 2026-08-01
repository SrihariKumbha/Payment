package ups;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

/**
 * LeetCode 1195 - Fizz Buzz Multithreaded
 *
 * Class API expected by LeetCode:
 *  public FizzBuzz(int n) { ... }
 *  public void fizz(Runnable printFizz) throws InterruptedException { ... }
 *  public void buzz(Runnable printBuzz) throws InterruptedException { ... }
 *  public void fizzbuzz(Runnable printFizzBuzz) throws InterruptedException { ... }
 *  public void number(IntConsumer printNumber) throws InterruptedException { ... }
 */
public class Ups {
    private final int n;
    private final AtomicInteger current = new AtomicInteger(1);

    private final Semaphore semNum = new Semaphore(1);
    private final Semaphore semFizz = new Semaphore(0);
    private final Semaphore semBuzz = new Semaphore(0);
    private final Semaphore semFizzBuzz = new Semaphore(0);

    public Ups(int n) {
        this.n = n;
    }

    // printFizz.run() outputs "fizz".
    public void fizz(Runnable printFizz) throws InterruptedException {
        while (true) {
            semFizz.acquire();

            int cur = current.get();
            // exit condition
            if (cur > n) {
                // allow others to finish if needed
                semNum.release();
                break;
            }

            // print "fizz"
            printFizz.run();

            // move to next number and allow number() to proceed
            current.incrementAndGet();
            semNum.release();
        }
    }

    // printBuzz.run() outputs "buzz".
    public void buzz(Runnable printBuzz) throws InterruptedException {
        while (true) {
            semBuzz.acquire();

            int cur = current.get();
            if (cur > n) {
                semNum.release();
                break;
            }

            // print "buzz"
            printBuzz.run();

            current.incrementAndGet();
            semNum.release();
        }
    }

    // printFizzBuzz.run() outputs "fizzbuzz".
    public void fizzbuzz(Runnable printFizzBuzz) throws InterruptedException {
        while (true) {
            semFizzBuzz.acquire();

            int cur = current.get();
            if (cur > n) {
                semNum.release();
                break;
            }

            // print "fizzbuzz"
            printFizzBuzz.run();

            current.incrementAndGet();
            semNum.release();
        }
    }

    // printNumber.accept(x) outputs "x", where x is an integer.
    public void number(IntConsumer printNumber) throws InterruptedException {
        while (true) {
            semNum.acquire();

            int cur = current.get();
            if (cur > n) {
                // finished: wake up other threads so they can exit their acquire() calls
                semFizz.release();
                semBuzz.release();
                semFizzBuzz.release();
                break;
            }

            // decide who should handle this number
            if (cur % 3 == 0 && cur % 5 == 0) {
                semFizzBuzz.release();
            } else if (cur % 3 == 0) {
                semFizz.release();
            } else if (cur % 5 == 0) {
                semBuzz.release();
            } else {
                // print number directly
                printNumber.accept(cur);
                // advance
                current.incrementAndGet();
                // allow next number handling
                semNum.release();
            }
        }
    }

    // --- optional main to test locally ---
    public static void main(String[] args) throws InterruptedException {
        final int N = 15;
        Ups fizzBuzz = new Ups(N);

        Thread tFizz = new Thread(() -> {
            try {
                fizzBuzz.fizz(() -> System.out.print("fizz "));
            } catch (InterruptedException ignored) {}
        });

        Thread tBuzz = new Thread(() -> {
            try {
                fizzBuzz.buzz(() -> System.out.print("buzz "));
            } catch (InterruptedException ignored) {}
        });

        Thread tFizzBuzz = new Thread(() -> {
            try {
                fizzBuzz.fizzbuzz(() -> System.out.print("fizzbuzz "));
            } catch (InterruptedException ignored) {}
        });

        Thread tNumber = new Thread(() -> {
            try {
                fizzBuzz.number((x) -> System.out.print(x + " "));
            } catch (InterruptedException ignored) {}
        });

        // Start threads
        tFizz.start();
        tBuzz.start();
        tFizzBuzz.start();
        tNumber.start();

        // Wait for them to finish
        tFizz.join();
        tBuzz.join();
        tFizzBuzz.join();
        tNumber.join();

        System.out.println("\nDone");
    }
}

