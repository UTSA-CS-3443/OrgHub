package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * Event of type Social.
 */
public class SocialEvent extends Event {

    public SocialEvent(int id, int orgId, String title, String date, String time,
                       String location, String description, String organizer) {
        super(id, orgId, title, date, time, location, description, organizer);
    }

    @Override
    public String getType() {
        return "Social";
    }

    @Override
    public String getReminder() {
        return "Reminder: Social - come hang out!";
    }
}
