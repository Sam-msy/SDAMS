package sdams.model;

import java.time.LocalDate;
import java.util.Objects;
import javax.swing.SwingUtilities;
import sdams.gui.instructor.InstructorDashboardFrame;
import sdams.model.enums.Discipline;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;

/**
 * An instructor: teaches classes, reports facility problems and receives
 * ratings. Stored in staff.txt with Role "Instructor".
 *
 * @author Su Simin (TP095292)
 */
public class Instructor extends Staff {

    private final Discipline specialization;
    private final int yearsOfExperience;

    /**
     * Creates an instructor. The role is always {@link Role#INSTRUCTOR} and
     * instructors have no shift.
     *
     * @param specialization    the martial art the instructor teaches
     * @param yearsOfExperience years of teaching experience
     */
    public Instructor(String id, String name, String password, String contactNumber, Gender gender,
            LocalDate dateHired, Discipline specialization, int yearsOfExperience) {
        super(id, name, password, Role.INSTRUCTOR, contactNumber, gender, null, dateHired);
        this.specialization = Objects.requireNonNull(specialization, "specialization");
        this.yearsOfExperience = Math.max(0, yearsOfExperience);
    }

    public Discipline getSpecialization() {
        return specialization;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    /**
     * An instructor may only schedule classes of their own specialization.
     *
     * @param discipline the class title
     * @return true if allowed
     */
    public boolean canTeach(Discipline discipline) {
        return specialization == discipline;
    }

    @Override
    protected Object getSpecializationField() {
        return specialization;
    }

    @Override
    protected Object getExperienceField() {
        return yearsOfExperience;
    }

    /**
     * Opens the Instructor dashboard on the Swing event thread.
     */
    @Override
    public void openDashboard() {
        SwingUtilities.invokeLater(() -> new InstructorDashboardFrame(this).setVisible(true));
    }
}
