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
 * Reads and writes members.csv (id,name,email,orgId,role,passwordHash).
 * The password column is optional so older 5-column rows still load.
 */
public class MemberFileHandler {

    private final String filePath;

    public MemberFileHandler(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Loads all membership rows; returns an empty list if the file is missing.
     *
     * @return the loaded rows (empty if none)
     */
    public List<User> load() {
        List<User> members = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return members;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                User member = MemberManager.buildMember(
                        parts[4], Integer.parseInt(parts[0]), parts[1], parts[2],
                        Integer.parseInt(parts[3]));
                if (parts.length > 5) {
                    member.setPasswordHash(parts[5]); // blank = no password set yet
                }
                members.add(member);
            }
        } catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Error loading members: " + e.getMessage());
        }
        return members;
    }

    /**
     * Rewrites the whole file from the given list.
     *
     * @param members the rows to save
     */
    public void save(List<User> members) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (User member : members) {
                writer.write(member.toCsv() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving members: " + e.getMessage());
        }
    }
}
