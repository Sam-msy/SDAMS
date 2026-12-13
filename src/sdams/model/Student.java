package sdams.model;

import java.time.LocalDate;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Represents a student in the Self Defence Academy Management System.
 *
 * Extends User to inherit common user information and stores
 * additional student details such as enrollment date,
 * emergency contact and date of birth.
 *
 * Student records are stored in student.txt.
 *
 * File format:
 * StudentID|Name|Password|ContactNumber|EnrollmentDate|EmergencyContact|DOB|Gender
 *
 * @author Su Simin (TP095292)
 * @author Shin Thant Naing (TP095262)
 */

public class Student extends User {

    private final LocalDate enrollmentDate;
    private final String emergencyContact;
    private final LocalDate dateOfBirth;

    public Student(String id, String name, String password, String contactNumber, LocalDate enrollmentDate,
            String emergencyContact, LocalDate dateOfBirth, Gender gender) {
        super(id, name, password, contactNumber, gender);
        this.enrollmentDate = enrollmentDate;
        this.emergencyContact = emergencyContact;
        this.dateOfBirth = dateOfBirth;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(getId(), getName(), getPassword(), getContactNumber(),
                DateUtil.format(enrollmentDate), emergencyContact, DateUtil.format(dateOfBirth), getGender());
    }

    /**
     * Students log in through student.txt and always have the Student role. The
     * Student module keeps this method when it replaces this placeholder class.
     */
    @Override
    public Role getRole() {
        return Role.STUDENT;
    }
}
