package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * An organization (club) with an id, name and contact email.
 * Organizations are stored in data/organizations.csv.
 */
public class Organization {

    private final int id;
    private String name;
    private String contactEmail;

    /**
     * Creates a new organization.
     *
     * @param id           the organization id
     * @param name         the organization's name
     * @param contactEmail the organization's contact email
     */
    public Organization(int id, String name, String contactEmail) {
        this.id = id;
        this.name = name;
        this.contactEmail = contactEmail;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    /**
     * One line of organizations.csv: id,name,contactEmail.
     */
    public String toCsv() {
        return id + "," + name + "," + contactEmail;
    }

    @Override
    public String toString() {
        return name + " (" + contactEmail + ")";
    }
}
