package service;
 
import java.util.ArrayList;
import java.util.List;
 
public class SimulationRunner {
    private static final int WORKERS = 3;
 
    private final EnrollmentService service;
    private final int totalOperations;
    private final long seed;
    private final int maxSleepMs;
    private final Object runnerLock = new Object();
    private Thread[] threads;
    private boolean cancelRequested;
 
    public SimulationRunner(EnrollmentService service, int totalOperations, long seed, int maxSleepMs) {
        if (totalOperations < 0) throw new InvalidInputException("operations must be >= 0");
        this.service = service;
        this.totalOperations = totalOperations;
        this.seed = seed;
        this.maxSleepMs = maxSleepMs;
    }
 
    public SimulationResult run() {
        long begin = System.currentTimeMillis();
        List<Integer> ids = service.studentIds();
        SimulationStats stats = new SimulationStats();
        int base = totalOperations / WORKERS;
        int extra = totalOperations % WORKERS;
        int[] share = new int[WORKERS];
        for (int i = 0; i < WORKERS; i++) share[i] = base + (i < extra ? 1 : 0);
 
        Thread[] local = new Thread[WORKERS];
        local[0] = new ThreadWorker("W-1", new WorkerLogic(service, stats, ids, share[0], seed, maxSleepMs));
        local[1] = new Thread(new RunnableWorker(new WorkerLogic(service, stats, ids, share[1], seed + 1, maxSleepMs)), "W-2");
        local[2] = new ThreadWorker("W-3", new WorkerLogic(service, stats, ids, share[2], seed + 2, maxSleepMs));
 
        List<String> log = new ArrayList<>();
        logStates(log, "before start()", local);
        synchronized (runnerLock) {
            threads = local;
            for (Thread t : local) t.start();
            if (cancelRequested) {
                for (Thread t : local) t.interrupt();
            }
        }
        logStates(log, "just after start()", local);
        try {
            Thread.sleep(5);
            logStates(log, "5 ms later", local);
            for (Thread t : local) t.join();
        } catch (InterruptedException e) {
            cancel();
            for (Thread t : local) {
                try { t.join(); } catch (InterruptedException ignored) {  }
            }
            Thread.currentThread().interrupt();
        }
        logStates(log, "after join()", local);
 
        boolean wasCancelled;
        synchronized (runnerLock) { wasCancelled = cancelRequested; }
        return new SimulationResult(stats.attempted(), stats.successSnapshot(), stats.rejectionSnapshot(),
                wasCancelled, log, service.checkInvariants(), System.currentTimeMillis() - begin);
    }
 
    public void cancel() {
        synchronized (runnerLock) {
            cancelRequested = true;
            if (threads != null) {
                for (Thread t : threads) t.interrupt();
            }
        }
    }
 
    private static void logStates(List<String> log, String phase, Thread[] ts) {
        StringBuilder sb = new StringBuilder("[" + phase + "] ");
        for (Thread t : ts) sb.append(t.getName()).append('=').append(t.getState()).append("  ");
        log.add(sb.toString().trim());
    }
}