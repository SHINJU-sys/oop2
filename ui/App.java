package ui;
 
import service.EnrollmentService;
 
import javax.swing.SwingUtilities;
 
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame(EnrollmentService.withSampleStudents()).setVisible(true));
    }
}