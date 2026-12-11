package service;
 
import java.util.List;
import java.util.Map;
 
public class SimulationResult {
    public final int attempted;
    public final Map<String, Integer> successes;
    public final Map<String, Integer> rejections;
    public final boolean cancelled;
    public final List<String> stateLog;
    public final List<String> violations;
    public final long millis;
 
    public SimulationResult(int attempted, Map<String, Integer> successes, Map<String, Integer> rejections,
                            boolean cancelled, List<String> stateLog, List<String> violations, long millis) {
        this.attempted = attempted;
        this.successes = successes;
        this.rejections = rejections;
        this.cancelled = cancelled;
        this.stateLog = stateLog;
        this.violations = violations;
        this.millis = millis;
    }
 
    public int totalValid() { return successes.values().stream().mapToInt(Integer::intValue).sum(); }
    public int totalRejected() { return rejections.values().stream().mapToInt(Integer::intValue).sum(); }
 
    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append(cancelled ? "CANCELLED (workers interrupted)" : "COMPLETED").append(" in ").append(millis).append(" ms\n");
        sb.append("Attempted operations: ").append(attempted).append('\n');
        sb.append("Valid operations: ").append(totalValid()).append(' ').append(successes).append('\n');
        sb.append("Rejected operations: ").append(totalRejected()).append('\n');
        if (rejections.isEmpty()) {
            sb.append("  (none)\n");
        } else {
            for (Map.Entry<String, Integer> e : rejections.entrySet()) {
                sb.append("  ").append(e.getKey()).append(": ").append(e.getValue()).append('\n');
            }
        }
        sb.append("Thread states observed:\n");
        for (String s : stateLog) sb.append("  ").append(s).append('\n');
        sb.append(violations.isEmpty() ? "Final invariant check: OK" : "Final invariant check: VIOLATIONS " + violations);
        return sb.toString();
    }
}