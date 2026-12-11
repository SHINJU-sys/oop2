package ui;
 
import service.EnrollmentService;
import service.InputValidator;
import service.InvalidInputException;
import service.SimulationResult;
import service.SimulationRunner;
 
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.concurrent.ExecutionException;
 
public class SimulationPanel extends JPanel {
    private final EnrollmentService service;
    private final Runnable onChange;
    private final JTextField opsField = new JTextField("600", 6);
    private final JButton runButton = new JButton("Run simulation");
    private final JButton cancelButton = new JButton("Cancel (interrupt)");
    private final JLabel status = new JLabel("Idle.");
    private final JTextArea output = new JTextArea(16, 60);
    private volatile SimulationRunner activeRunner;
 
    public SimulationPanel(EnrollmentService service, Runnable onChange) {
        this.service = service;
        this.onChange = onChange;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Total operations:"));
        top.add(opsField);
        top.add(runButton);
        top.add(cancelButton);
        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(status, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);
        output.setEditable(false);
        add(new JScrollPane(output), BorderLayout.CENTER);
        cancelButton.setEnabled(false);
 
        runButton.addActionListener(e -> start());
        cancelButton.addActionListener(e -> {
            SimulationRunner r = activeRunner;
            if (r != null) {
                r.cancel();
                status.setText("Cancel requested - interrupting workers...");
            }
        });
    }
 
    private void start() {
        final int total;
        try {
            total = InputValidator.parseBoundedInt("Total operations", opsField.getText(), 0, 1_000_000);
        } catch (InvalidInputException ex) {
            status.setForeground(new Color(170, 0, 0));
            status.setText("Invalid input: " + ex.getMessage());
            return;
        }
        status.setForeground(Color.DARK_GRAY);
        status.setText("Running 3 workers...");
        runButton.setEnabled(false);
        cancelButton.setEnabled(true);
        output.setText("");
        final SimulationRunner runner = new SimulationRunner(service, total, System.nanoTime(), 20);
        activeRunner = runner;
 
        new SwingWorker<SimulationResult, Void>() {
            @Override
            protected SimulationResult doInBackground() {
                return runner.run();
            }
 
            @Override
            protected void done() {
                activeRunner = null;
                runButton.setEnabled(true);
                cancelButton.setEnabled(false);
                try {
                    showResult(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    status.setForeground(new Color(170, 0, 0));
                    status.setText("Simulation failed: " + ex.getCause());
                }
                onChange.run();
            }
        }.execute();
    }
 
    public void showResult(SimulationResult result) {
        output.setText(result.toText());
        output.setCaretPosition(0);
        status.setForeground(result.violations.isEmpty() ? new Color(0, 110, 0) : new Color(170, 0, 0));
        status.setText((result.cancelled ? "Cancelled. " : "Done. ") + result.totalValid() + " valid, "
                + result.totalRejected() + " rejected.");
    }
 
    public JTextField getOpsField() { return opsField; }
    public JButton getRunButton() { return runButton; }
}