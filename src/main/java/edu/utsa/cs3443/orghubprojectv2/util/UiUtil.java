package edu.utsa.cs3443.orghubprojectv2.util;

import edu.utsa.cs3443.orghubprojectv2.model.Organization;
import edu.utsa.cs3443.orghubprojectv2.model.OrganizationManager;
import edu.utsa.cs3443.orghubprojectv2.model.User;

import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.util.List;

/**
 * Small JavaFX helpers used by several screens: alerts, status labels and the
 * organization dropdowns. Keeping them here avoids copy-pasted UI code and gives
 * the project one place to change how messages or dropdowns look.
 */
public final class UiUtil {

    private UiUtil() {
        // utility class: do not create instances
    }

    /**
     * Shows a blocking error alert.
     *
     * @param message the text to show
     */
    public static void error(String message) {
        showAlert(Alert.AlertType.ERROR, null, null, null, message);
    }

    /**
     * Shows a blocking information alert.
     *
     * @param message the text to show
     */
    public static void info(String message) {
        showAlert(Alert.AlertType.INFORMATION, null, null, null, message);
    }

    /**
     * Shows an information alert owned by another window.
     *
     * @param owner   the window that owns the alert
     * @param title   the alert window title
     * @param message the text to show
     */
    public static void info(Window owner, String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, owner, title, null, message);
    }

    /**
     * Shows an OK/Cancel confirmation dialog.
     *
     * @param owner   the window that owns the dialog
     * @param title   the dialog window title
     * @param header  the bold heading inside the dialog (may be null)
     * @param message the question to ask
     * @return true when the user chose OK
     */
    public static boolean confirm(Window owner, String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message,
                ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle(title);
        alert.setHeaderText(header);
        if (owner != null) {
            alert.initOwner(owner);
        }
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * Shows a message in a status label: red for an error, green for success.
     * An empty message simply clears the label.
     *
     * @param label   the label to update
     * @param message the text to show
     * @param error   true for an error, false for success
     */
    public static void setStatus(Label label, String message, boolean error) {
        label.setText(message);
        label.getStyleClass().removeAll("error-label", "success-label");
        label.getStyleClass().add(error ? "error-label" : "success-label");
    }

    /**
     * A converter that shows only an organization's name in a ComboBox
     * (Organization.toString() also includes the contact email).
     *
     * @return the converter
     */
    public static StringConverter<Organization> organizationNames() {
        return new StringConverter<Organization>() {
            @Override
            public String toString(Organization organization) {
                return organization == null ? "" : organization.getName();
            }

            @Override
            public Organization fromString(String text) {
                return null;
            }
        };
    }

    /**
     * A converter that shows the organization name for a User membership row.
     *
     * @param organizations the organization manager used to look up names
     * @return the converter
     */
    public static StringConverter<User> membershipOrganizationNames(OrganizationManager organizations) {
        return new StringConverter<User>() {
            @Override
            public String toString(User membership) {
                return membership == null ? "" : organizations.getName(membership.getOrgId());
            }

            @Override
            public User fromString(String text) {
                return null;
            }
        };
    }

    /**
     * Fills an organization switcher with a person's memberships and shows
     * organization names instead of the raw User objects.
     *
     * @param combo       the ComboBox to fill
     * @param memberships the person's membership rows (one per organization)
     * @param organizations the organization manager used to look up names
     */
    public static void fillMembershipCombo(ComboBox<User> combo, List<User> memberships,
                                           OrganizationManager organizations) {
        combo.setItems(FXCollections.observableArrayList(memberships));
        combo.setConverter(membershipOrganizationNames(organizations));
    }

    /**
     * Shared implementation for the alert helpers.
     */
    private static void showAlert(Alert.AlertType type, Window owner, String title,
                                  String header, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        if (title != null) {
            alert.setTitle(title);
        }
        alert.setHeaderText(header);
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.showAndWait();
    }
}
