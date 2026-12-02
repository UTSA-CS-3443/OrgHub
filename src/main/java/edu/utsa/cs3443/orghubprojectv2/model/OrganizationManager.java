package edu.utsa.cs3443.orghubprojectv2.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads organizations from organizations.csv (id,name,email) and saves changes.
 *
 * <p>Unlike events and members, this manager reads and writes its own file. The
 * format is small enough that a separate file-handler class would not add much.</p>
 */
public class OrganizationManager {

    private final List<Organization> organizations = new ArrayList<>();
    private final String filePath;
    private boolean loadFailed = false;

    /**
     * Creates a manager and loads the existing organizations.
     *
     * @param filePath the path of the data file
     */
    public OrganizationManager(String filePath) {
        this.filePath = filePath;
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                organizations.add(new Organization(
                        Integer.parseInt(parts[0]), parts[1], parts[2]));
            }
        } catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
            loadFailed = true;
            System.out.println("Error loading organizations: " + e.getMessage());
        }
    }

    /**
     * True when the file loaded fine but holds no organizations
     * (the register screen then lets the first user create an organization).
     *
     * @return true when there are no organizations and loading did not fail
     */
    public boolean isEmpty() {
        return organizations.isEmpty() && !loadFailed;
    }

    /**
     * Adds an organization with the next free id, saves the file and returns the new id.
     *
     * @param name  the organization name
     * @param email the contact email
     * @return the new organization id
     */
    public int addOrganization(String name, String email) {
        int id = nextId();
        organizations.add(new Organization(id, name, email));
        save();
        return id;
    }

    /**
     * @return the next unused organization id (highest existing id + 1)
     */
    private int nextId() {
        int max = 0;
        for (Organization organization : organizations) {
            max = Math.max(max, organization.getId());
        }
        return max + 1;
    }

    /**
     * Changes an organization's name and contact email and saves the file.
     *
     * @param id    the organization id
     * @param name  the new name
     * @param email the new contact email
     * @return true if the organization exists
     */
    public boolean updateOrganization(int id, String name, String email) {
        Organization organization = findById(id);
        if (organization == null) {
            return false;
        }
        organization.setName(name);
        organization.setContactEmail(email);
        save();
        return true;
    }

    /**
     * Writes every organization back to the data file.
     */
    private void save() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Organization organization : organizations) {
                writer.write(organization.toCsv() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving organizations: " + e.getMessage());
        }
    }

    /**
     * Finds an organization by id.
     *
     * @param id the organization id
     * @return the organization, or null if not found
     */
    public Organization findById(int id) {
        for (Organization organization : organizations) {
            if (organization.getId() == id) {
                return organization;
            }
        }
        return null;
    }

    /**
     * Organization name for an id.
     *
     * @param id the organization id
     * @return the name, or "Unknown" if the id is not found
     */
    public String getName(int id) {
        Organization organization = findById(id);
        return organization == null ? "Unknown" : organization.getName();
    }

    /**
     * @return all organizations (the live list, not a copy)
     */
    public List<Organization> getAll() {
        return organizations;
    }
}
