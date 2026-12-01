package sdams.model;

import java.time.LocalDate;
import java.util.Objects;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * A staff member: one line of staff.txt.
 * <p>
 * File format:
 * {@code StaffID|Name|Password|Role|ContactNumber|Gender|Shift|DateHired|Specialization|YearofExperience}
 * <br>{@link #toFileLine()} writes the common fields and asks the subclass for
 * the last two (Template Method): only instructors fill them, others write null.
 *
 * @author Su Simin (TP095292) - shared class, proposed for the common framework
 */
public abstract class Staff extends User {

    private final Role role;
    private final String shift;
    private final LocalDate dateHired;

    /**
     * @param shift     Morning or Noon for officers, null for others
     * @param dateHired date the staff member joined
     */
    protected Staff(String id, String name, String password, Role role, String contactNumber,
            Gender gender, String shift, LocalDate dateHired) {
        super(id, name, password, contactNumber, gender);
        this.role = Objects.requireNonNull(role, "role");
        this.shift = shift;
        this.dateHired = Objects.requireNonNull(dateHired, "dateHired");
    }

    public Role getRole() {
        return role;
    }

    /** @return Morning or Noon for officers, null for others */
    public String getShift() {
        return shift;
    }

    public LocalDate getDateHired() {
        return dateHired;
    }

    /**
     * @return the Specialization field; null unless the subclass has one
     */
    protected Object getSpecializationField() {
        return null;
    }

    /**
     * @return the YearofExperience field; null unless the subclass has one
     */
    protected Object getExperienceField() {
        return null;
    }

    @Override
    public final String toFileLine() {
        return DataFormat.join(getId(), getName(), getPassword(), role, getContactNumber(), getGender(),
                shift, DateUtil.format(dateHired), getSpecializationField(), getExperienceField());
    }
}
