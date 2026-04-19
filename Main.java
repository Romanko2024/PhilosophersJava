public class Main {
    public static SolutionMode selectedMode = SolutionMode.HIERARCHY;

    public enum SolutionMode {
        HIERARCHY, //за індексами
        WAITER,    //семофор з 4 допусками
        MONITOR,   // synchronized wait/notify взяття виделок
        TRY_LOCK;  // спроба взяти, при невдачі покласти

        public void pickForks(Philosopher p, Table t) {
            switch (this) {
                case HIERARCHY -> {
                    int first = Math.min(p.leftFork, p.rightFork);
                    int second = Math.max(p.leftFork, p.rightFork);
                    t.getFork(first);
                    t.getFork(second);
                }
                case WAITER -> {
                    t.askWaiter();
                    t.getFork(p.rightFork);
                    t.getFork(p.leftFork);
                }
                case MONITOR -> t.getBothForks(p.leftFork, p.rightFork);
                case TRY_LOCK -> {
                    while (true) {
                        t.getFork(p.rightFork);
                        if (t.tryGetFork(p.leftFork)) return;
                        t.putFork(p.rightFork);
                        try { Thread.sleep((long) (Math.random() * 20)); } 
                        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                    }
                }
            }
        }

        public void putForks(Philosopher p, Table t) {
            switch (this) {
                case MONITOR -> t.putBothForks(p.leftFork, p.rightFork);
                case WAITER -> {
                    t.putFork(p.leftFork);
                    t.putFork(p.rightFork);
                    t.releaseWaiter();
                }
                default -> {
                    t.putFork(p.leftFork);
                    t.putFork(p.rightFork);
                }
            }
        }
    }

    public static void main(String[] args) {
        Table table = new Table();
        System.out.println("_SET_MODE--" + selectedMode);

        for (int i = 0; i < 5; i++) {
            new Philosopher(i, table, selectedMode);
        }
    }
}