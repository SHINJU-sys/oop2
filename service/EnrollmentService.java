package service;
 
import model.Enrollment;
import model.EnrollmentStatus;
import model.PartTimeStudent;
import model.RegularStudent;
import model.Student;
 
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
 
public class EnrollmentService implements EnrollmentOperations {
    public static final int SUBJECTS = 3;
    public static final int SECTIONS = 2;
    public static final int DEFAULT_CAPACITY = 5;
    public static final int SLOT_COUNT = 4;
    public static final String[] SUBJECT_NAMES = {"CS101", "MATH101", "ENG101"};
 
    public static int[][] defaultSchedule() {
        return new int[][]{{0, 1}, {0, 2}, {3, 1}};
    }
 
    public static String label(int subject, int section) {
        return SUBJECT_NAMES[subject] + "-" + (char) ('A' + section);
    }
 
    private final Object lock = new Object();
    private final int[][] capacity = new int[SUBJECTS][SECTIONS];
    private final int[][] count = new int[SUBJECTS][SECTIONS];
    private final int[][] schedule = new int[SUBJECTS][SECTIONS];
    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private final boolean seedSamples;
 
    public EnrollmentService() {
        this(defaultSchedule(), DEFAULT_CAPACITY, false);
    }
 
    public static EnrollmentService withSampleStudents() {
        return new EnrollmentService(defaultSchedule(), DEFAULT_CAPACITY, true);
    }
 
    public EnrollmentService(int[][] scheduleFixture, int capacityPerSection, boolean seedSamples) {
        if (capacityPerSection <= 0) {
            throw new InvalidInputException("capacity must be positive");
        }
        if (scheduleFixture == null || scheduleFixture.length != SUBJECTS) {
            throw new InvalidInputException("schedule must have " + SUBJECTS + " subjects");
        }
        for (int s = 0; s < SUBJECTS; s++) {
            if (scheduleFixture[s] == null || scheduleFixture[s].length != SECTIONS) {
                throw new InvalidInputException("each subject needs " + SECTIONS + " sections");
            }
            for (int c = 0; c < SECTIONS; c++) {
                int slot = scheduleFixture[s][c];
                if (slot < 0 || slot >= SLOT_COUNT) {
                    throw new InvalidInputException("slot id must be 0-" + (SLOT_COUNT - 1));
                }
                schedule[s][c] = slot;
                capacity[s][c] = capacityPerSection;
            }
        }
        this.seedSamples = seedSamples;
        if (seedSamples) {
            seed();
        }
    }
 
    private void seed() {
        for (int id = 1; id <= 6; id++) students.put(id, new RegularStudent(id));
        for (int id = 7; id <= 10; id++) students.put(id, new PartTimeStudent(id));
    }
 
    public void reset() {
        synchronized (lock) {
            students.clear();
            for (int s = 0; s < SUBJECTS; s++) {
                for (int c = 0; c < SECTIONS; c++) count[s][c] = 0;
            }
            if (seedSamples) seed();
        }
    }
 
    public void addStudent(Student student) {
        synchronized (lock) {
            if (students.containsKey(student.getId())) {
                throw new InvalidInputException("duplicate student id " + student.getId());
            }
            students.put(student.getId(), student);
        }
    }
 
    public List<Integer> studentIds() {
        synchronized (lock) {
            return new ArrayList<>(students.keySet());
        }
    }
 
    public String describeStudent(int studentId) throws StudentNotFoundException {
        synchronized (lock) {
            return requireStudent(studentId).toString();
        }
    }
 
    @Override
    public Enrollment enroll(int studentId, int subject, int section) throws EnrollmentException {
        checkIndex(subject, section);
        synchronized (lock) {
            Student st = requireStudent(studentId);
            if (st.findActive(subject) != null) {
                throw new DuplicateSubjectException(st.getName() + " is already enrolled in " + SUBJECT_NAMES[subject]);
            }
            if (st.activeCount() >= st.getMaxSubjects()) {
                throw new LoadLimitException(st.getName() + " reached the load limit of " + st.getMaxSubjects());
            }
            Enrollment clash = findClash(st, schedule[subject][section], -1);
            if (clash != null) {
                throw new ScheduleConflictException(label(subject, section) + " (slot " + schedule[subject][section]
                        + ") overlaps " + label(clash.getSubject(), clash.getSection()));
            }
            requireSeat(subject, section);
            Enrollment e = new Enrollment(studentId, subject, section);
            st.addEnrollment(e);
            count[subject][section]++;
            return new Enrollment(e);
        }
    }
 
    @Override
    public void drop(int studentId, int subject) throws EnrollmentException {
        checkIndex(subject, 0);
        synchronized (lock) {
            Student st = requireStudent(studentId);
            Enrollment e = st.findActive(subject);
            if (e == null) {
                throw new NotEnrolledException(st.getName() + " is not enrolled in " + SUBJECT_NAMES[subject]);
            }
            e.setStatus(EnrollmentStatus.DROPPED);
            count[subject][e.getSection()]--;
        }
    }
 
