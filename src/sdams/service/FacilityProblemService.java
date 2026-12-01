package sdams.service;

import java.util.List;
import java.util.Optional;
import sdams.exception.ActionNotAllowedException;
import sdams.exception.RecordNotFoundException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.FacilityProblem;
import sdams.model.FileStorable;
import sdams.model.Instructor;
import sdams.model.enums.ProblemStatus;
import sdams.repository.FacilityProblemRepository;
import sdams.service.criteria.ProblemSearchCriteria;
import sdams.util.Validator;

/**
 * Business rules of the "Issue Facility Problem" function. Instructors report
 * problems and may change or delete them only while they are Open.
 *
 * @author Su Simin (TP095292)
 */
public class FacilityProblemService {

    public static final int DESCRIPTION_MIN_LENGTH = 10;
    public static final int DESCRIPTION_MAX_LENGTH = 200;

    private final FacilityProblemRepository problemRepo;

    public FacilityProblemService(FacilityProblemRepository problemRepo) {
        this.problemRepo = problemRepo;
    }

    /**
     * Saves a new problem with status Open.
     *
     * @param instructor the logged-in instructor
     * @param problem    the new problem with ID {@link FileStorable#NEW_ID}
     * @return the saved problem with its real ID
     */
    public FacilityProblem reportProblem(Instructor instructor, FacilityProblem problem) throws SdamsException {
        if (instructor == null || !problem.getReportedBy().equals(instructor.getId())) {
            throw new ActionNotAllowedException("You can only report problems under your own name.");
        }
        validate(problem);
        problem.assignId(problemRepo.nextId());
        problemRepo.add(problem);
        return problem;
    }

    /**
     * Saves changed details of an Open problem.
     *
     * @param instructor the logged-in instructor
     * @param problem    the problem with the same ID and the new details
     * @throws ActionNotAllowedException if it is not Open or not the instructor's
     */
    public void updateProblem(Instructor instructor, FacilityProblem problem) throws SdamsException {
        FacilityProblem existing = findEditable(instructor, problem.getId());
        validate(problem);
        existing.updateDetails(problem.getDescription(), problem.getPriority(), problem.getLocation());
        problemRepo.update(existing);
    }

    /**
     * Deletes an Open problem, e.g. one reported by mistake.
     *
     * @param instructor the logged-in instructor
     * @param problemId  the problem
     */
    public void deleteProblem(Instructor instructor, String problemId) throws SdamsException {
        findEditable(instructor, problemId);
        problemRepo.delete(problemId);
    }

    /**
     * @param instructorId the instructor
     * @return problems reported by the instructor, newest first
     */
    public List<FacilityProblem> getMyProblems(String instructorId) {
        return problemRepo.findByReporter(instructorId);
    }

    /**
     * Quick search by keyword.
     *
     * @return the instructor's matching problems, newest first
     */
    public List<FacilityProblem> search(String instructorId, String keyword) {
        return getMyProblems(instructorId).stream().filter(p -> p.matches(keyword)).toList();
    }

    /**
     * Search with several filters.
     *
     * @return the instructor's matching problems, newest first
     * @throws ValidationException if the date range is reversed
     */
    public List<FacilityProblem> search(String instructorId, ProblemSearchCriteria criteria)
            throws ValidationException {
        if (!criteria.isValidRange()) {
            throw new ValidationException("dateRange", "The From date cannot be after the To date.");
        }
        return getMyProblems(instructorId).stream().filter(criteria::matches).toList();
    }

    /**
     * Lists unresolved problems already reported for a classroom (by anyone),
     * to avoid duplicate reports.
     *
     * @param classroom a classroom number
     * @return the open problems there, newest first
     */
    public List<FacilityProblem> findOpenProblemsAt(int classroom) {
        return problemRepo.findOpenByLocation(classroom);
    }

    /**
     * @param instructorId the instructor
     * @return how many of the instructor's problems are not resolved yet
     */
    public int countOpenProblems(String instructorId) {
        return (int) getMyProblems(instructorId).stream().filter(FacilityProblem::isOpen).count();
    }

    /**
     * @param problemId a problem
     * @return the problem, if it still exists
     */
    public Optional<FacilityProblem> findById(String problemId) {
        return problemRepo.findById(problemId);
    }

    private FacilityProblem findEditable(Instructor instructor, String problemId) throws SdamsException {
        FacilityProblem problem = problemRepo.findById(problemId)
                .orElseThrow(() -> new RecordNotFoundException(problemId));
        if (!problem.getReportedBy().equals(instructor.getId())) {
            throw new ActionNotAllowedException("You can only change problems that you reported.");
        }
        if (problem.getStatus() != ProblemStatus.OPEN) {
            throw new ActionNotAllowedException("Problem " + problemId + " is already "
                    + problem.getStatus().getDisplayName().toLowerCase()
                    + " by the Facilities Officer, so it can no longer be changed.");
        }
        return problem;
    }

    private void validate(FacilityProblem problem) throws ValidationException {
        Validator.requireSelection("priority", "priority", problem.getPriority());
        Validator.requireRange("location", "Classroom number", problem.getLocation(),
                ClassScheduleService.MIN_CLASSROOM, ClassScheduleService.MAX_CLASSROOM);
        String text = Validator.requireText("description", "Description", problem.getDescription(),
                DESCRIPTION_MAX_LENGTH);
        Validator.requireMinLength("description", "Description", text, DESCRIPTION_MIN_LENGTH);
    }
}
