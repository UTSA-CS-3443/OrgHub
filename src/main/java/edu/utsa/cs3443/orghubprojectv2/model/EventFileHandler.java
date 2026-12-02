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
 * Reads and writes events.csv. The file has no header row; each line is
 * id,orgId,title,date,time,location,description,type,organizer.
 */
public class EventFileHandler {

    private final String filePath;

    public EventFileHandler(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Loads all events; returns an empty list if the file is missing.
     *
     * @return the loaded events (empty if none)
     */
    public List<Event> load() {
        List<Event> events = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return events;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                int id = Integer.parseInt(parts[0]);
                int orgId = Integer.parseInt(parts[1]);
                events.add(EventManager.buildEvent(
                        parts[7], id, orgId, parts[2], parts[3], parts[4],
                        parts[5], parts[6], parts[8]));
            }
        } catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Error loading events: " + e.getMessage());
        }
        return events;
    }

    /**
     * Rewrites the whole file from the given list.
     *
     * @param events the events to save
     */
    public void save(List<Event> events) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Event event : events) {
                writer.write(event.toCsv() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving events: " + e.getMessage());
        }
    }
}
