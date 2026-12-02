package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * Standard role: can view events and members but cannot change anything.
 */
public class Member extends User {

    public Member(int id, String name, String email, int orgId) {
        super(id, name, email, orgId);
    }

    @Override
    public String getRole() {
        return "Member";
    }

    @Override
    public boolean isOfficer() {
        return false;
    }
}
