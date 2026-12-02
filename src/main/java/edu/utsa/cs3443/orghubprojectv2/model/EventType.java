package edu.utsa.cs3443.orghubprojectv2.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The valid event categories. Used to declare an event's type and to validate user input.
 *
 * <p>To add a new event type, add it here and create the matching Event subclass;
 * the event form's type dropdown is built from {@link #labels()} automatically.</p>
 */
public enum EventType {
    MEETING("Meeting"),
    WORKSHOP("Workshop"),
    SOCIAL("Social"),
    VOLUNTEER("Volunteer");

    private final String label;

    EventType(String label) {
        this.label = label;
    }

    /**
     * @return the name shown to the user and saved in events.csv
     */
    public String getLabel() {
        return label;
    }

    /**
     * Finds the type for a name, ignoring case.
     *
     * @param text the type name (Meeting, Workshop, Social or Volunteer)
     * @return the matching type, or null if the text is not a valid type
     */
    public static EventType fromString(String text) {
        for (EventType type : values()) {
            if (type.label.equalsIgnoreCase(text)) {
                return type;
            }
        }
        return null;
    }

    /**
     * @return all labels in declaration order, ready for a JavaFX ComboBox
     */
    public static List<String> labels() {
        List<String> labels = new ArrayList<>();
        for (EventType type : values()) {
            labels.add(type.label);
        }
        return labels;
    }
}
