package model;
 
import java.util.ArrayList;
import java.util.List;
 
public abstract class Student {
    private final int id;
    private final String name;
    private final ArrayList<Enrollment> enrollments = new ArrayList<>();
 
    protected Student(int id, String name) {
        this.id = id;
        this.name = name;
    }
 
    protected Student(int id) {
        this(id, "Student " + id);
    }
 
    public abstract int getMaxSubjects();
 
    public int getId() { return id; }
    public String getName() { return name; }
 
    public void addEnrollment(Enrollment e) { enrollments.add(e); }
 
    public Enrollment findActive(int subject) {
        for (Enrollment e : enrollments) {
            if (e.isActive() && e.getSubject() == subject) {
                return e;
            }
        }
        return null;
    }
 
    public int activeCount() {
        int n = 0;
        for (Enrollment e : enrollments) {
            if (e.isActive()) n++;
        }
        return n;
    }
 
    public List<Enrollment> getEnrollments() { return enrollments; }
 
    @Override
    public String toString() {
        return name + " (id " + id + ", max " + getMaxSubjects() + " subjects)";
    }
}