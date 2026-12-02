package edu.utsa.cs3443.orghubprojectv2;

import edu.utsa.cs3443.orghubprojectv2.controller.LoginScreenController;
import edu.utsa.cs3443.orghubprojectv2.controller.OverviewScreenController;
import edu.utsa.cs3443.orghubprojectv2.controller.RegisterScreenController;
import edu.utsa.cs3443.orghubprojectv2.controller.ShellController;
import edu.utsa.cs3443.orghubprojectv2.model.DataFiles;
import edu.utsa.cs3443.orghubprojectv2.model.EventFileHandler;
import edu.utsa.cs3443.orghubprojectv2.model.EventManager;
import edu.utsa.cs3443.orghubprojectv2.model.MemberFileHandler;
import edu.utsa.cs3443.orghubprojectv2.model.MemberManager;
import edu.utsa.cs3443.orghubprojectv2.model.Organization;
import edu.utsa.cs3443.orghubprojectv2.model.OrganizationManager;
import edu.utsa.cs3443.orghubprojectv2.model.User;
import edu.utsa.cs3443.orghubprojectv2.util.UiUtil;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The JavaFX application. It owns the three managers, loads the data files, and
 * switches between the login, register, overview and shell screens.
 *
 * <p>Every screen's controller receives this object, so controllers can reach the
 * managers and ask the app to show another screen. Think of this class as the
 * "navigation hub" of the program.</p>
 */
public class OrgHubApp extends Application {

    private Stage stage;
    private EventManager eventManager;
    private MemberManager memberManager;
    private OrganizationManager orgManager;

    /**
     * Loads the data and shows the login screen.
     *
     * @param primaryStage the main window
     */
    @Override
    public void start(Stage primaryStage) {
        if (!new File(DataFiles.DIRECTORY).isDirectory()) {
            System.out.println("Could not find the data folder. Run the program from the project root: "
                    + new File("").getAbsolutePath());
            Platform.exit();
            return;
        }

        eventManager = new EventManager(new EventFileHandler(DataFiles.EVENTS));
        memberManager = new MemberManager(new MemberFileHandler(DataFiles.MEMBERS));
        orgManager = new OrganizationManager(DataFiles.ORGANIZATIONS);

        stage = primaryStage;
        stage.setTitle("OrgHub - Student Organization Management");
        showLogin();
        stage.show();
    }

    /**
     * Shows the login screen.
     */
    public void showLogin() {
        LoginScreenController controller = swap("login-screen.fxml");
        controller.init(this);
    }

    /**
     * Shows the create-account screen.
     */
    public void showRegister() {
        RegisterScreenController controller = swap("register-screen.fxml");
        controller.init(this);
    }

    /**
     * Shows the overview screen for a signed-in user.
     *
     * @param user the signed-in user (one organization membership)
     */
    public void showOverview(User user) {
        OverviewScreenController controller = swap("overview-screen.fxml");
        controller.init(this, user);
    }

    /**
     * Shows the shell (sidebar, organization switcher and Events page) for a signed-in user.
     *
     * @param user the signed-in user (one organization membership)
     */
    public void showShell(User user) {
        showShell(user, ShellController::showEvents);
    }

    /**
     * Shows the shell with the Members page open, for a signed-in admin.
     *
     * @param user the signed-in user (one organization membership)
     */
    public void showMembers(User user) {
        showShell(user, ShellController::showMembers);
    }

    /**
     * Shows the shell with the Settings page open, for a signed-in user.
     *
     * @param user the signed-in user (one organization membership)
     */
    public void showSettings(User user) {
        showShell(user, ShellController::showSettings);
    }

    /**
     * Loads the shell once and then opens the requested page.
     * The three public methods above only differ in which page they open.
     *
     * @param user     the signed-in user
     * @param openPage a method reference such as {@code ShellController::showMembers}
     */
    private void showShell(User user, Consumer<ShellController> openPage) {
        ShellController controller = swap("shell-view.fxml");
        controller.init(this, user);
        openPage.accept(controller);
    }

    /**
     * Lets a signed-in person pick an organization they are not in yet and joins it
     * as a regular Member.
     *
     * @param user  the signed-in user (any one of their memberships)
     * @param owner any node in the window that opens the dialog
     * @return true if the person joined an organization
     */
    public boolean joinOrganization(User user, Node owner) {
        // Organizations this person is not in yet.
        List<Organization> available = new ArrayList<>();
        for (Organization organization : orgManager.getAll()) {
            if (!memberManager.isMember(organization.getId(), user.getEmail())) {
                available.add(organization);
            }
        }

        if (available.isEmpty()) {
            UiUtil.info(owner.getScene().getWindow(), "Join an organization",
                    "You already belong to every organization.");
            return false;
        }

        ChoiceDialog<Organization> dialog = new ChoiceDialog<>(available.get(0), available);
        dialog.setTitle("Join an organization");
        dialog.setHeaderText("Choose an organization to join as a member.");
        dialog.setContentText("Organization:");
        dialog.initOwner(owner.getScene().getWindow());

        Optional<Organization> chosen = dialog.showAndWait();
        if (!chosen.isPresent()) {
            return false;
        }
        return memberManager.addMember(
                chosen.get().getId(), user.getName(), user.getEmail(), "Member");
    }

    /**
     * Opens a layout in its own modal window and waits until it is closed.
     *
     * @param fxml  the file name inside the layouts folder
     * @param title the window title
     * @param owner any node in the window that opens the dialog
     * @param setup fills the dialog's controller before it is shown
     * @return the dialog's controller, so the caller can read its result after it closes
     */
    public <T> T openDialog(String fxml, String title, Node owner, Consumer<T> setup) {
        FXMLLoader loader = loadLayout(fxml);
        Parent root = loadRoot(loader);
        T controller = loader.getController();
        setup.accept(controller);

        Stage dialog = new Stage();
        dialog.initOwner(owner.getScene().getWindow());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(title);
        dialog.setResizable(false);
        dialog.setScene(new Scene(root));
        dialog.showAndWait();
        return controller;
    }

    /**
     * Loads a layout and puts it in the main window.
     *
     * @param fxml the file name inside the layouts folder
     * @return the controller that the layout's fx:controller created
     */
    private <T> T swap(String fxml) {
        FXMLLoader loader = loadLayout(fxml);
        Parent root = loadRoot(loader);
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root));
        } else {
            stage.getScene().setRoot(root);
        }
        return loader.getController();
    }

    /**
     * Creates a loader for a file in the layouts folder.
     * Controllers use this when they load a small repeated piece (event cards, date groups).
     *
     * @param fileName the file name inside the layouts folder
     * @return the loader
     */
    public static FXMLLoader loadLayout(String fileName) {
        return new FXMLLoader(OrgHubApp.class.getResource("layouts/" + fileName));
    }

    /**
     * Loads a layout and turns the checked IOException into an unchecked one.
     *
     * @param loader the loader to run
     * @return the loaded root
     */
    public static Parent loadRoot(FXMLLoader loader) {
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + loader.getLocation(), e);
        }
    }

    /**
     * @return manages events
     */
    public EventManager getEventManager() {
        return eventManager;
    }

    /**
     * @return manages members and passwords
     */
    public MemberManager getMemberManager() {
        return memberManager;
    }

    /**
     * @return manages organizations
     */
    public OrganizationManager getOrgManager() {
        return orgManager;
    }
}
