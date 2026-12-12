package sdams.model.enums;

/**
 * How a booked student turned up to a class: on time, late or not at all.
 * The file spelling is the one used in attendance.txt.
 *
 * @author Attendance Officer module
 */
public enum AttendanceStatus implements FileValue {
    PRESENT("Present", "Present"),
    LATE("Late", "Late"),
    ABSENT("Absent", "Absent");

    private final String fileValue;
    private final String displayName;

    AttendanceStatus(String fileValue, String displayName) {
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

    /** @return true for Present and Late: the student came to the class */
    public boolean isAttended() {
        return this != ABSENT;
    }

    /** Returns the display name so combo boxes and tables show readable text. */
    @Override
    public String toString() {
        return displayName;
    }
}
