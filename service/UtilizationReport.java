package service;
 
public final class UtilizationReport {
    private UtilizationReport() { }
 
    public static final class SectionUtilization {
        public final int subject;
        public final int section;
        public final int count;
        public final int capacity;
        public final double percent;
 
        public SectionUtilization(int subject, int section, int count, int capacity) {
            this.subject = subject;
            this.section = section;
            this.count = count;
            this.capacity = capacity;
            this.percent = capacity == 0 ? 0.0 : 100.0 * count / capacity;
        }
 
        public String label() { return EnrollmentService.label(subject, section); }
    }
 
    public static int totalEnrolled(int[][] count) {
        int total = 0;
        for (int s = 0; s < count.length; s++) {
            for (int c = 0; c < count[s].length; c++) total += count[s][c];
        }
        return total;
    }
 
    public static int totalCapacity(int[][] capacity) {
        return totalEnrolled(capacity);
    }
 
    public static SectionUtilization[] buildRows(int[][] count, int[][] capacity) {
        int n = 0;
        for (int s = 0; s < count.length; s++) n += count[s].length;
        SectionUtilization[] rows = new SectionUtilization[n];
        int k = 0;
        for (int s = 0; s < count.length; s++) {
            for (int c = 0; c < count[s].length; c++) {
                rows[k++] = new SectionUtilization(s, c, count[s][c], capacity[s][c]);
            }
        }
        return rows;
    }
 
    public static void bubbleSortDescending(SectionUtilization[] rows) {
        for (int pass = 0; pass < rows.length - 1; pass++) {
            boolean swapped = false;
            for (int i = 0; i < rows.length - 1 - pass; i++) {
                if (rows[i].percent < rows[i + 1].percent) {
                    SectionUtilization tmp = rows[i];
                    rows[i] = rows[i + 1];
                    rows[i + 1] = tmp;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
    }
 
    public static SectionUtilization[] rank(int[][] count, int[][] capacity) {
        SectionUtilization[] rows = buildRows(count, capacity);
        bubbleSortDescending(rows);
        return rows;
    }
 
    public static String format(int[][] count, int[][] capacity) {
        StringBuilder sb = new StringBuilder();
        SectionUtilization[] rows = rank(count, capacity);
        for (int i = 0; i < rows.length; i++) {
            sb.append(String.format("%d. %-10s %d/%d  %.0f%%%n", i + 1, rows[i].label(), rows[i].count, rows[i].capacity, rows[i].percent));
        }
        sb.append("Total: ").append(totalEnrolled(count)).append('/').append(totalCapacity(capacity));
        return sb.toString();
    }
}