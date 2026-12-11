package service;
 
import java.util.List;
import java.util.Random;
 
class WorkerLogic {
    private final EnrollmentOperations ops;
    private final SimulationStats stats;
    private final List<Integer> studentIds;
    private final int operations;
    private final long seed;
    private final int maxSleepMs;
 
    WorkerLogic(EnrollmentOperations ops, SimulationStats stats, List<Integer> studentIds,
                int operations, long seed, int maxSleepMs) {
        this.ops = ops;
        this.stats = stats;
        this.studentIds = studentIds;
        this.operations = operations;
        this.seed = seed;
        this.maxSleepMs = maxSleepMs;
    }
 
    void execute() {
        if (studentIds.isEmpty()) return;
        Random rnd = new Random(seed);
        for (int i = 0; i < operations; i++) {
            if (Thread.currentThread().isInterrupted()) break;
            attempt(rnd);
            Thread.yield();
            if (maxSleepMs > 0) {
                try {
                    Thread.sleep(1 + rnd.nextInt(maxSleepMs));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
 
    private void attempt(Random rnd) {
        int id = studentIds.get(rnd.nextInt(studentIds.size()));
        int subject = rnd.nextInt(EnrollmentService.SUBJECTS);
        int section = rnd.nextInt(EnrollmentService.SECTIONS);
        int roll = rnd.nextInt(100);
        stats.recordAttempt();
        try {
            if (roll < 55) {
                ops.enroll(id, subject, section);
                stats.recordSuccess("enroll");
            } else if (roll < 70) {
                ops.drop(id, subject);
                stats.recordSuccess("drop");
            } else {
                ops.switchSection(id, subject, section);
                stats.recordSuccess("switch");
            }
        } catch (EnrollmentException e) {
            stats.recordRejection(e.getClass().getSimpleName());
        } catch (InvalidInputException e) {
            stats.recordRejection("InvalidInputException (e.g. switch to own section)");
        }
    }
}