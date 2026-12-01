# SDAMS – Instructor Module

Author: Su Simin (TP095292)

Self Defence Academy Management System, CT038-3-2-OODJ group assignment.
This folder holds the complete **Instructor** module, written to the team's
file formats ("Assignment coding details"). It runs on its own, with
placeholder versions of the classes owned by the other modules, so it can be
tested and demonstrated before integration.

- Java 17 or newer (tested on JDK 21), Java Swing only, no external libraries
- Data in the team's pipe-separated text files in `data/` (header line, `null` for empty values)
- 73 source files

## Running it

**IntelliJ IDEA:** File > Open this folder, mark `src` as Sources Root, run
`sdams.Main`. The working directory must be this folder, because the program
reads `data/`.

**NetBeans:** File > New Project > Java with Ant > *Java Project with Existing Sources*.
Choose this folder as the project folder and `src` as the source folder, then run `sdams.Main`.

**Command line:**

```
javac -d build -encoding UTF-8 $(find src -name "*.java")
java -cp build sdams.Main
```

### Demo account

Log in with **Staff ID `I004`, password `Wong@004`** (Daniel Wong, Karate).
Any other instructor in `staff.txt` (I004 to I013) also works with the
password written in that file.

`data/` contains the leader's files unchanged, with extra test records appended
at the end for I004 (classes CL021 to CL037, bookings, payments, ratings and
problems PB016 to PB018). Keep a copy of `data/` and restore it before each demo.

## Files used

| File | Format (header line) | Instructor module |
| --- | --- | --- |
| staff.txt | `StaffID\|Name\|Password\|Role\|ContactNumber\|Gender\|Shift\|DateHired\|Specialization\|YearofExperience` | read only (login, profile) |
| student.txt | `StudentID\|Name\|Password\|ContactNumber\|EnrollmentDate\|EmergencyContact\|DOB\|Gender` | read only (class roster) |
| schedule.txt | `ClassID\|Title\|InstructorID\|Date\|Time\|Price\|Capacity\|BookedSeat\|ClassroomNumber\|Status` | read and write |
| problem.txt | `ProblemID\|Description\|ReportedBy\|Status\|RecordedDate\|UpdateDate\|Priority\|Location` | read and write |
| booking.txt | `BookingID\|StudentID\|ClassID\|BookingDate\|Status\|PaymentID` | read; written only when a class is cancelled |
| payment.txt | `PaymentID\|StudentID\|ClassID\|BookingID\|Amount\|BillingDate\|PaymentDate\|Status\|PaymentMethod` | written only when a class is cancelled (refund) |
| rating.txt | `RatingID\|StudentID\|InstructorID\|ClassID\|Rating\|Comment\|RatingDate` | read only |

Dates are `dd/MM/yyyy`, times `HH:mm`, prices `100.00` (shown as `RM100.00`; `RM100.00` in a file is also read correctly, and status values are read in any letter case),
IDs are a prefix plus 3 digits (`CL038`, `PB019`). The header line is skipped
when reading and written back when saving. Attendance is not part of this module.

## Features

| Function (assignment brief) | Operations | Extra features |
| --- | --- | --- |
| Manage class schedule | add, view, search, update, cancel | repeat weekly (2 to 12 weeks, all or nothing), duplicate to a new date, week calendar view, class roster, export to .txt, clash check for instructor and classroom, warning when the classroom has an unresolved facility problem |
| Facility problem | add, view, search, update, delete | warning when the same classroom already has an unresolved problem, detail view with age and time to resolve, colour-coded status and priority |
| View instructor rating | view, search | average, distribution chart, filter by class, period and score, monthly averages, low-rated classes, export |
| Home (dashboard) | view | today's classes, upcoming 7 days, students this month, average rating, unresolved problems, shortcuts |
| Class performance report | view, export | fill rate, number of ratings and average rating per class, period totals |

### Business rules and assumptions (to confirm with the team)

1. **Every class lasts 60 minutes**, because `schedule.txt` has no end time (`ClassSession.DURATION_MINUTES`).
2. Classes start between 07:00 and 22:00, take 1 to 50 students, cost RM1.00 to RM1000.00 and use classroom 1 to 15.
3. A class must start in the future and at most 12 months ahead.
4. An instructor can only schedule classes of their own specialization (the `Specialization` column).
5. An instructor and a classroom cannot have two classes at overlapping times. Back-to-back classes (one ends 11:00, next starts 11:00) are allowed. Cancelled classes free their slot.
6. Only upcoming classes can be edited or cancelled. Capacity cannot go below `BookedSeat`. Editing a class never changes `BookedSeat`.
7. Cancelling a class sets its status to `Cancelled` and `BookedSeat` to 0. Its bookings become `Cancelled` and `Paid` payments become `Refunded`. Classes are never deleted.
8. A booking counts as active when its status is `Booked`, `Rescheduled` or `Completed`.
9. "Upcoming", "Ongoing" and "Completed" are worked out from the date and time; only `Active` / `Cancelled` is stored.
10. Facility problems need a 10 to 200 character description without `|`. An instructor can change or delete a problem only while it is `Open` and only if they reported it. `Location` is the classroom number.
11. Ratings are shown without student names.

