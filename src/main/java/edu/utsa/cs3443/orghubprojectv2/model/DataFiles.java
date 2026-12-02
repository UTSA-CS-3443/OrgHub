package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * The data files used by the app. Keeping the paths here means a future change
 * (for example, moving the data folder) only has to be made in one place.
 *
 * <p>The organization file is spelled "organizations.csv" because that is the
 * name of the data file this project was given. The misspelling is intentional;
 * changing this constant is all that is needed to rename the file.</p>
 */
public final class DataFiles {

    /** Folder that holds the three CSV files, relative to the project root. */
    public static final String DIRECTORY = "data";

    public static final String EVENTS = DIRECTORY + "/events.csv";
    public static final String MEMBERS = DIRECTORY + "/members.csv";
    public static final String ORGANIZATIONS = DIRECTORY + "/organizations.csv";

    private DataFiles() {
        // constants only
    }
}
