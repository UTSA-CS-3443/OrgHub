package edu.utsa.cs3443.orghubprojectv2.controller;

import edu.utsa.cs3443.orghubprojectv2.OrgHubApp;
import edu.utsa.cs3443.orghubprojectv2.model.MemberManager;
import edu.utsa.cs3443.orghubprojectv2.model.Organization;
import edu.utsa.cs3443.orghubprojectv2.util.TextUtil;
import edu.utsa.cs3443.orghubprojectv2.util.UiUtil;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Controller for register-screen.fxml.
 *
 * <p>This is the JavaFX counterpart of the console's createAccount(): same checks,
 * and new accounts are Members (the very first account in an empty system is the
 * Admin). Holds no data itself; it calls {@link MemberManager}.</p>
 */
public class RegisterScreenController {

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<Organization> organizationCombo;
    @FXML private Label organizationLabel;
    @FXML private VBox newOrganizationBox;
    @FXML private TextField newOrgNameField;
    @FXML private TextField newOrgEmailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    private OrgHubApp app;

    /**
     * Gives the controller access to the managers and screen switching, and fills
     * the organization list.
     *
     * @param app the running application
     */
    public void init(OrgHubApp app) {
        this.app = app;
        organizationCombo.setItems(
                FXCollections.observableArrayList(app.getOrgManager().getAll()));
        // Organization.toString() includes the contact email; the dropdown shows the name only.
        organizationCombo.setConverter(UiUtil.organizationNames());

        // With no organizations there is nothing to pick, so let the person create the
        // first one here instead of getting stuck on an empty dropdown.
        boolean noOrganizations = app.getOrgManager().getAll().isEmpty();
        organizationCombo.setVisible(!noOrganizations);
        organizationCombo.setManaged(!noOrganizations);
        newOrganizationBox.setVisible(noOrganizations);
        newOrganizationBox.setManaged(noOrganizations);
        organizationLabel.setText(noOrganizations ? "Create your organization" : "Organization");
    }

    /**
     * Create account button. Validates the form, then adds the member and saves the password.
     */
    @FXML
    private void handleCreateAccount() {
        String name = TextUtil.cleanCsv(fullNameField.getText().trim());
        String email = TextUtil.cleanCsv(emailField.getText().trim());
        boolean creatingOrganization = app.getOrgManager().getAll().isEmpty();
        Organization organization = organizationCombo.getValue();
        String orgName = TextUtil.cleanCsv(newOrgNameField.getText().trim());
        String orgEmail = TextUtil.cleanCsv(newOrgEmailField.getText().trim());
        String password = passwordField.getText();
        MemberManager members = app.getMemberManager();

        if (name.isEmpty()) {
            UiUtil.error("Name is required.");
            return;
        }
        if (!TextUtil.isValidEmail(email)) {
            UiUtil.error("Invalid email address. Example: jane.doe@example.edu");
            return;
        }
        if (creatingOrganization) {
            if (orgName.isEmpty() || !TextUtil.isValidEmail(orgEmail)) {
                UiUtil.error("Enter an organization name and a valid organization email "
                        + "(e.g. club@example.edu).");
                return;
            }
        } else if (organization == null) {
            UiUtil.error("Choose an organization.");
            return;
        }
        // Someone who already has a password (from another organization) must use the same one.
        if (members.hasPassword(email)) {
            if (!members.checkPassword(email, password)) {
                UiUtil.error("You already have an account. Enter your existing password.");
                return;
            }
        } else if (password.length() < 6) {
            UiUtil.error("Password must be at least 6 characters.");
            return;
        } else if (!password.equals(confirmPasswordField.getText())) {
            UiUtil.error("Passwords do not match.");
            return;
        }

        // New accounts are regular members (an Admin can promote them later), except the
        // very first account and anyone who creates a brand-new organization: they are Admin.
        String role = (creatingOrganization || members.isEmpty()) ? "Admin" : "Member";
        int orgId;
        if (creatingOrganization) {
            orgId = app.getOrgManager().addOrganization(orgName, orgEmail);
        } else {
            orgId = organization.getId();
        }
        if (members.addMember(orgId, name, email, role)) {
            members.setPassword(email, password);
            UiUtil.info("Account created. You can now sign in.");
            app.showLogin();
        } else {
            UiUtil.error("That email is already in this organization.");
        }
    }

    /**
     * "Sign in" link back to the login screen.
     */
    @FXML
    private void handleSignIn() {
        app.showLogin();
    }
}
