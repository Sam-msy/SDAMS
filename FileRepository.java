package sdams.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sdams.exception.RecordNotFoundException;
import sdams.model.FileStorable;
import sdams.util.Constants;
import sdams.util.DataFormat;

/**
 * Generic text-file storage for any {@link FileStorable} record.
 * <p>
 * This class does all the reading and writing (Template Method pattern).
 * A subclass only has to say how one line becomes an object by implementing
 * {@link #parseLine(String[])}, so file handling is written once and reused
 * by every repository.
 * <p>
 * Every file starts with a header line of column names, as agreed by the
 * team. Header lines are skipped when reading and written back first when
 * saving. Updates and deletes load the whole file, change the list in memory
 * and rewrite the file through a temporary file, so a crash can never leave a
 * half-written data file.
 *
 * @param <T> the record type stored in the file
 * @author Su Simin (TP095292) - shared class, proposed for the common framework
 */
public abstract class FileRepository<T extends FileStorable> {

    private final Path filePath;
    private final String idPrefix;
    private final String header;

    /**
     * @param fileName name of the file inside the data folder, e.g. schedule.txt
     * @param idPrefix prefix of new IDs, e.g. CL
     * @param header   the column-name line at the top of the file
     */
    protected FileRepository(String fileName, String idPrefix, String header) {
        this.filePath = Paths.get(Constants.DATA_DIR, fileName);
        this.idPrefix = idPrefix;
        this.header = header;
        ensureFileExists();
    }

    /**
     * Reads every record. Header lines are skipped, and a malformed line is
     * skipped with a warning on the console instead of stopping the program.
     *
     * @return all records in file order
     * @throws UncheckedIOException if the file cannot be read
     */
    public List<T> findAll() {
        List<String> lines;
        try {
            lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + filePath, e);
        }
        String headerFirstColumn = DataFormat.split(header)[0];
        List<T> items = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).replace("\uFEFF", "");
            if (line.isBlank()) {
                continue;
            }
            String[] fields = DataFormat.split(line);
            if (fields[0].equalsIgnoreCase(headerFirstColumn)) {
                continue;
            }
            try {
                T item = parseLine(fields);
                if (item != null) {
                    items.add(item);
                }
            } catch (RuntimeException e) {
                System.err.println("[SDAMS] Skipped line " + (i + 1) + " of " + filePath.getFileName()
                        + ": " + e.getMessage());
            }
        }
        return items;
    }

    /**
     * @param id the record ID
     * @return the record, or empty if no record has this ID
     */
    public Optional<T> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return findAll().stream().filter(item -> item.getId().equals(id)).findFirst();
    }

    /**
     * Adds a new record.
     *
     * @param item the record with its final ID
     * @throws IllegalStateException if the ID already exists
     */
    public void add(T item) {
        List<T> items = findAll();
        if (items.stream().anyMatch(existing -> existing.getId().equals(item.getId()))) {
            throw new IllegalStateException("A record with ID " + item.getId() + " already exists.");
        }
        items.add(item);
        saveAll(items);
    }

    /**
     * Replaces the record that has the same ID.
     *
     * @param item the changed record
     * @throws RecordNotFoundException if no record has this ID
     */
    public void update(T item) throws RecordNotFoundException {
        List<T> items = findAll();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(item.getId())) {
                items.set(i, item);
                saveAll(items);
                return;
            }
        }
        throw new RecordNotFoundException(item.getId());
    }

    /**
     * Removes a record permanently.
     *
     * @param id the record ID
     * @throws RecordNotFoundException if no record has this ID
     */
    public void delete(String id) throws RecordNotFoundException {
        List<T> items = findAll();
        if (!items.removeIf(item -> item.getId().equals(id))) {
            throw new RecordNotFoundException(id);
        }
        saveAll(items);
    }

    /**
     * Rewrites the whole file with the given records.
     *
     * @param items every record that should be in the file
     * @throws UncheckedIOException if the file cannot be written
     */
    public void saveAll(List<T> items) {
        List<String> lines = new ArrayList<>(items.size() + 1);
        lines.add(header);
        for (T item : items) {
            lines.add(item.toFileLine());
        }
        Path temp = filePath.resolveSibling(filePath.getFileName() + ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, filePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + filePath, e);
        }
    }

    /**
     * Creates the next ID: the highest existing number plus one, with at least
     * three digits as agreed by the team, e.g. CL021.
     * Numbering continues from the highest ID, so a deleted record in the
     * middle of the file never gives its ID to a new record.
     *
     * @return the next free ID
     */
    public String nextId() {
        int highest = 0;
        for (T item : findAll()) {
            String id = item.getId();
            if (id.startsWith(idPrefix)) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(idPrefix.length())));
                } catch (NumberFormatException e) {
                    // an ID with another format does not affect numbering
                }
            }
        }
        return String.format("%s%03d", idPrefix, highest + 1);
    }

    /**
     * Converts the fields of one line into a record.
     *
     * @param fields the line split at '|'
     * @return the record, or null to skip a line this repository does not handle
     * @throws RuntimeException if the line is malformed (the line is then skipped)
     */
    protected abstract T parseLine(String[] fields);

    private void ensureFileExists() {
        try {
            Files.createDirectories(filePath.getParent());
            if (Files.notExists(filePath)) {
                Files.write(filePath, List.of(header), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create " + filePath, e);
        }
    }
}
