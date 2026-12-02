package edu.utsa.cs3443.orghubprojectv2.model;

import edu.utsa.cs3443.orghubprojectv2.util.TextUtil;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds every membership row in memory and keeps members.csv in sync after each change.
 * Also handles password hashing and checking. A password is shared by email across
 * all of that person's organizations, so people only remember one password.
 */
public class MemberManager {

    private final List<User> members;
    private final MemberFileHandler fileHandler;

    /**
     * Creates a manager and loads the existing rows.
     *
     * @param fileHandler reads and writes the data file
     */
    public MemberManager(MemberFileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.members = fileHandler.load();
    }

    /**
     * Factory: creates the right User subclass for a role name (defaults to Member).
     * Used both when loading the file and when a role is changed.
     *
     * @param role  the role name (Member, Officer or Admin)
     * @param id    the membership id
     * @param name  the person's name
     * @param email the email address
     * @param orgId the organization id
     * @return a new object of the matching subclass
     */
    public static User buildMember(String role, int id, String name, String email, int orgId) {
        if (role.equalsIgnoreCase("admin")) {
            return new Admin(id, name, email, orgId);
        }
        if (role.equalsIgnoreCase("officer")) {
            return new Officer(id, name, email, orgId);
        }
        return new Member(id, name, email, orgId);
    }

    /**
     * @return the next unused membership id (highest existing id + 1)
     */
    private int nextId() {
        int max = 0;
        for (User member : members) {
            max = Math.max(max, member.getId());
        }
        return max + 1;
    }

    /**
     * Returns the SHA-256 hash of a password as a hex string. Plain passwords are never stored.
     *
     * @param password the plain-text password
     * @return the hash
     */
    public static String hash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is required by every Java runtime, so this should never happen.
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /**
     * True if this email has already set a password in any organization.
     *
     * @param email the email address
     * @return true if a password hash exists
     */
    public boolean hasPassword(String email) {
        for (User member : findByEmail(email)) {
            if (!member.getPasswordHash().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * True if the password matches the stored hash for this email.
     *
     * @param email    the email address
     * @param password the plain-text password
     * @return true if any membership row for this email has the matching hash
     */
    public boolean checkPassword(String email, String password) {
        String hash = hash(password);
        for (User member : findByEmail(email)) {
            if (member.getPasswordHash().equals(hash)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Saves a password hash on every membership row that uses this email.
     *
     * @param email    the email address
     * @param password the plain-text password
     */
    public void setPassword(String email, String password) {
        String hash = hash(password);
        for (User member : findByEmail(email)) {
            member.setPasswordHash(hash);
        }
        fileHandler.save(members);
    }

    /**
     * Finds a member by id within one organization.
     *
     * @param id    the membership id
     * @param orgId the organization id
     * @return the member, or null if not found
     */
    public User findById(int id, int orgId) {
        for (User member : members) {
            if (member.getId() == id && member.getOrgId() == orgId) {
                return member;
            }
        }
        return null;
    }

    /**
     * @return true when there are no membership rows at all (triggers first-Admin setup)
     */
    public boolean isEmpty() {
        return members.isEmpty();
    }

    /**
     * All membership rows for an email, ignoring case.
     *
     * @param email the email address
     * @return the matching rows (empty if none)
     */
    public List<User> findByEmail(String email) {
        List<User> result = new ArrayList<>();
        for (User member : members) {
            if (member.getEmail().equalsIgnoreCase(email)) {
                result.add(member);
            }
        }
        return result;
    }

    /**
     * All members of one organization.
     *
     * @param orgId the organization id
     * @return the matching rows (empty if none)
     */
    public List<User> getMembersForOrg(int orgId) {
        List<User> result = new ArrayList<>();
        for (User member : members) {
            if (member.getOrgId() == orgId) {
                result.add(member);
            }
        }
        return result;
    }

    /**
     * True when this email already belongs to the organization.
     *
     * @param orgId the organization id
     * @param email the email address
     * @return true if the email is already in the organization
     */
    public boolean isMember(int orgId, String email) {
        for (User member : members) {
            if (member.getOrgId() == orgId && member.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds a member to an organization and saves the file.
     *
     * @param orgId the organization id
     * @param name  the person's name
     * @param email the email address
     * @param role  the role name (Member, Officer or Admin)
     * @return false if the email is already in that organization
     */
    public boolean addMember(int orgId, String name, String email, String role) {
        name = TextUtil.cleanCsv(name);
        email = TextUtil.cleanCsv(email);
        if (isMember(orgId, email)) {
            return false;
        }
        members.add(buildMember(role, nextId(), name, email, orgId));
        fileHandler.save(members);
        return true;
    }

    /**
     * Changes a member's name and/or role (blank keeps the old value) and saves.
     * The object is replaced because the role decides which subclass to use.
     *
     * @param id    the membership id
     * @param orgId the organization id
     * @param name  the new name, or blank to keep it
     * @param role  the new role, or blank to keep it
     * @return true if the member was found and updated
     */
    public boolean updateMember(int id, int orgId, String name, String role) {
        name = TextUtil.cleanCsv(name);
        for (int i = 0; i < members.size(); i++) {
            User member = members.get(i);
            if (member.getId() == id && member.getOrgId() == orgId) {
                String newName = name.isEmpty() ? member.getName() : name;
                String newRole = role.isEmpty() ? member.getRole() : role;
                User updated = buildMember(newRole, id, newName, member.getEmail(), orgId);
                updated.setPasswordHash(member.getPasswordHash());
                members.set(i, updated);
                fileHandler.save(members);
                return true;
            }
        }
        return false;
    }

    /**
     * Removes a member from one organization and saves.
     *
     * @param id    the membership id
     * @param orgId the organization id
     * @return true if the member was found and removed
     */
    public boolean removeMember(int id, int orgId) {
        for (int i = 0; i < members.size(); i++) {
            User member = members.get(i);
            if (member.getId() == id && member.getOrgId() == orgId) {
                members.remove(i);
                fileHandler.save(members);
                return true;
            }
        }
        return false;
    }
}
