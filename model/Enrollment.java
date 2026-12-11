package model;
 
public class Enrollment {
    private final int studentId;
    private final int subject;
    private final int section;
    private volatile EnrollmentStatus status;
 
    public Enrollment(int studentId, int subject, int section) {
        this(studentId, subject, section, EnrollmentStatus.ACTIVE);
    }
 
    public Enrollment(int studentId, int subject, int section, EnrollmentStatus status) {
        this.studentId = studentId;
        this.subject = subject;
        this.section = section;
        this.status = status;
    }
 
    public Enrollment(Enrollment other) {
        this(other.studentId, other.subject, other.section, other.status);
    }
 
    public int getStudentId() { return studentId; }
    public int getSubject() { return subject; }
    public int getSection() { return section; }
    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
    public boolean isActive() { return status == EnrollmentStatus.ACTIVE; }
 
    @Override
    public String toString() {
        return "Enrollment[student=" + studentId + ", subject=" + subject
                + ", section=" + section + ", " + status + "]";
    }
}