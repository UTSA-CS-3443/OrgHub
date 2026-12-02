package edu.utsa.cs3443.orghubprojectv2.model;

import edu.utsa.cs3443.orghubprojectv2.util.DateUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Base class for an event that belongs to one organization (one row of events.csv).
 * Subclasses only differ in their event type and reminder text:
 * {@link MeetingEvent}, {@link WorkshopEvent}, {@link SocialEvent} and {@link VolunteerEvent}.
 *
 * <p>Events are Comparable so they can be sorted chronologically by date and time.</p>
 */
public abstract class Event implements Comparable<Event> {

    private final int id;
    private final int orgId;
    private String title;
    private String date;
    private String time;
    private String location;
    private String description;
    private String organizer;

    /**
     * Creates a new event.
     *
     * @param id          the event id (unique across all organizations)
     * @param orgId       the organization this event belongs to
     * @param title       the event title
     * @param date        the date in YYYY-MM-DD format
     * @param time        the time, e.g. 6:00 PM
     * @param location    the event location
     * @param description the event description
     * @param organizer   the name of the organizer
     */
    public Event(int id, int orgId, String title, String date, String time,
                 String location, String description, String organizer) {
        this.id = id;
        this.orgId = orgId;
        this.title = title;
        this.date = date;
        this.time = time;
        this.location = location;
        this.description = description;
        this.organizer = organizer;
    }

    /**
     * Event type name: Meeting, Workshop, Social or Volunteer.
     */
    public abstract String getType();

    /**
     * Reminder text shown in the event details window for this kind of event.
     */
    public abstract String getReminder();

    public int getId() {
        return id;
    }

    public int getOrgId() {
        return orgId;
    }

    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getOrganizer() {
        return organizer;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    /**
     * The event's date and time as a java.time value.
     * A date or time that cannot be read counts as the earliest date / midnight,
     * so one bad hand-edited row cannot break sorting.
     *
     * @return the date and time of the event
     */
    public LocalDateTime getDateTime() {
        LocalDate parsedDate = DateUtil.parseDate(date);
        LocalTime parsedTime = DateUtil.parseTime(time);
        return LocalDateTime.of(
                parsedDate == null ? LocalDate.MIN : parsedDate,
                parsedTime == null ? LocalTime.MIDNIGHT : parsedTime);
    }

    /**
     * Orders events chronologically by date, then time.
     */
    @Override
    public int compareTo(Event other) {
        return getDateTime().compareTo(other.getDateTime());
    }

    /**
     * One line of events.csv: id,orgId,title,date,time,location,description,type,organizer.
     */
    public String toCsv() {
        return id + "," + orgId + "," + title + "," + date + "," + time + "," + location + ","
                + description + "," + getType() + "," + organizer;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + title + " (" + getType() + ") - " + date + " " + time
                + " @ " + location + "\n     " + description + " | Organizer: " + organizer;
    }
}
