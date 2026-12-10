package es.anescdev.velox.core.view.utils;

import java.time.format.DateTimeFormatter;

import javafx.util.converter.LocalTimeStringConverter;

public class VeloxTimeStringConverter extends LocalTimeStringConverter {

    private static final DateTimeFormatter LOCAL_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * @param formatter
     * @param parser
     */
    public VeloxTimeStringConverter() {
        super(LOCAL_TIME_FORMATTER, LOCAL_TIME_FORMATTER);
    }

    
    
}