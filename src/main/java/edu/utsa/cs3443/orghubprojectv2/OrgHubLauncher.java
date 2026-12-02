package edu.utsa.cs3443.orghubprojectv2;

import javafx.application.Application;

/**
 * Entry point for the JavaFX version of OrgHub (the version used for the demo).
 *
 * <p>It is kept separate from {@link OrgHubApp} because a main class that extends
 * Application needs JavaFX on the module path in some IDEs. This small class avoids
 * that problem.</p>
 *
 * <p>Run from the project root so the relative data/ folder can be found.</p>
 */
public class OrgHubLauncher {

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        Application.launch(OrgHubApp.class, args);
    }
}
