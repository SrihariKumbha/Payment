package threads;

public class Counter {
    int counter = 0;

/*    public synchronized void increment() {
        counter++;
    }*/

    public  void increment() {
        synchronized  (this) {
        counter++;
    }
    }

    public int getCounter() {
        return counter;
    }
}
