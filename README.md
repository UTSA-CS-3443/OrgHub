# OrgHub

OrgHub is a desktop application that helps student organizations manage their events and members in one place. Many student organizations spread their activity across GroupMe/Discord, Google Sheets, Google Calendar, and social media, which makes it easy for officers to lose track of things and for members to miss updates. OrgHub brings that into a single, simple interface.

Officers can create, view, update, and delete organization events, and members can see upcoming events and their details. One account can belong to several organizations with a different role in each (Member, Officer, or Admin). All data is saved in local CSV files, so no database is needed.

Built by team **Ctrl Alt Elite** for **UTSA CS 3443** during Fall 2026.

## Contributors

* Dennis Morgan
* Brandon Ikwuagwu
* Eddy Kwessi
* Clara Villatoro

## UML diagram

[View the OrgHub UML diagram](UMLDiagram/OrgHub_UML.violet.pdf)

## Features

* Create an account, sign in, and join an organization
* The very first account ever created becomes an **Admin**, and if no organization exists yet, that first user creates one during sign-up
* Belong to several organizations with a different role in each
* Overview screen showing upcoming events from every organization, grouped by date
* Browse events, filter by type (Meeting, Workshop, Social, Volunteer), search, and open event details
* Officers and admins can create, edit, and delete events (deleting asks for confirmation)
* Admins can view members, add existing accounts, remove members, and promote or demote other admins
* Officers and admins can edit the organization's name and contact email in Settings
* Passwords are stored as SHA-256 hashes, never as plain text
* Changes are saved automatically to local CSV files and reloaded when the app starts
* 
**NOTES:**

* An admin cannot change their own role, so an organization always keeps at least one admin.
* New accounts that join an existing organization start as a **Member**. An admin can change their role later.

## Requirements

* **JDK 21 or newer** (JDK 21 recommended), because the project uses JavaFX 21
* **IntelliJ IDEA** for the setup instructions below (running from a terminal with Maven also works)
* **Internet access** for the first run so Maven can download JavaFX; the app works offline afterward
* The included **`data` folder**, containing `events.csv`, `members.csv`, and `organizations.csv`, kept in the project root
* **Git** if cloning the repository; alternatively, download and extract the ZIP from GitHub

## Getting started in IntelliJ IDEA

1. Clone the repository in your terminal

   ```bash
   git clone https://github.com/UTSA-CS-3443/OrgHub.git
   ```
2. Open the cloned project folder (the one containing `pom.xml`) in IntelliJ IDEA and allow Maven dependencies to load
3. Make sure JDK 21 or newer is selected under **File > Project Structure > Project SDK**
4. Open `src/main/java/edu/utsa/cs3443/orghubprojectv2/OrgHubLauncher.java` and run it

Always run the app from the **project root** (the folder containing `pom.xml` and `data`). If the console prints "Could not find the data folder", set the run configuration's **Working directory** to the project root.

## First-time use

The included `members.csv` and `organizations.csv` start empty on purpose, so you set up your own account:

1. On the sign-in screen, choose to create an account
2. Enter your name, email, and a password (6 or more characters)
3. Because no organizations exist yet, the screen asks for a **new organization name and contact email** instead of an organization dropdown
4. Create the account, then sign in. You are the **Admin** of the new organization and can manage events, members, and settings

After that, anyone who creates an account picks an existing organization from the dropdown and joins as a Member.

## Using the application

1. Sign in (or create an account, see **First-time use**)
2. The **Overview** shows upcoming events from all of your organizations
3. Open **Events** to filter by type, search, and click an event for its details
4. Officers and admins use **Create event** to add an event, and the edit and delete options on an event to change or remove it
5. Admins open **Members** to manage who is in the organization and what role they have
6. Officers and admins open **Settings** to change the organization's name and contact email
7. If you belong to more than one organization, switch between them with the dropdown in the top-right corner

## Known issues

* pom.xml may not point to the correct main class. Make sure the ><mainClass> configuration entry in the pom.xml looks like this:
```xml
<mainClass>
   edu.utsa.cs3443.orghubprojectv2.OrgHubLauncher
</mainClass>
```
* The app must be started from the project root, with the `pom.xml` file and `data` folder present, as described in the setup instructions
* In IntelliJ IDEA, the project is sometimes not recognized as a Maven project or have it added after cloning (the run button is missing or red errors appear on JavaFX imports). To fix it, right-click `pom.xml` in the Project panel and choose **Add as Maven Project**. Wait for the dependencies to finish loading, then run `OrgHubLauncher` again. If issues persist, open the **Maven** tool window on the right panel in Intelij and click the **Sync All Maven Projects** button (the circular arrows icon). Wait again for the dependencies to finish loading, then run `OrgHubLauncher` again