package sdams.model.enums;

/**
 * Role column of staff.txt. Decides which dashboard opens after login.
 *
 * @author Su Simin (TP095292) - shared enum, proposed for the common framework
 */
public enum Role implements FileValue {
    ADMIN("Admin", "Admin"),
    INSTRUCTOR("Instructor", "Instructor"),
    FACILITIES_OFFICER("Facilities Officer", "Facilities Officer"),
    ATTENDANCE_OFFICER("Attendance Officer", "Attendance Officer"),
    MANAGER("Manager", "Manager");

    private final String fileValue;
    private final String displayName;

    Role(String fileValue, String displayName) {
        this.fileValue = fileValue;
        this.displayName = displayName;
    }

    @Override
    public String getFileValue() {
        return fileValue;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the display name so that combo boxes and tables show readable text.
     */
    @Override
    public String toString() {
        return displayName;
    }
}
