package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * Officer role: can create, update and delete events and add, edit or remove members.
 * Cannot assign roles.
 */
public class Officer extends User {

    public Officer(int id, String name, String email, int orgId) {
        super(id, name, email, orgId);
    }

    @Override
    public String getRole() {
        return "Officer";
    }

    @Override
    public boolean isOfficer() {
        return true;
    }
}
