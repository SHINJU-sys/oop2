package ui;
 
import service.EnrollmentService;
 
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import java.awt.Dimension;
 
public class MainFrame extends JFrame {
    private final EnrollmentService service;
    private final JTabbedPane tabs = new JTabbedPane();
    private final EnrollmentPanel enrollmentPanel;
    private final SchedulePanel schedulePanel;
    private final ReportPanel reportPanel;
    private final SimulationPanel simulationPanel;
 
    public MainFrame(EnrollmentService service) {
        super("University Enrollment and Section Switching - Team 05");
        this.service = service;
        enrollmentPanel = new EnrollmentPanel(service, this::refreshAll);
        schedulePanel = new SchedulePanel(service);
        reportPanel = new ReportPanel(service);
        simulationPanel = new SimulationPanel(service, this::refreshAll);
 
        tabs.addTab("Enrollment", enrollmentPanel);
        tabs.addTab("Schedule", schedulePanel);
        tabs.addTab("Report", reportPanel);
        tabs.addTab("Simulation", simulationPanel);
        add(tabs);
 
        JMenuBar bar = new JMenuBar();
        JMenu data = new JMenu("Data");
        JMenuItem reset = new JMenuItem("Reset sample data");
        reset.addActionListener(e -> {
            service.reset();
            refreshAll();
        });
        data.add(reset);
        bar.add(data);
        setJMenuBar(bar);
 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(760, 520));
        pack();
        setLocationRelativeTo(null);
    }
 
    public void refreshAll() {
        schedulePanel.refresh();
        reportPanel.refresh();
    }
 
    public EnrollmentService getService() { return service; }
    public JTabbedPane getTabs() { return tabs; }
    public EnrollmentPanel getEnrollmentPanel() { return enrollmentPanel; }
    public SchedulePanel getSchedulePanel() { return schedulePanel; }
    public ReportPanel getReportPanel() { return reportPanel; }
    public SimulationPanel getSimulationPanel() { return simulationPanel; }
}