public class Philosopher extends Thread {
    public final Table table;
    public final int leftFork, rightFork;
    public final int philosopherId;
    private final Main.SolutionMode mode;

    public Philosopher(int id, Table table, Main.SolutionMode mode) {
        this.philosopherId = id;
        this.table = table;
        this.mode = mode;
        this.rightFork = id;
        this.leftFork = (id + 1) % 5;
        start();
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                System.out.println("Philosopher " + philosopherId + " is thinking " + (i + 1) + " times");
                Thread.sleep((long) (Math.random() * 100));

                mode.pickForks(this, table);

                System.out.println("Philosopher " + philosopherId + " is EATING " + (i + 1) + " times");
                Thread.sleep((long) (Math.random() * 100));

                mode.putForks(this, table);
            }
            System.out.println("--- Philosopher " + philosopherId + " FINISHED ---");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}