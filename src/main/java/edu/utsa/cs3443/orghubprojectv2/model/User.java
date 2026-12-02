package edu.utsa.cs3443.orghubprojectv2.model;

import java.util.Locale;

/**
 * One person's membership in ONE organization (one row of members.csv).
 * The same email can appear once per organization, each with its own role.
 * The concrete subclasses are {@link Member}, {@link Officer} and {@link Admin}.
 */
public abstract class User {

    private final int id;
    private final String name;
    private final String email;
    private final int orgId;

    /** SHA-256 hash of the password; empty until the person sets one on first login. */
    private String passwordHash = "";

    /**
     * Creates a new membership row.
     *
     * @param id    the membership id (unique across all organizations)
     * @param name  the person's name
     * @param email the person's email address
     * @param orgId the organization this membership belongs to
     */
    public User(int id, String name, String email, int orgId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.orgId = orgId;
    }

    /**
     * The role name saved to members.csv and shown in the UI: Member, Officer or Admin.
     */
    public abstract String getRole();

    /**
     * True for Officers and Admins, who may manage events and members.
     */
    public abstract boolean isOfficer();

    /**
     * True only for Admins, who alone may assign or change roles.
     */
    public boolean isAdmin() {
        return false;
    }

    /**
     * A friendlier version of {@link #getRole()} for the user chip in the UI.
     *
     * @return "Organization admin", "Organization officer" or "Member"
     */
    public String getRoleDescription() {
        if (isAdmin()) {
            return "Organization admin";
        }
        if (isOfficer()) {
            return "Organization officer";
        }
        return "Member";
    }

    /**
     * First letter of the first and last name, in capitals (e.g. "Clara Villatoro" -> "CV").
     * Used by the avatar circles in the sidebar and member list.
     *
     * @return up to two capital letters, or an empty string when there is no name
     */
    public String getInitials() {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return "";
        }
        String initials = parts[0].substring(0, 1);
        if (parts.length > 1) {
            initials += parts[parts.length - 1].substring(0, 1);
        }
        return initials.toUpperCase(Locale.US);
    }

    /**
     * @return the first word of the person's name
     */
    public String getFirstName() {
        String[] parts = name.trim().split("\\s+");
        return parts.length == 0 ? "" : parts[0];
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getOrgId() {
        return orgId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String hash) {
        this.passwordHash = hash;
    }

    /**
     * One line of members.csv: id,name,email,orgId,role,passwordHash.
     */
    public String toCsv() {
        return id + "," + name + "," + email + "," + orgId + "," + getRole() + "," + passwordHash;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " <" + email + "> - " + getRole();
    }
}
