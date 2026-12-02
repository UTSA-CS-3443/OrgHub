package edu.utsa.cs3443.orghubprojectv2.controller;

import edu.utsa.cs3443.orghubprojectv2.OrgHubApp;
import edu.utsa.cs3443.orghubprojectv2.model.Event;
import edu.utsa.cs3443.orghubprojectv2.model.User;
import edu.utsa.cs3443.orghubprojectv2.util.DateUtil;
import edu.utsa.cs3443.orghubprojectv2.util.UiUtil;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.VBox;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for overview-screen.fxml.
 *
 * <p>Shows upcoming events from every organization the user belongs to, grouped
 * by date. Holds no data itself; it reads from EventManager, MemberManager and
 * OrganizationManager through the app.</p>
 */
public class OverviewScreenController {

    @FXML private Label avatarInitialsLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Button userMenuButton;
    @FXML private ComboBox<User> organizationSwitcher;
    @FXML private Label greetingLabel;
    @FXML private Label summaryLabel;
    @FXML private VBox eventsContainer;
    @FXML private VBox emptyState;
    @FXML private Button createEventButton;
    @FXML private Button membersNavButton;

    private OrgHubApp app;

    /** Who is logged in, and in which organization (one User row = one organization). */
    private User currentUser;

    /**
     * Fills the screen for a user who just signed in.
     *
     * @param app  the running application
     * @param user the signed-in user (one organization membership)
     */
    public void init(OrgHubApp app, User user) {
        this.app = app;
        this.currentUser = user;

        // The switcher lists the organizations this person belongs to.
        List<User> memberships = app.getMemberManager().findByEmail(user.getEmail());
        UiUtil.fillMembershipCombo(organizationSwitcher, memberships, app.getOrgManager());
        organizationSwitcher.setValue(user);
        organizationSwitcher.setOnAction(e -> {
            User chosen = organizationSwitcher.getValue();
            if (chosen != null) {
                currentUser = chosen;
                showUser();
            }
        });

        showUser();
        showEvents(memberships);
    }

    /**
     * The "..." button next to the user's name: a small menu with Join an organization
     * and Sign out.
     */
    @FXML
    private void handleUserMenu() {
        MenuItem join = new MenuItem("Join an organization...");
        join.setOnAction(e -> {
            if (app.joinOrganization(currentUser, userMenuButton)) {
                // Reload so the switcher lists the new organization.
                app.showOverview(currentUser);
            }
        });
        MenuItem signOut = new MenuItem("Sign out");
        signOut.setOnAction(e -> app.showLogin());
        new ContextMenu(join, signOut).show(userMenuButton, Side.TOP, 0, 0);
    }

    /**
     * "Events" in the sidebar, the "Current organization" link and "Create an event":
     * all open the Events page for the current organization.
     */
    @FXML
    private void handleEventsNav() {
        app.showShell(currentUser);
    }

    /**
     * "Members" in the sidebar (only visible to admins): opens the shell with the
     * Members page showing.
     */
    @FXML
    private void handleMembersNav() {
        app.showMembers(currentUser);
    }

    /**
     * "Settings" in the sidebar: opens the shell with the Settings page showing.
     */
    @FXML
    private void handleSettingsNav() {
        app.showSettings(currentUser);
    }

    /**
     * Updates everything that depends on who is signed in and which organization is current.
     */
    private void showUser() {
        String name = currentUser.getName();
        userNameLabel.setText(name);
        userRoleLabel.setText(currentUser.getRoleDescription());
        avatarInitialsLabel.setText(currentUser.getInitials());
        greetingLabel.setText(greeting() + ", " + currentUser.getFirstName() + ".");

        // Only officers can create events.
        createEventButton.setVisible(currentUser.isOfficer());
        createEventButton.setManaged(currentUser.isOfficer());

        // The Members tab (and its button) is only for admins.
        membersNavButton.setVisible(currentUser.isAdmin());
        membersNavButton.setManaged(currentUser.isAdmin());
    }

    /**
     * Builds the date groups and event cards, or shows the empty state when there
     * are no events.
     *
     * @param memberships the user's memberships, one per organization
     */
    private void showEvents(List<User> memberships) {
        List<Integer> orgIds = new ArrayList<>();
        for (User membership : memberships) {
            orgIds.add(membership.getOrgId());
        }
        List<Event> events = app.getEventManager().getEventsForOrgs(orgIds);
        Collections.sort(events); // by date, then time

        // Group by date, keeping the sorted order.
        Map<String, List<Event>> byDate = new LinkedHashMap<>();
        for (Event event : events) {
            byDate.computeIfAbsent(event.getDate(), key -> new ArrayList<>()).add(event);
        }

        eventsContainer.getChildren().clear();
        for (Map.Entry<String, List<Event>> day : byDate.entrySet()) {
            eventsContainer.getChildren().add(
                    buildDateGroup(day.getKey(), day.getValue()));
        }

        emptyState.setVisible(events.isEmpty());
        emptyState.setManaged(events.isEmpty());
        summaryLabel.setText(summary(events.size(), memberships.size()));
    }

    /**
     * Loads one date-group.fxml and fills it with that day's event cards.
     *
     * @param date the date in YYYY-MM-DD format
     * @param day  the events on that date
     * @return the loaded group
     */
    private Parent buildDateGroup(String date, List<Event> day) {
        FXMLLoader loader = OrgHubApp.loadLayout("date-group.fxml");
        Parent group = OrgHubApp.loadRoot(loader);
        DateGroupController controller = loader.getController();
        controller.setGroup(heading(date), day.size());
        for (Event event : day) {
            controller.addCard(buildEventCard(event));
        }
        return group;
    }

    /**
     * Loads one event-card.fxml and fills it from an event.
     *
     * @param event the event to show
     * @return the loaded card
     */
    private Parent buildEventCard(Event event) {
        FXMLLoader loader = OrgHubApp.loadLayout("event-card.fxml");
        Parent card = OrgHubApp.loadRoot(loader);
        EventCardController controller = loader.getController();
        controller.setEvent(event, app.getOrgManager().getName(event.getOrgId()));
        return card;
    }

    /**
     * Date heading text such as "Sunday, November 8". Falls back to the raw text
     * if it is not a date.
     *
     * @param date the date in YYYY-MM-DD format
     * @return the heading text
     */
    private static String heading(String date) {
        return DateUtil.formatDate(date, "EEEE, MMMM d", date);
    }

    /**
     * Summary line under the greeting.
     *
     * @param eventCount how many events are listed
     * @param orgCount   how many organizations the user belongs to
     * @return the text, e.g. "You have 4 upcoming events across your organizations."
     */
    private static String summary(int eventCount, int orgCount) {
        if (eventCount == 0) {
            return "You have no upcoming events.";
        }
        String text = "You have " + eventCount + " upcoming "
                + (eventCount == 1 ? "event" : "events");
        return orgCount > 1 ? text + " across your organizations." : text + ".";
    }

    /**
     * @return "Good morning", "Good afternoon" or "Good evening" for the current time
     */
    private static String greeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        }
        return hour < 18 ? "Good afternoon" : "Good evening";
    }
}
