package es.anescdev.velox.context.cod.model.entities;

import java.time.Duration;
import java.time.LocalTime;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import es.anescdev.velox.context.cod.data.dao.CodDao;
import es.anescdev.velox.context.customer.model.entities.Customer;
import es.anescdev.velox.context.employee.model.entity.Employee;
import es.anescdev.velox.core.data.datatypes.DurationDataType;
import es.anescdev.velox.core.data.datatypes.LocalTimeDataType;
import es.anescdev.velox.core.data.entities.Identificable;
import es.anescdev.velox.core.model.DataEqualable;
import es.anescdev.velox.core.model.EntityState;
import es.anescdev.velox.core.model.StateableEntity;
import es.anescdev.velox.core.utils.LombokableBuilder;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode.Include;

@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
@DatabaseTable(tableName = "cod", daoClass = CodDao.class)
/**
 * Código de trabajo: representa una tarea/proyecto concreto que un empleado
 * puede
 * registrar contra un cliente (p. ej. "ACME-042", con una descripción y una
 * duración
 * habitual). Clave compuesta ({@link CodKey}) = empleado + cliente + código,
 * con
 * restricción de unicidad sobre esa combinación. Extiende
 * {@link es.anescdev.velox.core.model.StateableEntity}
 * para poder existir en estado {@code DRAFT} mientras el usuario lo está
 * editando en la UI
 * antes de guardarlo. {@link #getCompleteCod()} compone el código visible como
 * {@code ABREVIATURA_CLIENTE-CODIGO}.
 */
public class Cod extends StateableEntity implements Identificable<CodKey>, DataEqualable<Cod>, LombokableBuilder<Cod> {

    public static final String DESCRIPTION_COLUMN = "cod_description";
    public static final String TIME_WORKED_COLUMN = "time_worked";
    public static final String TIME_START_COLUMN = "time_start";
    public static final String TIME_END_COLUMN = "time_end";

    @Getter
    @Setter
    @DatabaseField(columnName = CodKey.INTERNAL_ID_COLUMN, generatedId = true)
    @Include
    private Long internalId;

    @Getter
    @Setter
    @DatabaseField(columnName = CodKey.EMPLOYEE_COLUMN, columnDefinition = "INTEGER REFERENCES employee("
            + Employee.ID_COLUMN
            + ") ON DELETE CASCADE", uniqueCombo = true, foreign = true, canBeNull = false, indexName = "emp_cus_cod_idx")
    private Employee employee;

    @Getter
    @Setter
    @DatabaseField(columnName = CodKey.CUSTOMER_COLUMN, columnDefinition = "INTEGER REFERENCES customer("
            + Customer.ID_COLUMN
            + ") ON DELETE CASCADE", uniqueCombo = true, foreign = true, foreignAutoRefresh = true, canBeNull = false, indexName = "emp_cus_cod_idx")
    private Customer customer;

    @Getter
    @Setter
    @DatabaseField(columnName = CodKey.COD_COLUMN, uniqueCombo = true, canBeNull = false, indexName = "emp_cus_cod_idx")
    private String cod;

    @Getter
    @Setter
    @DatabaseField(columnName = Cod.DESCRIPTION_COLUMN)
    private String description;

    @Getter
    @DatabaseField(columnName = Cod.TIME_START_COLUMN, persisterClass = LocalTimeDataType.class)
    private LocalTime timeStart;

    @Getter
    @DatabaseField(columnName = Cod.TIME_END_COLUMN, persisterClass = LocalTimeDataType.class)
    private LocalTime timeEnd;

    @Getter
    @DatabaseField(columnName = Cod.TIME_WORKED_COLUMN, persisterClass = DurationDataType.class)
    private Duration timeWorked;

    private SimpleObjectProperty<Duration> timeWorkedProperty = new SimpleObjectProperty<>(Duration.ZERO);
    private SimpleObjectProperty<LocalTime> timeStartProperty = new SimpleObjectProperty<>(LocalTime.MIN);
    private SimpleObjectProperty<LocalTime> timeEndProperty = new SimpleObjectProperty<>(LocalTime.MIN);

    public Cod() {
        super(EntityState.SAVED);
    }

