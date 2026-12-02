package edu.utsa.cs3443.orghubprojectv2.controller;

import edu.utsa.cs3443.orghubprojectv2.OrgHubApp;
import edu.utsa.cs3443.orghubprojectv2.model.User;
import edu.utsa.cs3443.orghubprojectv2.util.UiUtil;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;

import java.util.List;

/**
 * Controller for shell-view.fxml: the sidebar, the user chip, the organization
 * switcher and the Events, Members and Settings pages included in the middle.
 * Holds no data itself.
 */
public class ShellController {

    @FXML private Label userInitialsLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Button userMenuButton;
    @FXML private ComboBox<User> organizationComboBox;
    @FXML private Button eventsButton;
    @FXML private Button membersButton;
    @FXML private Button settingsButton;

    // The pages stacked in the middle; only one is visible at a time.
    @FXML private Node eventsView;
    @FXML private Node membersView;
    @FXML private Node settingsView;

    // Controllers of the included pages (fx:include fx:id="eventsView", etc.).
    @FXML private EventsViewController eventsViewController;
    @FXML private MembersController membersViewController;
    @FXML private SettingsController settingsViewController;

    private OrgHubApp app;

    /** Who is logged in, and in which organization (one User row = one organization). */
    private User currentUser;

    /**
     * Fills the shell for a user who just signed in (or came back from another screen).
     *
     * @param app  the running application
     * @param user the signed-in user (one organization membership)
     */
    public void init(OrgHubApp app, User user) {
        this.app = app;
        this.currentUser = user;

        // The switcher lists the organizations this person belongs to.
        List<User> memberships = app.getMemberManager().findByEmail(user.getEmail());
        UiUtil.fillMembershipCombo(organizationComboBox, memberships, app.getOrgManager());
        organizationComboBox.setValue(user);
        organizationComboBox.setOnAction(e -> {
            User chosen = organizationComboBox.getValue();
            if (chosen != null) {
                currentUser = chosen;
                showUser();
                eventsViewController.setUser(chosen);
                membersViewController.setUser(chosen);
                settingsViewController.setUser(chosen);
                // The new organization may not make this person an admin, so leave Members.
                if (!chosen.isAdmin() && membersView.isVisible()) {
                    showEvents();
                }
            }
        });

        showUser();
        eventsViewController.init(app, user);
        membersViewController.init(app, user);
        settingsViewController.init(app, user, this::onOrganizationSaved);
        showEvents();
    }

    /**
     * Shows the Settings page (used when another screen's Settings button was clicked).
     */
    public void showSettings() {
        showPage(settingsView, settingsButton);
    }

    /**
     * Shows the Events page.
     */
    public void showEvents() {
        showPage(eventsView, eventsButton);
    }

    /**
     * Shows the Members page. Only admins may open it, so for anyone else this shows Events.
     */
    public void showMembers() {
        if (!currentUser.isAdmin()) {
            showEvents();
            return;
        }
        membersViewController.refresh();
        showPage(membersView, membersButton);
    }

    /**
     * Makes one of the stacked pages visible, hides the others and highlights its
     * sidebar button.
     *
     * @param page   the page to show
     * @param button the sidebar button of that page
     */
    private void showPage(Node page, Button button) {
        for (Node node : new Node[] {eventsView, membersView, settingsView}) {
            node.setVisible(node == page);
            node.setManaged(node == page);
        }
        setActive(button);
    }

    /**
     * "Events" in the sidebar.
     */
    @FXML
    private void onEventsClick() {
        showEvents();
    }

    /**
     * "Members" in the sidebar (only visible to admins).
     */
    @FXML
    private void onMembersClick() {
        showMembers();
    }

    /**
     * "Settings" in the sidebar.
     */
    @FXML
    private void onSettingsClick() {
        showSettings();
    }

    /**
     * "Overview" in the sidebar.
     */
    @FXML
    private void onOverviewClick() {
        app.showOverview(currentUser);
    }

    /**
     * The "..." button next to the user's name: a small menu with Join an organization
     * and Sign out.
     */
    @FXML
    private void onUserMenuClick() {
        MenuItem join = new MenuItem("Join an organization...");
        join.setOnAction(e -> {
            if (app.joinOrganization(currentUser, userMenuButton)) {
                onOrganizationSaved(); // redraw the switcher so the new organization shows up
            }
        });
        MenuItem signOut = new MenuItem("Sign out");
        signOut.setOnAction(e -> app.showLogin());
        new ContextMenu(join, signOut).show(userMenuButton, Side.TOP, 0, 0);
    }

    /**
     * Called after Settings saved the organization: redraws the name in the switcher
     * and on the Events page.
     */
    private void onOrganizationSaved() {
        // Changing the items would fire the switcher's action, so pause it while refreshing.
        EventHandler<ActionEvent> handler = organizationComboBox.getOnAction();
        organizationComboBox.setOnAction(null);
        UiUtil.fillMembershipCombo(organizationComboBox,
                app.getMemberManager().findByEmail(currentUser.getEmail()),
                app.getOrgManager());
        organizationComboBox.setValue(currentUser);
        organizationComboBox.setOnAction(handler);
        eventsViewController.setUser(currentUser);
        membersViewController.setUser(currentUser);
    }

    /**
     * Highlights one sidebar button (gold bar on the left) and un-highlights the others.
     *
     * @param active the button of the page that is showing
     */
    private void setActive(Button active) {
        for (Button button : new Button[] {eventsButton, membersButton, settingsButton}) {
            button.getStyleClass().remove("nav-item-active");
        }
        active.getStyleClass().add("nav-item-active");
    }

    /**
     * Updates the user chip for the current organization.
     */
    private void showUser() {
        userNameLabel.setText(currentUser.getName());
        userRoleLabel.setText(currentUser.getRoleDescription());
        userInitialsLabel.setText(currentUser.getInitials());

        // The Members tab (and its button) is only for admins.
        membersButton.setVisible(currentUser.isAdmin());
        membersButton.setManaged(currentUser.isAdmin());
    }
}