## Package structure and ownership

| Package / class | Owner |
| --- | --- |
| `model`: ClassSession, FacilityProblem, Instructor; `model.report`; `repository`: ClassSessionRepository, FacilityProblemRepository; `service`: ClassScheduleService, FacilityProblemService, InstructorRatingService, InstructorReportService, ClassCancellationListener; `service.criteria`; `gui.instructor` | **Instructor module** |
| `model`: User, Staff, FileStorable, Searchable; `model.enums`; `repository.FileRepository`; `exception`; `util`; `gui.common.Theme` | Written here, **proposed for the shared framework** |
| `model`: Student, Booking, Payment, Rating; `repository`: StaffRepository, StudentRepository, BookingRepository, PaymentRepository, RatingRepository; `service.BookingService`; `gui.common.LoginFrame`; `Main` | **Placeholders** for other modules. Replace at integration |

Every placeholder class says so in its Javadoc.

## Integration notes (for the integrator)

1. **Cancelling a class → bookings.** The Instructor module never imports Student-module classes. `ClassScheduleService` calls a `ClassCancellationListener` instead. The Student module's booking service should `implements ClassCancellationListener`. It is registered in one line in `InstructorDashboardFrame.createScreens()`:
   `scheduleService.setCancellationListener(new BookingService(bookingRepo, new PaymentRepository()));`
2. **BookedSeat.** The Student module should add 1 when a booking is made and subtract 1 when a booking is cancelled. The Instructor module keeps the stored value when editing a class and sets it to 0 when cancelling.
3. **problem.txt.** The Facilities Officer module can reuse `FacilityProblem` and `FacilityProblemRepository`; it changes `Status` and `UpdateDate`.
4. **Methods the Instructor module calls on other modules:** `Booking.getStudentId() / getClassId() / getPaymentId() / isActive()`, `BookingRepository.findByClass()`, `Rating` getters, `RatingRepository.findByInstructor()`, `StaffRepository.findInstructor()`, `StudentRepository.findById()`, `Student` getters.
5. **Login and logout.** Login should call `user.openDashboard()` (polymorphism). Logout opens `gui.common.LoginFrame`. If the shared login class has another name, change that one line in `InstructorDashboardFrame.logout()`.
6. **IDs.** New IDs are the highest existing number plus one (`CL038`, `PB019`), created by `FileRepository.nextId()`.

## Where the OOP concepts are (for the report and Q&A)

| Concept | Where |
| --- | --- |
| Encapsulation | All fields private. Setters check values. `ClassSession.assignId` works only once. Status changes only through `cancel()` |
| Inheritance | `User` → `Staff` → `Instructor`, `User` → `Student`. `FileRepository<T>` → 7 repositories. `DateRangeCriteria<T>` → 3 criteria. `SdamsException` → 4 exceptions. `BasePanel` → 5 screens. `EntityTableModel<T>` → 4 table models |
| Polymorphism | `User.openDashboard()`. `BasePanel.refresh()` called by the dashboard for any screen. `FileRepository.parseLine()`. `SearchCriteria.matches()`. `toFileLine()`. `Staff` hooks `getSpecializationField()` / `getExperienceField()` |
| Abstraction | Interfaces `FileStorable`, `Searchable`, `FileValue`, `SearchCriteria<T>`, `ClassCancellationListener`. Abstract classes `User`, `Staff`, `FileRepository`, `DateRangeCriteria`, `BasePanel`, `EntityTableModel` |
| Generics | `FileRepository<T extends FileStorable>`, `EntityTableModel<T>`, `SearchCriteria<T>`, `DataFormat.parseEnum(...)` |
| Overloading | `search(id, String)` / `search(id, criteria)`, `getSummary(id)` / `getSummary(id, criteria)`, two constructors each in `ClassSession` and `FacilityProblem`, `DateUtil.format(...)` |
| Design patterns | Template Method (`FileRepository`, `Staff.toFileLine()`), Strategy (search criteria), Observer (`ClassCancellationListener`), layered architecture (GUI → Service → Repository → file) |
| Exceptions | Checked `SdamsException` hierarchy. `BasePanel.perform()` shows one consistent dialog per error type and focuses the wrong field |

## Diagrams

`docs/instructor/diagrams/` contains the class diagrams (6 pages) and the use case diagram.
The class diagrams were generated from this code, so every attribute and method
matches it exactly; only plain getters are left out, and each class that has them
says so.

- `*.png`: images for the report
- `SDAMS_Instructor_ClassDiagram.drawio`, `SDAMS_Instructor_UseCase.drawio`: open at app.diagrams.net to edit
- `plantuml-source/`: text sources (PlantUML)
