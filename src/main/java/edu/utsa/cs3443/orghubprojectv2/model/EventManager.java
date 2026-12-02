package edu.utsa.cs3443.orghubprojectv2.model;

import edu.utsa.cs3443.orghubprojectv2.util.TextUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds every Event in memory and keeps events.csv in sync after each change.
 * All lookups are scoped to an organization so organizations never see each other's events.
 */
public class EventManager {

    private final List<Event> events;
    private final EventFileHandler fileHandler;

    /**
     * Creates a manager and loads the existing events.
     *
     * @param fileHandler reads and writes the data file
     */
    public EventManager(EventFileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.events = fileHandler.load();
    }

    /**
     * Factory: creates the right Event subclass for a type name (defaults to Meeting).
     * Used both when loading the file and when an event is created.
     *
     * @param type        the event type (Meeting, Workshop, Social or Volunteer)
     * @param id          the event id
     * @param orgId       the organization id
     * @param title       the event title
     * @param date        the date in YYYY-MM-DD format
     * @param time        the time, e.g. 6:00 PM
     * @param location    the event location
     * @param description the event description
     * @param organizer   the name of the organizer
     * @return a new object of the matching subclass
     */
    public static Event buildEvent(String type, int id, int orgId, String title, String date, String time,
                                   String location, String description, String organizer) {
        EventType eventType = EventType.fromString(type);
        if (eventType == null) {
            eventType = EventType.MEETING;
        }
        switch (eventType) {
            case WORKSHOP:
                return new WorkshopEvent(id, orgId, title, date, time, location, description, organizer);
            case SOCIAL:
                return new SocialEvent(id, orgId, title, date, time, location, description, organizer);
            case VOLUNTEER:
                return new VolunteerEvent(id, orgId, title, date, time, location, description, organizer);
            default:
                return new MeetingEvent(id, orgId, title, date, time, location, description, organizer);
        }
    }

    /**
     * True for Meeting, Workshop, Social or Volunteer (ignoring case).
     *
     * @param type the event type to check
     * @return true if the type is valid
     */
    public static boolean isValidType(String type) {
        return EventType.fromString(type) != null;
    }

    /**
     * @return the next unused event id (highest existing id + 1)
     */
    private int nextId() {
        int max = 0;
        for (Event event : events) {
            max = Math.max(max, event.getId());
        }
        return max + 1;
    }

    /**
     * Creates and saves a new event.
     *
     * @param orgId       the organization id
     * @param type        the event type (Meeting, Workshop, Social or Volunteer)
     * @param title       the event title
     * @param date        the date in YYYY-MM-DD format
     * @param time        the time, e.g. 6:00 PM
     * @param location    the event location
     * @param description the event description
     * @param organizer   the name of the organizer
     */
    public void createEvent(int orgId, String type, String title, String date, String time,
                            String location, String description, String organizer) {
        events.add(buildEvent(
                TextUtil.cleanCsv(type), nextId(), orgId,
                TextUtil.cleanCsv(title), TextUtil.cleanCsv(date), TextUtil.cleanCsv(time),
                TextUtil.cleanCsv(location), TextUtil.cleanCsv(description),
                TextUtil.cleanCsv(organizer)));
        fileHandler.save(events);
    }

    /**
     * @return every event in the system (all organizations)
     */
    public List<Event> getAllEvents() {
        return events;
    }

    /**
     * Finds an event by id within one organization.
     *
     * @param id    the event id
     * @param orgId the organization id
     * @return the event, or null if not found
     */
    public Event findById(int id, int orgId) {
        for (Event event : events) {
            if (event.getId() == id && event.getOrgId() == orgId) {
                return event;
            }
        }
        return null;
    }

    /**
     * Updates only the fields that are not blank, then saves.
     * Type and organizer are intentionally not changed by an edit.
     *
     * @param id          the event id
     * @param orgId       the organization id
     * @param title       the new title, or blank to keep it
     * @param date        the new date, or blank to keep it
     * @param time        the new time, or blank to keep it
     * @param location    the new location, or blank to keep it
     * @param description the new description, or blank to keep it
     * @return true if the event was found and updated
     */
    public boolean updateEvent(int id, int orgId, String title, String date, String time,
                               String location, String description) {
        Event event = findById(id, orgId);
        if (event == null) {
            return false;
        }
        title = TextUtil.cleanCsv(title);
        date = TextUtil.cleanCsv(date);
        time = TextUtil.cleanCsv(time);
        location = TextUtil.cleanCsv(location);
        description = TextUtil.cleanCsv(description);

        if (!title.isEmpty()) {
            event.setTitle(title);
        }
        if (!date.isEmpty()) {
            event.setDate(date);
        }
        if (!time.isEmpty()) {
            event.setTime(time);
        }
        if (!location.isEmpty()) {
            event.setLocation(location);
        }
        if (!description.isEmpty()) {
            event.setDescription(description);
        }
        fileHandler.save(events);
        return true;
    }

    /**
     * Deletes an event from one organization and saves.
     *
     * @param id    the event id
     * @param orgId the organization id
     * @return true if the event was found and deleted
     */
    public boolean deleteEvent(int id, int orgId) {
        Event event = findById(id, orgId);
        if (event == null) {
            return false;
        }
        events.remove(event);
        fileHandler.save(events);
        return true;
    }

    /**
     * All events of one organization, sorted by date.
     *
     * @param orgId the organization id
     * @return the matching events (empty if none)
     */
    public List<Event> getEventsForOrg(int orgId) {
        return searchEvents(orgId, "", "");
    }

    /**
     * Sorts events by date (YYYY-MM-DD sorts correctly as text).
     *
     * @param list the list to sort in place
     */
    private void sortByDate(List<Event> list) {
        Collections.sort(list, (a, b) -> a.getDate().compareTo(b.getDate()));
    }

    /**
     * Events of one organization filtered by type and keyword.
     * The keyword is matched against the title, location and organizer.
     *
     * @param orgId   the organization id
     * @param type    the event type, or blank for all types
     * @param keyword text to search for, or blank for no search
     * @return the matching events, sorted by date
     */
    public List<Event> searchEvents(int orgId, String type, String keyword) {
        List<Event> result = new ArrayList<>();
        for (Event event : events) {
            if (event.getOrgId() != orgId) {
                continue;
            }
            if (!type.isEmpty() && !event.getType().equalsIgnoreCase(type)) {
                continue;
            }
            String searchableText = (event.getTitle() + " " + event.getLocation() + " "
                    + event.getOrganizer()).toLowerCase();
            if (!keyword.isEmpty() && !searchableText.contains(keyword.toLowerCase())) {
                continue;
            }
            result.add(event);
        }
        sortByDate(result);
        return result;
    }

    /**
     * Events belonging to any of the given organizations, sorted by date.
     * Used by the overview, which combines all of a person's organizations.
     *
     * @param orgIds the organization ids to include
     * @return the matching events, sorted by date
     */
    public List<Event> getEventsForOrgs(List<Integer> orgIds) {
        List<Event> result = new ArrayList<>();
        for (Event event : events) {
            if (orgIds.contains(event.getOrgId())) {
                result.add(event);
            }
        }
        sortByDate(result);
        return result;
    }
}
