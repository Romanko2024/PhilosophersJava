import java.util.concurrent.Semaphore;

public class Table {
    private final Semaphore[] forks = new Semaphore[5];
    private final Semaphore waiter = new Semaphore(4);
    private final boolean[] forkInUse = new boolean[5]; // Для MONITOR

    public Table() {
        for (int i = 0; i < 5; i++) {
            forks[i] = new Semaphore(1);
            forkInUse[i] = false;
        }
    }

    //для HIERARCHY, WAITER, TRY_LOCK
    public void getFork(int id) {
        try { 
            forks[id].acquire(); 
        } catch (InterruptedException e) { 
            throw new RuntimeException(e); 
        }
    }

    //для TRY_LOCK
    public boolean tryGetFork(int id) {
        return forks[id].tryAcquire();
    }

    //для HIERARCHY, WAITER, TRY_LOCK
    public void putFork(int id) {
        forks[id].release();
    }

    //для WAITER
    public void askWaiter() {
        try { 
            waiter.acquire(); 
        } catch (InterruptedException e) { 
            throw new RuntimeException(e); 
        }
    }

    //для WAITER
    public void releaseWaiter() {
        waiter.release();
    }

    //для MONITOR
    public synchronized void getBothForks(int left, int right) {
        try {
            while (forkInUse[left] || forkInUse[right]) {
                wait();
            }
            forkInUse[left] = true;
            forkInUse[right] = true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    //для MONITOR
    public synchronized void putBothForks(int left, int right) {
        forkInUse[left] = false;
        forkInUse[right] = false;
        notifyAll();
    }
}