    @Override
    public Enrollment switchSection(int studentId, int subject, int newSection) throws EnrollmentException {
        checkIndex(subject, newSection);
        synchronized (lock) {
            Student st = requireStudent(studentId);
            Enrollment old = st.findActive(subject);
            if (old == null) {
                throw new NotEnrolledException(st.getName() + " is not enrolled in " + SUBJECT_NAMES[subject]);
            }
            if (old.getSection() == newSection) {
                throw new InvalidInputException("already in " + label(subject, newSection));
            }
 
            Enrollment clash = findClash(st, schedule[subject][newSection], subject);
            if (clash != null) {
                throw new ScheduleConflictException(label(subject, newSection) + " overlaps "
                        + label(clash.getSubject(), clash.getSection()));
            }
            requireSeat(subject, newSection);
 
            old.setStatus(EnrollmentStatus.SWITCHED);
            count[subject][old.getSection()]--;
            Enrollment fresh = new Enrollment(studentId, subject, newSection);
            st.addEnrollment(fresh);
            count[subject][newSection]++;
            return new Enrollment(fresh);
        }
    }
 
    public int[][] snapshotCounts() {
        synchronized (lock) { return copy(count); }
    }
 
    public int[][] snapshotCapacity() {
        synchronized (lock) { return copy(capacity); }
    }
 
    public int[][] snapshotSchedule() {
        synchronized (lock) { return copy(schedule); }
    }
 
    public List<Enrollment> enrollmentsOf(int studentId) throws StudentNotFoundException {
        synchronized (lock) {
            List<Enrollment> out = new ArrayList<>();
            for (Enrollment e : requireStudent(studentId).getEnrollments()) out.add(new Enrollment(e));
            return out;
        }
    }
 
    public List<String> checkInvariants() {
        synchronized (lock) {
            List<String> bad = new ArrayList<>();
            int[][] actual = new int[SUBJECTS][SECTIONS];
            for (Student st : students.values()) {
                boolean[] slotUsed = new boolean[SLOT_COUNT];
                boolean[] subjectUsed = new boolean[SUBJECTS];
                int active = 0;
                for (Enrollment e : st.getEnrollments()) {
                    if (!e.isActive()) continue;
                    active++;
                    actual[e.getSubject()][e.getSection()]++;
                    if (subjectUsed[e.getSubject()]) bad.add(st.getName() + " has two ACTIVE enrollments in " + SUBJECT_NAMES[e.getSubject()]);
                    subjectUsed[e.getSubject()] = true;
                    int slot = schedule[e.getSubject()][e.getSection()];
                    if (slotUsed[slot]) bad.add(st.getName() + " has overlapping slot " + slot);
                    slotUsed[slot] = true;
                }
                if (active > st.getMaxSubjects()) bad.add(st.getName() + " exceeds load limit: " + active);
            }
            for (int s = 0; s < SUBJECTS; s++) {
                for (int c = 0; c < SECTIONS; c++) {
                    if (count[s][c] != actual[s][c]) bad.add(label(s, c) + " count " + count[s][c] + " != active records " + actual[s][c]);
                    if (count[s][c] > capacity[s][c]) bad.add(label(s, c) + " overbooked: " + count[s][c] + "/" + capacity[s][c]);
                    if (count[s][c] < 0) bad.add(label(s, c) + " negative count");
                }
            }
            return bad;
        }
    }
 
    private Student requireStudent(int id) throws StudentNotFoundException {
        Student st = students.get(id);
        if (st == null) throw new StudentNotFoundException("No student with id " + id);
        return st;
    }
 
    private void requireSeat(int subject, int section) throws SectionFullException {
        if (count[subject][section] >= capacity[subject][section]) {
            throw new SectionFullException(label(subject, section) + " is full ("
                    + count[subject][section] + "/" + capacity[subject][section] + ")");
        }
    }
 
    private Enrollment findClash(Student st, int slot, int ignoreSubject) {
        for (Enrollment e : st.getEnrollments()) {
            if (e.isActive() && e.getSubject() != ignoreSubject && schedule[e.getSubject()][e.getSection()] == slot) {
                return e;
            }
        }
        return null;
    }
 
    private static void checkIndex(int subject, int section) {
        if (subject < 0 || subject >= SUBJECTS) throw new InvalidInputException("subject index out of range: " + subject);
        if (section < 0 || section >= SECTIONS) throw new InvalidInputException("section index out of range: " + section);
    }
 
    private static int[][] copy(int[][] a) {
        int[][] out = new int[a.length][];
        for (int i = 0; i < a.length; i++) out[i] = a[i].clone();
        return out;
    }
}