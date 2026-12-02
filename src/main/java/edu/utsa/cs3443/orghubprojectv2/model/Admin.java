package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * Admin role: everything an Officer can do, plus assigning and changing roles.
 * Extends Officer so it inherits the officer permissions.
 */
public class Admin extends Officer {

    public Admin(int id, String name, String email, int orgId) {
        super(id, name, email, orgId);
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public boolean isAdmin() {
        return true;
    }
}
