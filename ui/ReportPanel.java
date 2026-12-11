package ui;
 
import service.EnrollmentService;
import service.UtilizationReport;
import service.UtilizationReport.SectionUtilization;
 
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.List;
 
public class ReportPanel extends JPanel {
    private final EnrollmentService service;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Rank", "Section", "Enrolled", "Capacity", "Utilization"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JLabel totals = new JLabel(" ");
    private final JLabel invariant = new JLabel(" ");
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton checkButton = new JButton("Check invariants");
 
    public ReportPanel(EnrollmentService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(refreshButton);
        buttons.add(checkButton);
        JPanel south = new JPanel(new BorderLayout());
        south.add(totals, BorderLayout.NORTH);
        south.add(invariant, BorderLayout.SOUTH);
        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
 
        refreshButton.addActionListener(e -> refresh());
        checkButton.addActionListener(e -> checkInvariants());
        refresh();
    }
 
    public void refresh() {
        int[][] counts = service.snapshotCounts();
        int[][] caps = service.snapshotCapacity();
        SectionUtilization[] ranked = UtilizationReport.rank(counts, caps);
        model.setRowCount(0);
        for (int i = 0; i < ranked.length; i++) {
            SectionUtilization r = ranked[i];
            model.addRow(new Object[]{i + 1, r.label(), r.count, r.capacity, String.format("%.0f%%", r.percent)});
        }
        totals.setText("Total seats used: " + UtilizationReport.totalEnrolled(counts)
                + " / " + UtilizationReport.totalCapacity(caps));
    }
 
    private void checkInvariants() {
        List<String> bad = service.checkInvariants();
        if (bad.isEmpty()) {
            invariant.setForeground(new Color(0, 110, 0));
            invariant.setText("Invariants OK: counts match active records, no overbooking, limits and slots respected.");
        } else {
            invariant.setForeground(new Color(170, 0, 0));
            invariant.setText("VIOLATIONS: " + bad);
        }
    }
}