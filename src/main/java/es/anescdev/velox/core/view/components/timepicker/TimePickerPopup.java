package es.anescdev.velox.core.view.components.timepicker;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.unicons.UniconsLine;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;

/**
 * Selector de hora y minutos que se despliega como un {@link Popup} anclado a
 * un nodo (igual que DaySelectorPopup). Visualmente es el de
 * MonthYearPickerPopup, pero con dos "pills" verticales (flecha arriba, valor,
 * flecha abajo).
 *
 * El valor se expone como {@link LocalTime} con precisión de minutos. Al subir
 * o bajar los minutos se arrastra la hora (10:59 + 1 min = 11:00), igual que
 * el selector de mes arrastra el año.
 */
public class TimePickerPopup extends Popup {

    private final ObjectProperty<LocalTime> timeProperty = new SimpleObjectProperty<>(LocalTime.MIDNIGHT);

    public TimePickerPopup() {
        this(LocalTime.MIDNIGHT);
    }

    public TimePickerPopup(LocalTime initial) {
        this.timeProperty.set(normalize(initial));
        this.setAutoHide(true);

        Label colon = new Label(":");
        colon.getStyleClass().add("separator");

        HBox root = new HBox(6,
                this.createSelector("hour", t -> String.format("%02d", t.getHour()),
                        t -> t.plusHours(1), t -> t.minusHours(1)),
                colon,
                this.createSelector("minute", t -> String.format("%02d", t.getMinute()),
                        t -> t.plusMinutes(1), t -> t.minusMinutes(1)));
        root.setAlignment(Pos.CENTER);
        // Se reutiliza la clase del MonthYearPicker para heredar su aspecto (fondo, padding...)
        root.getStyleClass().addAll("month-year-picker-popup");
        this.getContent().add(root);
    }

    private VBox createSelector(String valueStyleClass, Function<LocalTime, String> formatter,
            UnaryOperator<LocalTime> increment, UnaryOperator<LocalTime> decrement) {
        Label label = new Label();
        label.textProperty().bind(this.timeProperty.map(formatter));
        label.setMinWidth(36);
        label.setAlignment(Pos.CENTER);
        label.getStyleClass().add(valueStyleClass);

        Button up = this.createButton(UniconsLine.ANGLE_UP);
        Button down = this.createButton(UniconsLine.ANGLE_DOWN);
        up.setOnAction(e -> this.timeProperty.set(increment.apply(this.timeProperty.get())));
        down.setOnAction(e -> this.timeProperty.set(decrement.apply(this.timeProperty.get())));

        VBox selector = new VBox(up, label, down);
        selector.getStyleClass().addAll("selector-pill", "vertical");
        selector.setAlignment(Pos.CENTER);
        return selector;
    }

    private Button createButton(UniconsLine icon) {
        Button btn = new Button();
        btn.setGraphic(new FontIcon(icon));
        btn.getStyleClass().add("month-year-picker-nav-button");
        return btn;
    }

    /**
     * Muestra el popup justo debajo del nodo, o lo oculta si ya estaba abierto.
     */
    public void toggle(Node owner) {
        if (this.isShowing()) {
            this.hide();
            return;
        }
        Point2D pos = owner.localToScreen(0, owner.getLayoutBounds().getHeight());
        if (pos != null)
            this.show(owner, pos.getX(), pos.getY());
    }

    public ObjectProperty<LocalTime> valueProperty() {
        return this.timeProperty;
    }

    public LocalTime getValue() {
        return this.timeProperty.get();
    }

    public void setValue(LocalTime time) {
        this.timeProperty.set(normalize(time));
    }

    private static LocalTime normalize(LocalTime time) {
        return time == null ? LocalTime.MIDNIGHT : time.truncatedTo(ChronoUnit.MINUTES);
    }
}