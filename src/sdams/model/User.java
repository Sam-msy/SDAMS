package sdams.model;

import java.util.Objects;
import sdams.model.enums.Gender;
import sdams.util.Validator;

/**
 * Common parent of everyone who can log in to SDAMS: staff (staff.txt) and
 * students (student.txt).
 * <p>
 * Each role is a subclass that decides which window opens after login by
 * overriding {@link #openDashboard()}. The login screen just calls
 * {@code user.openDashboard()} and polymorphism picks the right dashboard.
 *
 * @author Su Simin (TP095292) - shared class, proposed for the common framework
 */
public abstract class User implements FileStorable, Searchable {

    private final String id;
    private String name;
    private final String password;
    private String contactNumber;
    private final Gender gender;

    /**
     * @param id            e.g. I004 or S001
     * @param name          full name
     * @param password      login password (stored as the team agreed)
     * @param contactNumber 11 digits without spaces
     * @param gender        M or F
     */
    protected User(String id, String name, String password, String contactNumber, Gender gender) {
        this.id = Objects.requireNonNull(id, "id");
        this.password = Objects.requireNonNull(password, "password");
        this.gender = Objects.requireNonNull(gender, "gender");
        setName(name);
        setContactNumber(contactNumber);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public Gender getGender() {
        return gender;
    }

    /**
     * @param name 1 to 50 characters
     * @throws IllegalArgumentException if the name is blank or too long
     */
    public final void setName(String name) {
        if (name == null || name.isBlank() || name.trim().length() > 50) {
            throw new IllegalArgumentException("Name must be 1 to 50 characters.");
        }
        this.name = name.trim();
    }

    /**
     * @param contactNumber 11 digits without spaces, e.g. 01234596879
     * @throws IllegalArgumentException if the format is wrong
     */
    public final void setContactNumber(String contactNumber) {
        if (contactNumber == null || !Validator.CONTACT.matcher(contactNumber).matches()) {
            throw new IllegalArgumentException("Invalid contact number: " + contactNumber);
        }
        this.contactNumber = contactNumber;
    }

    /**
     * Compares a typed password with the stored one (case-sensitive).
     *
     * @param typedPassword the password typed at login
     * @return true if it is correct
     */
    public boolean checkPassword(String typedPassword) {
        return password.equals(typedPassword);
    }

    /**
     * Opens the main window of this user's role. Every subclass decides which
     * window that is (polymorphism).
     */
    public abstract void openDashboard();

    @Override
    public boolean matches(String keyword) {
        return Searchable.containsAny(keyword, id, name, contactNumber);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof User u && id.equals(u.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
