package service;
 
import java.util.LinkedHashMap;
import java.util.Map;
 
public class SimulationStats {
    private final Map<String, Integer> successes = new LinkedHashMap<>();
    private final Map<String, Integer> rejections = new LinkedHashMap<>();
    private int attempted;
 
    public synchronized void recordAttempt() { attempted++; }
    public synchronized void recordSuccess(String op) { successes.merge(op, 1, Integer::sum); }
    public synchronized void recordRejection(String reason) { rejections.merge(reason, 1, Integer::sum); }
    public synchronized int attempted() { return attempted; }
    public synchronized Map<String, Integer> successSnapshot() { return new LinkedHashMap<>(successes); }
    public synchronized Map<String, Integer> rejectionSnapshot() { return new LinkedHashMap<>(rejections); }
}