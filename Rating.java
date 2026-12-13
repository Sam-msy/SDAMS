package sdams.model;

import java.time.LocalDate;
import java.util.Objects;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Represents an instructor rating submitted by a student.
 *
 * Stores the student, instructor and class details,
 * rating score, comment and rating date.
 *
 * File format:
 * RatingID|StudentID|InstructorID|ClassID|Rating|Comment|RatingDate
 *
 * @author Shin Thant Naing (TP095262)
 * @author Su Simin (TP095292) 
 */

public class Rating implements FileStorable {

    private final String ratingId;
    private final String studentId;
    private final String instructorId;
    private final String classId;
    private final int score;
    private final String comment;
    private final LocalDate ratingDate;

    /**
     * @param score 1 to 5
     */
    public Rating(String ratingId, String studentId, String instructorId, String classId, int score,
            String comment, LocalDate ratingDate) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating must be 1 to 5 but was " + score);
        }
        this.ratingId = Objects.requireNonNull(ratingId);
        this.studentId = Objects.requireNonNull(studentId);
        this.instructorId = Objects.requireNonNull(instructorId);
        this.classId = Objects.requireNonNull(classId);
        this.score = score;
        this.comment = comment == null ? "" : comment;
        this.ratingDate = Objects.requireNonNull(ratingDate);
    }

    @Override
    public String getId() {
        return ratingId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getInstructorId() {
        return instructorId;
    }

    public String getClassId() {
        return classId;
    }

    public int getScore() {
        return score;
    }

    public String getComment() {
        return comment;
    }

    public LocalDate getRatingDate() {
        return ratingDate;
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(ratingId, studentId, instructorId, classId, score, comment,
                DateUtil.format(ratingDate));
    }
}
