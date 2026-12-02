package edu.utsa.cs3443.orghubprojectv2.controller;

import edu.utsa.cs3443.orghubprojectv2.OrgHubApp;
import edu.utsa.cs3443.orghubprojectv2.model.User;
import edu.utsa.cs3443.orghubprojectv2.util.UiUtil;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Controller for members-view.fxml: lists everyone in the current organization
 * and lets an admin make another member an admin or take that status away, add
 * people from other organizations, and remove members.
 *
 * <p>Only admins can open this page (the shell hides the button for everyone
 * else). Included in shell-view.fxml.</p>
 */
public class MembersController {

    @FXML private Label organizationCaptionLabel;
    @FXML private Label statusLabel;
    @FXML private VBox membersContainer;
    @FXML private VBox addMemberBox;
    @FXML private TextField addEmailField;

    private OrgHubApp app;

    /** Who is logged in, and in which organization (one User row = one organization). */
    private User currentUser;

    /**
     * Gives the page access to the managers and shows the user's organization.
     *
     * @param app  the running application
     * @param user the signed-in user (one organization membership)
     */
    public void init(OrgHubApp app, User user) {
        this.app = app;
        setUser(user);
    }

    /**
     * Switches to another organization of the same person and reloads the list.
     *
     * @param user the membership in the chosen organization
     */
    public void setUser(User user) {
        this.currentUser = user;
        statusLabel.setText("");
        refresh();
    }

    /**
     * Rebuilds the list of members from the member manager (admins first, then by name).
     */
    public void refresh() {
        organizationCaptionLabel.setText(
                app.getOrgManager().getName(currentUser.getOrgId()).toUpperCase());
        membersContainer.getChildren().clear();

        // Only admins may see or change members.
        addMemberBox.setVisible(currentUser.isAdmin());
        addMemberBox.setManaged(currentUser.isAdmin());
        if (!currentUser.isAdmin()) {
            return;
        }

        List<User> members = new ArrayList<>(
                app.getMemberManager().getMembersForOrg(currentUser.getOrgId()));
        members.sort(Comparator.comparing((User member) -> !member.isAdmin())
                .thenComparing(member -> member.getName().toLowerCase()));
        for (User member : members) {
            membersContainer.getChildren().add(buildRow(member));
        }
    }

    /**
     * Builds one row: avatar, name and email, role, and the admin/remove buttons.
     *
     * @param member the person this row shows
     * @return the finished row
     */
    private HBox buildRow(User member) {
        Label initialsLabel = new Label(member.getInitials());
        initialsLabel.getStyleClass().add("avatar-text");
        StackPane avatar = new StackPane(initialsLabel);
        avatar.getStyleClass().add("avatar");
        avatar.setMinSize(34, 34);
        avatar.setPrefSize(34, 34);

        boolean isYou = member.getId() == currentUser.getId();
        Label name = new Label(isYou ? member.getName() + " (you)" : member.getName());
        name.getStyleClass().add("member-name");
        Label email = new Label(member.getEmail());
        email.getStyleClass().add("muted");
        VBox text = new VBox(2, name, email);
        text.setAlignment(Pos.CENTER_LEFT);

        Label role = new Label(member.getRole());
        role.getStyleClass().add("role-badge");
        if (member.isAdmin()) {
            role.getStyleClass().add("role-badge-admin");
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(12, avatar, text, spacer, role);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 18, 14, 18));
        row.getStyleClass().add("member-row");

        // You cannot change your own role, so an organization always keeps at least one admin.
        if (!isYou) {
            Button adminButton = new Button(member.isAdmin() ? "Remove admin" : "Make admin");
            adminButton.getStyleClass().add("secondary-button");
            adminButton.setMinWidth(110);
            adminButton.setOnAction(e -> {
                if (member.isAdmin()) {
                    removeAdmin(member);
                } else {
                    makeAdmin(member);
                }
            });
            Button removeButton = new Button("Remove");
            removeButton.getStyleClass().add("secondary-button");
            removeButton.setOnAction(e -> removeMember(member));
            row.getChildren().addAll(adminButton, removeButton);
        }
        return row;
    }

    /**
     * Gives another member admin status and saves it.
     *
     * @param member the person to promote
     */
    private void makeAdmin(User member) {
        if (!currentUser.isAdmin()) {
            return;
        }
        if (app.getMemberManager().updateMember(
                member.getId(), member.getOrgId(), "", "Admin")) {
            UiUtil.setStatus(statusLabel, member.getName() + " is now an admin.", false);
        } else {
            UiUtil.setStatus(statusLabel, "Could not update " + member.getName() + ".", true);
        }
        refresh();
    }

    /**
     * Takes admin status away from another admin (they become a regular Member)
     * after asking for confirmation.
     *
     * @param member the person to demote
     */
    private void removeAdmin(User member) {
        if (!currentUser.isAdmin()) {
            return;
        }
        boolean confirmed = UiUtil.confirm(
                membersContainer.getScene().getWindow(),
                "Remove admin",
                "Remove admin status from " + member.getName() + "?",
                member.getName() + " will become a regular member and lose admin access.");
        if (!confirmed) {
            return;
        }
        if (app.getMemberManager().updateMember(
                member.getId(), member.getOrgId(), "", "Member")) {
            UiUtil.setStatus(statusLabel,
                    member.getName() + " is no longer an admin.", false);
        } else {
            UiUtil.setStatus(statusLabel, "Could not update " + member.getName() + ".", true);
        }
        refresh();
    }

    /**
     * "Add member" button: adds someone who already has an account in another
     * organization to this one as a regular member.
     */
    @FXML
    private void handleAddMember() {
        if (!currentUser.isAdmin()) {
            return;
        }
        String email = addEmailField.getText().trim();
        if (email.isEmpty()) {
            UiUtil.setStatus(statusLabel,
                    "Enter the email of the person you want to add.", true);
            return;
        }
        List<User> existing = app.getMemberManager().findByEmail(email);
        if (existing.isEmpty()) {
            UiUtil.setStatus(statusLabel,
                    "No OrgHub account uses that email. They need to create an account first.", true);
            return;
        }
        User person = existing.get(0);
        if (app.getMemberManager().addMember(
                currentUser.getOrgId(), person.getName(), person.getEmail(), "Member")) {
            UiUtil.setStatus(statusLabel,
                    person.getName() + " was added as a member.", false);
            addEmailField.clear();
        } else {
            UiUtil.setStatus(statusLabel,
                    person.getName() + " is already in this organization.", true);
        }
        refresh();
    }

    /**
     * Removes a person from this organization after asking for confirmation.
     * Their accounts in other organizations are not touched.
     *
     * @param member the person to remove
     */
    private void removeMember(User member) {
        if (!currentUser.isAdmin()) {
            return;
        }
        boolean confirmed = UiUtil.confirm(
                membersContainer.getScene().getWindow(),
                "Remove member",
                "Remove " + member.getName() + " from this organization?",
                "They will lose access to this organization. "
                        + "Their other organizations are not affected.");
        if (!confirmed) {
            return;
        }
        if (app.getMemberManager().removeMember(member.getId(), member.getOrgId())) {
            UiUtil.setStatus(statusLabel, member.getName() + " was removed.", false);
        } else {
            UiUtil.setStatus(statusLabel, "Could not remove " + member.getName() + ".", true);
        }
        refresh();
    }
}
