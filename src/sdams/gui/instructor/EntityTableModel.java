package sdams.gui.instructor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.swing.table.AbstractTableModel;

/**
 * Generic, read-only table model for a list of records.
 * <p>
 * It answers every question a JTable asks (row count, column names, values).
 * A subclass only says what each column shows by implementing
 * {@link #getColumnValue(Object, int)}.
 *
 * @param <T> the record type shown in each row
 * @author Su Simin (TP095292)
 */
public abstract class EntityTableModel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] columns;
    private final Class<?>[] columnTypes;
    private List<T> rows = new ArrayList<>();

    /**
     * @param columns column headings
     */
    protected EntityTableModel(String[] columns) {
        this(columns, null);
    }

    /**
     * @param columns     column headings
     * @param columnTypes value type of each column, used for sorting and renderers
     */
    protected EntityTableModel(String[] columns, Class<?>[] columnTypes) {
        this.columns = columns.clone();
        this.columnTypes = columnTypes == null ? null : columnTypes.clone();
    }

    /**
     * Replaces every row and refreshes the table.
     *
     * @param rows the records to show
     */
    public void setRows(List<T> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    /**
     * @param index a model row index (convert view indexes first)
     * @return the record in that row
     */
    public T getRowAt(int index) {
        return rows.get(index);
    }

    /**
     * @param condition which record to look for
     * @return the model index of the first matching row, or -1
     */
    public int findRow(Predicate<T> condition) {
        for (int i = 0; i < rows.size(); i++) {
            if (condition.test(rows.get(i))) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columnTypes == null ? Object.class : columnTypes[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        return getColumnValue(rows.get(row), column);
    }

    /** Tables are read-only; records are changed through the forms. */
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    /**
     * @param item   the record of a row
     * @param column the column index
     * @return the value to show in that cell
     */
    protected abstract Object getColumnValue(T item, int column);
}
