package sdams.repository;

import java.util.List;
import sdams.model.Rating;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Repository for managing instructor rating records stored in rating.txt.
 *
 * Handles the conversion of rating records between text-file data
 * and Rating objects, and provides retrieval by instructor ID.
 *
 * @author Su Simin (TP095292)
 * @author Shin Thant Naing (TP095262)
 */

public class RatingRepository extends FileRepository<Rating> {

    /** Column names written on the first line of rating.txt. */
    public static final String HEADER = "RatingID|StudentID|InstructorID|ClassID|Rating|Comment|RatingDate";

    public RatingRepository() {
        super(Constants.RATING_FILE, "RT", HEADER);
    }

    @Override
    protected Rating parseLine(String[] f) {
        DataFormat.requireFields(f, 7);
        return new Rating(f[0], f[1], f[2], f[3], Integer.parseInt(f[4]), DataFormat.nullable(f[5]),
                DateUtil.parseDate(f[6]));
    }

    /**
     * @param instructorId an instructor
     * @return every rating the instructor received
     */
    public List<Rating> findByInstructor(String instructorId) {
        return findAll().stream().filter(r -> r.getInstructorId().equals(instructorId)).toList();
    }
}
