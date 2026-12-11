package ui;
 
import service.EnrollmentException;
import service.EnrollmentService;
import service.InputValidator;
import service.InvalidInputException;
 
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
 
public class EnrollmentPanel extends JPanel {
    private final EnrollmentService service;
    private final Runnable onChange;
    private final JTextField idField = new JTextField(6);
    private final JComboBox<String> subjectBox = new JComboBox<>(EnrollmentService.SUBJECT_NAMES);
    private final JComboBox<String> sectionBox = new JComboBox<>(new String[]{"A", "B"});
    private final JButton enrollButton = new JButton("Enroll");
    private final JButton dropButton = new JButton("Drop subject");
    private final JButton switchButton = new JButton("Switch to selected section");
    private final JLabel message = new JLabel(" ");
    private final JTextArea history = new JTextArea(12, 50);
 
    public EnrollmentPanel(EnrollmentService service, Runnable onChange) {
        this.service = service;
        this.onChange = onChange;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
 
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Student ID (1-10 in sample data):"));
        form.add(idField);
        form.add(new JLabel("Subject:"));
        form.add(subjectBox);
        form.add(new JLabel("Section:"));
        form.add(sectionBox);
 
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(enrollButton);
        buttons.add(dropButton);
        buttons.add(switchButton);
 
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.CENTER);
        top.add(message, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
 
        history.setEditable(false);
        add(new JScrollPane(history), BorderLayout.CENTER);
 
        enrollButton.addActionListener(e -> submit("enroll"));
        dropButton.addActionListener(e -> submit("drop"));
        switchButton.addActionListener(e -> submit("switch"));
    }
 
    private void submit(String action) {
        try {
            int id = InputValidator.parseStudentId(idField.getText());
            int subject = subjectBox.getSelectedIndex();
            int section = sectionBox.getSelectedIndex();
            String ok;
            switch (action) {
                case "enroll":
                    service.enroll(id, subject, section);
                    ok = "Student " + id + " enrolled in " + EnrollmentService.label(subject, section);
                    break;
                case "drop":
                    service.drop(id, subject);
                    ok = "Student " + id + " dropped " + EnrollmentService.SUBJECT_NAMES[subject];
                    break;
                default:
                    service.switchSection(id, subject, section);
                    ok = "Student " + id + " switched to " + EnrollmentService.label(subject, section);
                    break;
            }
            show(true, ok);
            onChange.run();
        } catch (EnrollmentException ex) {
            show(false, "Rejected: " + ex.getMessage());
        } catch (InvalidInputException ex) {
            show(false, "Invalid input: " + ex.getMessage());
        }
    }
 
    private void show(boolean good, String text) {
        message.setForeground(good ? new Color(0, 110, 0) : new Color(170, 0, 0));
        message.setText(text);
        history.append((good ? "OK  " : "ERR ") + text + "\n");
    }
 
    public JTextField getIdField() { return idField; }
    public JComboBox<String> getSubjectBox() { return subjectBox; }
    public JComboBox<String> getSectionBox() { return sectionBox; }
    public JButton getEnrollButton() { return enrollButton; }
    public JButton getSwitchButton() { return switchButton; }
}