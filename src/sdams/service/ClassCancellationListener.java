package sdams.service;

/**
 * Called when an instructor cancels a class, so the module that owns the
 * bookings can cancel and refund them (Observer pattern).
 * <p>
 * The Instructor module depends only on this interface, never on the Student
 * module's classes. At integration the Student module's BookingService
 * implements it and is passed to
 * {@link ClassScheduleService#setCancellationListener(ClassCancellationListener)}.
 *
 * @author Su Simin (TP095292)
 */
public interface ClassCancellationListener {

    /**
     * Cancels and refunds every active booking of a cancelled class.
     *
     * @param classId the cancelled class
     * @return the number of bookings that were cancelled
     */
    int onClassCancelled(String classId);
}
