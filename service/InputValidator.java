package service;
 
public final class InputValidator {
    private InputValidator() { }
 
    public static int parseBoundedInt(String label, String text, int min, int max) {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException(label + " is required");
        }
        int value;
        try {
            value = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " must be a whole number, got \"" + text.trim() + "\"");
        }
        if (value < min || value > max) {
            throw new InvalidInputException(label + " must be between " + min + " and " + max);
        }
        return value;
    }
 
    public static int parseStudentId(String text) {
        return parseBoundedInt("Student ID", text, 1, Integer.MAX_VALUE);
    }
}