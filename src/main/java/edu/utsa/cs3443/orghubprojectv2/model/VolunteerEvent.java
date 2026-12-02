package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * Event of type Volunteer.
 */
public class VolunteerEvent extends Event {

    public VolunteerEvent(int id, int orgId, String title, String date, String time,
                          String location, String description, String organizer) {
        super(id, orgId, title, date, time, location, description, organizer);
    }

    @Override
    public String getType() {
        return "Volunteer";
    }

    @Override
    public String getReminder() {
        return "Reminder: Volunteer event - wear comfortable clothes.";
    }
}
