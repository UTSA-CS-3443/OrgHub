package edu.utsa.cs3443.orghubprojectv2.model;

/**
 * Event of type Meeting.
 */
public class MeetingEvent extends Event {

    public MeetingEvent(int id, int orgId, String title, String date, String time,
                        String location, String description, String organizer) {
        super(id, orgId, title, date, time, location, description, organizer);
    }

    @Override
    public String getType() {
        return "Meeting";
    }

    @Override
    public String getReminder() {
        return "Reminder: Meeting - arrive on time.";
    }
}
