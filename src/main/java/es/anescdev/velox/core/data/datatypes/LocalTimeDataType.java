package es.anescdev.velox.core.data.datatypes;

import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.j256.ormlite.field.FieldType;
import com.j256.ormlite.field.SqlType;
import com.j256.ormlite.field.types.BaseDataType;
import com.j256.ormlite.support.DatabaseResults;

/**
 * Persister de ORMLite para {@link LocalTime}. Se almacena como texto
 * {@code HH:mm} (p. ej. "08:30"). Los segundos y nanosegundos se descartan al
 * escribir; al leer se acepta tanto "HH:mm" como "HH:mm:ss".
 *
 * Uso:
 * {@code @DatabaseField(columnName = "...", persisterClass = LocalTimeDataType.class)}
 */
public class LocalTimeDataType extends BaseDataType {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private static final LocalTimeDataType singleton = new LocalTimeDataType();

    public static LocalTimeDataType getSingleton() {
        return singleton;
    }

    private LocalTimeDataType() {
        super(SqlType.STRING, new Class<?>[] { LocalTime.class });
    }

    @Override
    public Object parseDefaultString(FieldType fieldType, String defaultStr) {
        return LocalTime.parse(defaultStr);
    }

    @Override
    public Object resultToSqlArg(FieldType fieldType, DatabaseResults results, int columnPos) throws SQLException {
        return results.getString(columnPos);
    }

    @Override
    public Object sqlArgToJava(FieldType fieldType, Object sqlArg, int columnPos) {
        if (sqlArg == null)
            return null;
        return LocalTime.parse((String) sqlArg);
    }

    @Override
    public Object javaToSqlArg(FieldType fieldType, Object javaObject) {
        if (javaObject == null)
            return null;

        return FORMATTER.format((LocalTime) javaObject);
    }

    @Override
    public boolean isValidForField(java.lang.reflect.Field field) {
        return field.getType() == LocalTime.class;
    }
}