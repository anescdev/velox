package es.anescdev.velox.core.view.components.timepicker;

import java.time.Duration;
import java.time.LocalTime;
import java.util.function.BiConsumer;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.unicons.UniconsLine;

import es.anescdev.velox.core.view.components.StyleableTableCell;
import es.anescdev.velox.core.view.utils.VeloxTimeStringConverter;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.util.Callback;
import javafx.util.StringConverter;

/**
 * Celda que muestra una duración como HH:mm y permite editarla desplegando un
 * {@link TimePickerPopup}. Adaptada de DaySelectorCell.
 *
 * El valor de la columna es una {@link Duration}; internamente el popup trabaja
 * con {@link LocalTime}. El cambio se confirma al cerrar el popup y solo si el
 * usuario ha modificado la hora.
 *
 * @param <S> tipo del elemento de la fila
 */
public class TimeSelectorCell<S> extends StyleableTableCell<S, LocalTime> {

    private static final String OPENED_STYLECLASS = "opened";
    private final StringConverter<LocalTime> CONVERTER;

    private final Button clockButton;
    private TimePickerPopup timePopup;
    private LocalTime openedValue;

    private BiConsumer<LocalTime, S> timeChanged;

    public TimeSelectorCell(StringConverter<LocalTime> converter, String... styleClass) {
        super(converter, styleClass);
        this.CONVERTER = converter;
        this.clockButton = new Button();
        // Se reutiliza "calendar-button" para heredar el estilo de DaySelectorCell
        this.clockButton.getStyleClass().addAll("calendar-button", "time-button");
        this.clockButton.setGraphic(new FontIcon(UniconsLine.CLOCK));
        this.clockButton.setOnAction(event -> this.openPopup());

        StackPane.setAlignment(this.clockButton, Pos.CENTER);
        StackPane.setAlignment(this.text, Pos.CENTER_LEFT);
        StackPane cellContainer = new StackPane(this.text, this.clockButton);
        cellContainer.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(cellContainer, Priority.NEVER);

        this.contentBox.getChildren().clear();
        this.contentBox.getChildren().add(cellContainer);
    }

    /**
     * @param styleClass clases CSS extra para la celda
     */
    public TimeSelectorCell(String... styleClass) {
        this(new VeloxTimeStringConverter(), styleClass);
    }

    @Override
    protected void updateItem(LocalTime item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null)
            return;
        if (!this.isEditing())
            this.text.textProperty().setValue(CONVERTER.toString(item));
    }

    public void setTimeChanged(BiConsumer<LocalTime, S> timeChanged) {
        this.timeChanged = timeChanged;
    }

    private void openPopup() {
        if (this.timePopup == null)
            this.createPopup();
        if (this.timePopup.isShowing()) {
            this.timePopup.hide();
            return;
        }
        // La celda se reutiliza entre filas: el valor se carga SIEMPRE al abrir
        this.timePopup.setValue(this.getItem());
        this.openedValue = this.timePopup.getValue();
        this.timePopup.toggle(this);
    }

    private void createPopup() {
        var popup = new TimePickerPopup();
        popup.showingProperty().addListener((obs, wasShowing, showing) -> this.setOpened(showing));
        popup.setOnHidden(event -> this.commitIfChanged());
        this.timePopup = popup;
    }

    private void commitIfChanged() {
        LocalTime selected = this.timePopup.getValue();
        if (selected.equals(this.openedValue))
            return;
        this.startEdit();
        var row = this.getTableRow();
        if (this.timeChanged != null && row != null && row.getItem() != null)
            this.timeChanged.accept(selected, row.getItem());
        this.commitEdit(selected);
    }

    private void setOpened(boolean opened) {
        var classes = this.clockButton.getStyleClass();
        if (opened) {
            if (!classes.contains(OPENED_STYLECLASS))
                classes.add(OPENED_STYLECLASS);
        } else {
            classes.remove(OPENED_STYLECLASS);
        }
    }

    public static <S> Callback<TableColumn<S, LocalTime>, TableCell<S, LocalTime>> forTableColumn(
            BiConsumer<LocalTime, S> timeChangedCallback, StringConverter<LocalTime> converter,
            String... styleClasses) {
        return col -> {
            var cell = new TimeSelectorCell<S>(converter, styleClasses);
            cell.setTimeChanged(timeChangedCallback);
            return cell;
        };
    }

    public static <S> Callback<TableColumn<S, LocalTime>, TableCell<S, LocalTime>> forTableColumn(
            BiConsumer<LocalTime, S> timeChangedCallback, String... styleClasses) {
        return col -> {
            var cell = new TimeSelectorCell<S>(styleClasses);
            cell.setTimeChanged(timeChangedCallback);
            return cell;
        };
    }

}