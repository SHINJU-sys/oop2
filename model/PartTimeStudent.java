package model;
 
public class PartTimeStudent extends Student {
    public static final int MAX_SUBJECTS = 2;
 
    public PartTimeStudent(int id, String name) {
        super(id, name);
    }
 
    public PartTimeStudent(int id) {
        super(id);
    }
 
    @Override
    public int getMaxSubjects() { return MAX_SUBJECTS; }
 
    @Override
    public String toString() { return "Part-time: " + super.toString(); }
}