    @lombok.Builder
    public Cod(Long internalId, String cod, Customer customer, Employee employee, String description,
            Duration timeWorked, LocalTime timeStart, LocalTime timeEnd, EntityState state) {
        super(state);
        this.internalId = internalId;
        this.cod = cod;
        this.customer = customer;
        this.employee = employee;
        this.description = description;
        this.timeStart = timeStart;
        this.timeEnd = timeEnd;
        this.timeWorked = timeWorked;

        this.timeWorkedProperty.set(timeWorked);
        this.timeStartProperty.set(timeStart);
        this.timeEndProperty.set(timeEnd);
    }

    public Cod(Long internalId, Employee employee, Customer customer, String cod, String description,
            LocalTime timeStart, LocalTime timeEnd, Duration timeWorked) {
        this(internalId, cod, customer, employee, description, timeStart, timeEnd, timeWorked);
    }

    public Cod(Long internalId, String cod, Customer customer, Employee employee, String description,
            LocalTime timeStart, LocalTime timeEnd, Duration timeWorked) {
        this(internalId, cod, customer, employee, description, timeWorked, timeStart, timeEnd, EntityState.SAVED);
    }

    public static Cod draftCod(Long internalId, String cod, Customer customer, Employee employee, String description,
            LocalTime timeStart, LocalTime timeEnd) {
        return new Cod(internalId, cod, customer, employee, description, Duration.between(timeStart, timeEnd),
                timeStart, timeEnd, EntityState.DRAFT);
    }

    public static Cod savedCod(Long internalId, String cod, Customer customer, Employee employee, String description,
            Duration timeWorked, LocalTime timeStart, LocalTime timeEnd) {
        return new Cod(internalId, cod, customer, employee, description, timeWorked, timeStart, timeEnd,
                EntityState.SAVED);
    }

    @Override
    public CodKey getId() {
        return new CodKey(this.internalId, this.cod, this.employee, this.customer);
    }

    @Override
    public boolean isDataEqual(Cod other) {
        return (this.cod == null ? this.cod == other.getCod() : this.cod.equalsIgnoreCase(other.getCod())) &&
                (this.getCustomer() == null ? this.getCustomer() == other.getCustomer()
                        : this.getCustomer().isDataEqual(other.getCustomer()))
                &&
                (this.getEmployee() == null ? this.getEmployee() == other.getEmployee()
                        : this.getEmployee().isDataEqual(other.getEmployee()))
                &&
                (this.getTimeStart() == null ? this.getTimeStart() == other.getTimeStart()
                        : this.getTimeStart().equals(other.getTimeStart()))
                &&
                (this.getTimeEnd() == null ? this.getTimeEnd() == other.getTimeEnd()
                        : this.getTimeEnd().equals(other.getTimeEnd()))
                && (this.getTimeWorked() == null ? this.getTimeWorked() == other.getTimeWorked()
                        : this.getTimeWorked().equals(other.getTimeWorked()));
    }

    @Override
    public Builder<Cod> toBuilder() {
        return Cod.builder().internalId(internalId).cod(cod).customer(customer).employee(employee)
                .description(description).timeWorked(timeWorked).timeStart(timeStart).timeEnd(timeEnd);
    }

    public String getCompleteCod() {
        if (this.customer == null)
            return "";
        return this.customer.getAbbreviation() + "-" + this.cod;
    }

    public static class CodBuilder implements Builder<Cod> {

    }

    public SimpleObjectProperty<LocalTime> getTimeStartProperty() {
        return this.timeStartProperty;
    }

    public SimpleObjectProperty<LocalTime> getTimeEndProperty() {
        return this.timeEndProperty;
    }
    public SimpleObjectProperty<Duration> getTimeWorkedProperty() {
        return this.timeWorkedProperty;
    }

    public void setTimeStart(LocalTime timeStart) {
        this.timeStart = timeStart;
        this.timeStartProperty.set(timeStart);
        this.recalculateTimeWorked();
    }

    public void setTimeEnd(LocalTime timeEnd) {
        this.timeEnd = timeEnd;
        this.timeEndProperty.set(timeEnd);
        this.recalculateTimeWorked();
    }

    public void setTimeWorked(Duration timeWorked) {
        this.timeWorked = timeWorked;
        this.timeWorkedProperty.set(timeWorked);
    }

    public void recalculateTimeWorked() {
        this.setTimeWorked(this.getTimeEnd().isBefore(this.getTimeStart()) ? Duration.ZERO
                : Duration.between(this.getTimeStart(), this.getTimeEnd()));
    }
}
