package edu.utsa.cs3443.orghubprojectv2.controller;

import edu.utsa.cs3443.orghubprojectv2.OrgHubApp;
import edu.utsa.cs3443.orghubprojectv2.model.Organization;
import edu.utsa.cs3443.orghubprojectv2.model.User;
import edu.utsa.cs3443.orghubprojectv2.util.TextUtil;
import edu.utsa.cs3443.orghubprojectv2.util.UiUtil;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controller for settings-view.fxml: edits the current organization's name and
 * contact email. Only officers can change them; members see the values read-only.
 * Included in shell-view.fxml.
 */
public class SettingsController {

    @FXML private TextField organizationNameField;
    @FXML private TextField contactEmailField;

    // UI-only for now: the notification preference is not stored in the data files.
    // This is a natural extension point if the assignment asks for saved preferences.
    @FXML private CheckBox emailNotificationCheckBox;

    @FXML private Button saveButton;
    @FXML private Label statusLabel;

    private OrgHubApp app;

    /** Who is logged in, and in which organization (one User row = one organization). */
    private User currentUser;

    // Tells the shell to redraw the organization name after a save.
    private Runnable onSaved;

    /**
     * Gives the page access to the managers and shows the user's organization.
     *
     * @param app     the running application
     * @param user    the signed-in user (one organization membership)
     * @param onSaved called after the organization was saved, so other parts of
     *                the window can refresh
     */
    public void init(OrgHubApp app, User user, Runnable onSaved) {
        this.app = app;
        this.onSaved = onSaved;
        setUser(user);
    }

    /**
     * Switches to another organization of the same person and reloads the fields.
     *
     * @param user the membership in the chosen organization
     */
    public void setUser(User user) {
        this.currentUser = user;
        Organization organization = app.getOrgManager().findById(user.getOrgId());
        if (organization != null) {
            organizationNameField.setText(organization.getName());
            contactEmailField.setText(organization.getContactEmail());
        }

        // Only officers can change organization details.
        boolean canEdit = user.isOfficer();
        organizationNameField.setEditable(canEdit);
        contactEmailField.setEditable(canEdit);
        saveButton.setDisable(!canEdit);
        UiUtil.setStatus(statusLabel,
                canEdit ? "" : "Only officers can change organization details.", false);
    }

    /**
     * "Save settings" button: checks the fields, then saves the organization to
     * the data file.
     */
    @FXML
    private void handleSave() {
        String organizationName = organizationNameField.getText().trim();
        String contactEmail = contactEmailField.getText().trim();

        if (organizationName.isEmpty() || contactEmail.isEmpty()) {
            UiUtil.setStatus(statusLabel, "Please fill in all required fields.", true);
            return;
        }
        // The data file is comma separated, so a comma in the name would break it.
        if (organizationName.contains(",")) {
            UiUtil.setStatus(statusLabel,
                    "The organization name cannot contain a comma.", true);
            return;
        }
        if (!TextUtil.isValidCsvEmail(contactEmail)) {
            UiUtil.setStatus(statusLabel, "Please enter a valid email address.", true);
            return;
        }

        app.getOrgManager().updateOrganization(
                currentUser.getOrgId(), organizationName, contactEmail);
        UiUtil.setStatus(statusLabel, "Settings saved.", false);
        if (onSaved != null) {
            onSaved.run();
        }
    }
}
