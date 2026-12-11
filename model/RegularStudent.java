package model;
 
public class RegularStudent extends Student {
    public static final int MAX_SUBJECTS = 3;
 
    public RegularStudent(int id, String name) {
        super(id, name);
    }
 
    public RegularStudent(int id) {
        super(id);
    }
 
    @Override
    public int getMaxSubjects() { return MAX_SUBJECTS; }
 
    @Override
    public String toString() { return "Regular: " + super.toString(); }
}