package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * Event of type Workshop.
 */
public class WorkshopEvent extends Event {

    public WorkshopEvent(int id, int orgId, String title, String date, String time,
                         String location, String description, String organizer) {
        super(id, orgId, title, date, time, location, description, organizer);
    }

    @Override
    public String getType() {
        return "Workshop";
    }

    @Override
    public String getReminder() {
        return "Reminder: Workshop - bring anything you need to follow along.";
    }
}
