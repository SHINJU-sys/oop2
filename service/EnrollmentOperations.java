package service;
 
import model.Enrollment;
 
public interface EnrollmentOperations {
    Enrollment enroll(int studentId, int subject, int section) throws EnrollmentException;
 
    void drop(int studentId, int subject) throws EnrollmentException;
 
    Enrollment switchSection(int studentId, int subject, int newSection) throws EnrollmentException;
}