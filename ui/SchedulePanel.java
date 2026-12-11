package ui;
 
import model.Enrollment;
import service.EnrollmentException;
import service.EnrollmentService;
import service.InputValidator;
import service.InvalidInputException;
 
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.List;
 
public class SchedulePanel extends JPanel {
    private final EnrollmentService service;
    private final DefaultTableModel fixtureModel = readOnly("Subject", "Section A (slot, seats)", "Section B (slot, seats)");
    private final DefaultTableModel studentModel = readOnly("Subject", "Section", "Slot", "Status");
    private final JTextField idField = new JTextField(6);
    private final JLabel info = new JLabel("Enter a student ID and press Show.");
    private final JButton showButton = new JButton("Show schedule");
 
    public SchedulePanel(EnrollmentService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
 
        JPanel fixture = new JPanel(new BorderLayout());
        fixture.setBorder(BorderFactory.createTitledBorder("Section schedule (time-slot ids 0-3)"));
        JTable fixtureTable = new JTable(fixtureModel);
        fixtureTable.setPreferredScrollableViewportSize(new java.awt.Dimension(500, 70));
        fixture.add(new JScrollPane(fixtureTable));
 
        JPanel student = new JPanel(new BorderLayout(4, 4));
        student.setBorder(BorderFactory.createTitledBorder("Student schedule"));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel("Student ID:"));
        row.add(idField);
        row.add(showButton);
        JPanel head = new JPanel(new BorderLayout());
        head.add(row, BorderLayout.NORTH);
        head.add(info, BorderLayout.SOUTH);
        student.add(head, BorderLayout.NORTH);
        student.add(new JScrollPane(new JTable(studentModel)), BorderLayout.CENTER);
 
        add(fixture, BorderLayout.NORTH);
        add(student, BorderLayout.CENTER);
 
        showButton.addActionListener(e -> refresh());
        refresh();
    }
 
    private static DefaultTableModel readOnly(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }
 
    public void refresh() {
        int[][] sched = service.snapshotSchedule();
        int[][] cnt = service.snapshotCounts();
        int[][] cap = service.snapshotCapacity();
        fixtureModel.setRowCount(0);
        for (int s = 0; s < sched.length; s++) {
            Object[] row = new Object[1 + sched[s].length];
            row[0] = EnrollmentService.SUBJECT_NAMES[s];
            for (int c = 0; c < sched[s].length; c++) {
                row[1 + c] = "slot " + sched[s][c] + "  (" + cnt[s][c] + "/" + cap[s][c] + ")";
            }
            fixtureModel.addRow(row);
        }
 
        studentModel.setRowCount(0);
        String text = idField.getText();
        if (text.trim().isEmpty()) {
            info.setForeground(Color.DARK_GRAY);
            info.setText("Enter a student ID and press Show.");
            return;
        }
        try {
            int id = InputValidator.parseStudentId(text);
            info.setForeground(Color.DARK_GRAY);
            info.setText(service.describeStudent(id));
            List<Enrollment> list = service.enrollmentsOf(id);
            if (list.isEmpty()) {
                info.setText(info.getText() + " - no enrollments yet");
            }
            for (Enrollment e : list) {
                studentModel.addRow(new Object[]{EnrollmentService.SUBJECT_NAMES[e.getSubject()],
                        (char) ('A' + e.getSection()), sched[e.getSubject()][e.getSection()], e.getStatus()});
            }
        } catch (EnrollmentException | InvalidInputException ex) {
            info.setForeground(new Color(170, 0, 0));
            info.setText(ex.getMessage());
        }
    }
 
    public JTextField getIdField() { return idField; }
    public JButton getShowButton() { return showButton; }
}