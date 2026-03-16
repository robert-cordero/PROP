package classes;

import classes.User;
import classes.Admin;
import classes.Survey;
import classes.SurveyResponses;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * DomainController - controller class to manage Users, Admins, Surveys, Questions and SurveyResponses.
 * @author alex.sanfeliu
 * @version 1.0
 *
 * Behavior:
 * - Manages a global list of all surveys created (allSurveys).
 * - Manages an activeUser (session) and an activeSurvey.
 * - Survey management methods: create, edit (title/description), delete surveys.
 * These methods now operate on the activeUser and/or activeSurvey.
 * - Question management methods: add single-choice, multiple-choice, and open questions
 * to the activeSurvey, requiring an Admin activeUser.
 * 
 */
public class DomainController {
    private static String adminPassword = "admin123";
    private User activeUser;
    private Survey activeSurvey;
    
    /**
     * Global list of all surveys created in the application.
     */
    private ArrayList<Survey> allSurveys;

    /**
     * Default constructor, initializes the global survey list.
     */
    public DomainController() {
        this.allSurveys = new ArrayList<>();
        this.activeUser = null;
        this.activeSurvey = null;
    }


// --- Session Management Methods ---

    /**
     * Logs in a user, creating their instance and setting it as the activeUser.
     * If asAdmin is true, the password must match the admin password.
     *
     * @param username the username
     * @param id the user id
     * @param asAdmin whether to attempt login as admin
     * @param providedPassword password for admin check (can be null if not admin)
     * @return true if login was successful, false otherwise (e.g., bad admin pass)
     */
    public boolean logIn(String username, int id, boolean asAdmin, String providedPassword) {
        if (asAdmin) {
            String expected = getAdminPassword();
            if (expected.equals(providedPassword == null ? "" : providedPassword)) {
                this.activeUser = new Admin(username, id);
                System.out.println("Admin user " + username + " logged in.");
                return true;
            } else {
                System.out.println("Invalid admin password. Login failed.");
                this.activeUser = null;
                return false;
            }
        }
        this.activeUser = new User(username, id);
        System.out.println("User " + username + " logged in.");
        return true;
    }

    /**
     * Interactive console-guided user login.
     * Prompts for username, id, optional admin flag and admin password if requested.
     * Calls the logIn(...) method to set the activeUser.
     * @return true if login was successful, false otherwise.
     */
    @SuppressWarnings("resource")
    public boolean logInInteractive() {
        // deliberately not closing the Scanner because it wraps System.in
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        int id = 0;
        while (true) {
            System.out.print("Enter user id (integer): ");
            String idLine = scanner.nextLine().trim();
            try {
                id = Integer.parseInt(idLine);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer for id.");
            }
        }

        System.out.print("Log in as admin? (y/N): ");
        String yn = scanner.nextLine().trim();
        boolean asAdmin = false;
        String pwd = null;

        if (yn.equalsIgnoreCase("y") || yn.equalsIgnoreCase("yes")) {
            asAdmin = true;
            System.out.print("Enter admin password: ");
            pwd = scanner.nextLine();
        }

        // Call the instance method logIn
        return this.logIn(username, id, asAdmin, pwd);
    }

    /**
     * Logs out the currently active user.
     */
    public void logOut() {
        if (this.activeUser != null) {
            System.out.println("Logging out " + this.activeUser.getUsername() + ".");
            this.activeUser = null;
            this.activeSurvey = null; // Also clear active survey on logout
        } else {
            System.out.println("No user is currently logged in.");
        }
    }

    /**
     * Gets the currently active user.
     * @return The active User instance, or null if no one is logged in.
     */
    public User getActiveUser() {
        return this.activeUser;
    }

    /**
     * Create a user programmatically.
     * If asAdmin==true and providedPassword matches configured admin password,
     * returns an Admin instance; otherwise returns a regular User.
     *
     * @param username the username
     * @param id the user id
     * @param asAdmin whether the caller wants an admin account
     * @param providedPassword password provided for admin creation (may be null)
     * @return Admin or User instance depending on the password check
     */
    public static User createUser(String username, int id, boolean asAdmin, String providedPassword) {
        if (asAdmin) {
            String expected = getAdminPassword();
            if (expected.equals(providedPassword == null ? "" : providedPassword)) {
                return new Admin(username, id);
            } else {
                System.out.println("Invalid admin password provided. Creating regular User instead.");
                return new User(username, id);
            }
        }
        return new User(username, id);
    }

    /**
     * Interactive console-guided user creation.
     * Prompts for username, id, optional admin flag and admin password if requested.
     * @return created User or Admin
     */
    @SuppressWarnings("resource")
    public static User createUserInteractive() {
        // deliberately not closing the Scanner because it wraps System.in
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        int id = 0;
        while (true) {
            System.out.print("Enter user id (integer): ");
            String idLine = scanner.nextLine().trim();
            try {
                id = Integer.parseInt(idLine);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer for id.");
            }
        }

        System.out.print("Create as admin? (y/N): ");
        String yn = scanner.nextLine().trim();
        if (yn.equalsIgnoreCase("y") || yn.equalsIgnoreCase("yes")) {
            System.out.print("Enter admin password: ");
            String pwd = scanner.nextLine();
            String expected = getAdminPassword();
            if (expected.equals(pwd)) {
                System.out.println("Admin password accepted. Creating Admin user.");
                return new Admin(username, id);
            } else {
                System.out.println("Invalid admin password. Creating regular User instead.");
                return new User(username, id);
            }
        }

        return new User(username, id);
    }

    private static String getAdminPassword() {
        return adminPassword;
    }

    // ========== SURVEY MANAGEMENT METHODS ==========

    /**
     * Gets the globally stored list of all surveys.
     * @return The list of all surveys.
     */
    public ArrayList<Survey> getAllSurveys() {
        return this.allSurveys;
    }

    /**
     * Sets the provided survey as the currently active one for the controller.
     * @param survey The survey to set as active.
     */
    public void setActiveSurvey(Survey survey) {
        this.activeSurvey = survey;
        if (survey != null) {
            System.out.println("Active survey set to: " + survey.getTitle());
        } else {
            System.out.println("Active survey cleared.");
        }
    }

    /**
     * Sets the active survey by its index in the global list.
     * @param index The index (0-based) in the allSurveys list.
     * @return true if successful, false if index is out of bounds.
     */
    public boolean setActiveSurvey(int index) {
        if (index >= 0 && index < this.allSurveys.size()) {
            this.activeSurvey = this.allSurveys.get(index);
            System.out.println("Active survey set to: " + this.activeSurvey.getTitle());
            return true;
        } else {
            System.out.println("Invalid survey index.");
            return false;
        }
    }

    /**
     * Gets the currently active survey.
     * @return The active Survey, or null.
     */
    public Survey getActiveSurvey() {
        return this.activeSurvey;
    }

    /**
     * Create a new survey using the active Admin user.
     * The created survey is added to the global list and the admin's own list.
     * @param title the survey title
     * @param description the survey description
     * @return the created Survey, or null if active user is not an Admin
     */
    public Survey createSurvey(String title, String description) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can create surveys.");
            return null;
        }
        Admin admin = (Admin) this.activeUser;
        Survey survey = admin.createSurvey(); // Adds to admin's list
        survey.setTitle(title);
        survey.setDescription(description);
        this.allSurveys.add(survey); // Add to global list
        System.out.println("Survey '" + title + "' created and added to global list.");
        return survey;
    }

    /**
     * Create a new survey with default title and description using the active Admin user.
     * @return the created Survey, or null if active user is not an Admin
     */
    public Survey createSurvey() {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can create surveys.");
            return null;
        }
        Admin admin = (Admin) this.activeUser;
        Survey survey = admin.createSurvey(); // Adds to admin's list
        this.allSurveys.add(survey); // Add to global list
        System.out.println("Survey '" + survey.getTitle() + "' created and added to global list.");
        return survey;
    }

    /**
     * Interactive survey creation: prompts for title and description.
     * Uses the active Admin user.
     * @return the created Survey, or null if active user is not an Admin
     */
    @SuppressWarnings("resource")
    public Survey createSurveyInteractive() {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can create surveys.");
            return null;
        }
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter survey title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Enter survey description: ");
        String description = scanner.nextLine().trim();
        
        // Call the other instance method
        return createSurvey(title, description); 
    }

    /**
     * Edit the title of the active survey.
     * Requires the active user to be an Admin.
     * @param newTitle the new title
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean editSurveyTitle(String newTitle) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can edit surveys.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to edit.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.editSurveyTitle(this.activeSurvey, newTitle);
        return true;
    }

    /**
     * Edit the description of the active survey.
     * Requires the active user to be an Admin.
     * @param newDescription the new description
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean editSurveyDescription(String newDescription) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can edit surveys.");
            return false;
        }
         if (this.activeSurvey == null) {
            System.out.println("No active survey selected to edit.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.editSurveyDescription(this.activeSurvey, newDescription);
        return true;
    }

    /**
     * Interactive survey editing for the active survey.
     * Prompts whether to edit title or description.
     * Requires the active user to be an Admin.
     */
    @SuppressWarnings("resource")
    public void editSurveyInteractive() {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can edit surveys.");
            return;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to edit.");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("Editing survey: " + this.activeSurvey.getTitle());
        System.out.println("1. Edit title");
        System.out.println("2. Edit description");
        System.out.print("Choose option: ");
        String choice = scanner.nextLine().trim();

        if (choice.equals("1")) {
            System.out.print("Enter new title: ");
            String newTitle = scanner.nextLine().trim();
            editSurveyTitle(newTitle); // Uses activeSurvey
            System.out.println("Title updated successfully.");
        } else if (choice.equals("2")) {
            System.out.print("Enter new description: ");
            String newDescription = scanner.nextLine().trim();
            editSurveyDescription(newDescription); // Uses activeSurvey
            System.out.println("Description updated successfully.");
        } else {
            System.out.println("Invalid option.");
        }
    }

    /**
     * Delete the active survey.
     * Requires the active user to be an Admin and to be the owner of the survey.
     * This removes the survey from the Admin's list AND the global list.
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteSurvey() {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can delete surveys.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to delete.");
            return false;
        }

        Admin admin = (Admin) this.activeUser;
        Survey surveyToDelete = this.activeSurvey;

        // Try to delete from admin's list (this checks ownership)
        if (admin.deleteSurvey(surveyToDelete)) {
            // If successful, also remove from global list
            this.allSurveys.remove(surveyToDelete);
            this.activeSurvey = null; // Clear active survey
            System.out.println("Survey '" + surveyToDelete.getTitle() + "' deleted successfully.");
            return true;
        } else {
            // Admin did not own this survey
            System.out.println("Delete failed: Admin " + admin.getUsername() + " does not own survey '" + surveyToDelete.getTitle() + "'.");
            return false;
        }
    }

    /**
     * Get all surveys created by a specific Admin user.
     * This method remains static as it's a utility about a specific user,
     * not the controller's activeUser.
     * @param user the Admin user
     * @return ArrayList of surveys, or empty ArrayList if user is not an Admin
     */
    public static ArrayList<Survey> getSurveys(User user) {
        if (!(user instanceof Admin)) {
            System.out.println("Only Admin users have surveys.");
            return new ArrayList<>();
        }
        Admin admin = (Admin) user;
        return admin.getSurveys();
    }

    /**
     * Prints all surveys in the global 'allSurveys' list to the console,
     * showing their index and title. This is useful for selecting an
     * active survey by index.
     */
    public void printAllSurveys() {
        if (this.allSurveys.isEmpty()) {
            System.out.println("There are no surveys in the system.");
            return;
        }

        System.out.println("--- Available Surveys ---");
        for (int i = 0; i < this.allSurveys.size(); i++) {
            // Get the survey and print its index (0-based) and title
            Survey survey = this.allSurveys.get(i);
            System.out.println(i + ": " + survey.getTitle());
        }
        System.out.println("-------------------------");
    }

    // ========== QUESTION MANAGEMENT METHODS ==========
    // All methods below now use this.activeUser and this.activeSurvey

    /**
     * Add a single-choice question to the active survey.
     * Requires the active user to be an Admin.
     * @param title question title
     * @param description question description
     * @param type question type (N, QO, QN, S)
     * @param choices list of answer choices
     * @param weight question weight
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean addSingleChoiceQuestion(String title, String description, String type,
                                           ArrayList<String> choices, int weight) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can add questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to add a question to.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.addSingleChoiceQuestionToSurvey(this.activeSurvey, title, description, type, choices, weight);
        return true;
    }

    /**
     * Add a single-choice question with min/max range to the active survey.
     * Requires the active user to be an Admin.
     */
    public boolean addSingleChoiceQuestion(String title, String description, String type,
                                           int weight, float min, float max) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can add questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to add a question to.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.addSingleChoiceQuestionToSurvey(this.activeSurvey, title, description, type, weight, min, max);
        return true;
    }

    /**
     * Interactive single-choice question adder for the active survey.
     * Requires the active user to be an Admin.
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean addSingleChoiceQuestionInteractive() {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can add questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to add a question to.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.addSingleChoiceQuestionToSurvey(this.activeSurvey);
        return true;
    }

    /**
     * Add a multiple-choice question to the active survey.
     * Requires the active user to be an Admin.
     * @param title question title
     * @param description question description
     * @param type question type (CNS, CNM, CQO, CQN, CS)
     * @param choices list of answer choices
     * @param weight question weight
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean addMultipleChoiceQuestion(String title, String description, String type,
                                             ArrayList<String> choices, int weight) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can add questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to add a question to.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.addMultipleChoiceQuestionToSurvey(this.activeSurvey, title, description, type, choices, weight);
        return true;
    }

    /**
     * Add a multiple-choice question with min/max range to the active survey.
     * Requires the active user to be an Admin.
     */
    public boolean addMultipleChoiceQuestion(String title, String description, String type,
                                            int weight, float min, float max) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can add questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to add a question to.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.addMultipleChoiceQuestionToSurvey(this.activeSurvey, title, description, type, weight, min, max);
        return true;
    }

    /**
     * Interactive multiple-choice question adder for the active survey.
     * Requires the active user to be an Admin.
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean addMultipleChoiceQuestionInteractive() {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can add questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to add a question to.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.addMultipleChoiceQuestionToSurvey(this.activeSurvey);
        return true;
    }

    /**
     * Add an open-ended question to the active survey.
     * Requires the active user to be an Admin.
     * @param title question title
     * @param description question description
     * @param type question type (N, QN, S)
     * @param weight question weight
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean addOpenQuestion(String title, String description, String type, int weight) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can add questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to add a question to.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.addOpenQuestionToSurvey(this.activeSurvey, title, description, type, weight);
        return true;
    }

    /**
     * Interactive open question adder for the active survey.
     * Requires the active user to be an Admin.
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean addOpenQuestionInteractive() {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can add questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to add a question to.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.addOpenQuestionToSurvey(this.activeSurvey);
        return true;
    }

    /**
     * Remove a question from the active survey by index.
     * Requires the active user to be an Admin.
     * @param questionIndex the index of the question to remove
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean removeQuestion(int questionIndex) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can remove questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to remove a question from.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.removeQuestionFromSurvey(this.activeSurvey, questionIndex);
        return true;
    }

    /**
     * Remove the last question from the active survey.
     * Requires the active user to be an Admin.
     * @return true if successful, false if user is not Admin or no active survey
     */
    public boolean removeLastQuestion() {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can remove questions.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to remove a question from.");
            return false;
        }
        Admin admin = (Admin) this.activeUser;
        admin.removeLastQuestionFromSurvey(this.activeSurvey);
        return true;
    }

    // --- IMPORT/EXPORT SURVEY METHODS ---

    /**
     * Exports the currently active survey to a JSON file.
     * Requires the active user to be an Admin.
     * @param filepath The path (including filename) to export the survey to.
     * @return true if successful, false otherwise (not Admin, no active survey, or IO error).
     */
    public boolean exportActiveSurvey(String filepath) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can export surveys.");
            return false;
        }
        if (this.activeSurvey == null) {
            System.out.println("No active survey selected to export.");
            return false;
        }

        try {
            // Directly call Survey's method
            this.activeSurvey.exportSurvey(filepath); 
            System.out.println("Survey '" + this.activeSurvey.getTitle() + "' exported successfully to " + filepath);
            return true;
        } catch (IOException e) {
            System.out.println("Error exporting survey: " + e.getMessage());
            return false;
        }
    }

    /**
     * Imports a survey from a JSON file.
     * Requires the active user to be an Admin.
     * The imported survey is added to the global 'allSurveys' list AND
     * to the 'surveys' list of the active Admin.
     * @param filepath The path of the file to import.
     * @return The imported Survey object, or null if import failed (not Admin or IO error).
     */
    public Survey importSurvey(String filepath) {
        if (!(this.activeUser instanceof Admin)) {
            System.out.println("Only Admin users can import surveys.");
            return null;
        }

        try {
            // Call static method from Survey class
            Survey importedSurvey = Survey.importSurvey(filepath); 
            
            // Add to global list
            this.allSurveys.add(importedSurvey);
            
            // Add to the admin's personal list
            Admin admin = (Admin) this.activeUser;
            // (Accesses the list returned by getSurveys() and adds to it)
            admin.getSurveys().add(importedSurvey); 

            System.out.println("Survey '" + importedSurvey.getTitle() + "' imported successfully.");
            System.out.println("It has been added to the global list and to " + admin.getUsername() + "'s list.");
            return importedSurvey;
        } catch (IOException e) {
            System.out.println("Error importing survey: " + e.getMessage());
            return null;
        }
    }

    // --- SURVEY RESPONSE ANALYSIS METHODS ---

    /**
     * Analyzes the responses of the currently active survey using a clustering algorithm.
     *
     * @param k The number of clusters (if < 1, k is calculated automatically).
     * @param algorithm The clustering algorithm to use (e.g., "KMEANS", "KMEANSPP").
     */
    public void analyzeActiveSurvey(float k, String algorithm) {
        if (this.activeSurvey == null) {
            System.out.println("Error: No active survey selected.");
            return;
        }

        SurveyResponses responses = this.activeSurvey.getResponses();

        if (responses == null) {
            System.out.println("Error: The active survey has no responses to analyze.");
            return;
        }

        System.out.println("Analyzing survey '" + this.activeSurvey.getTitle() + "' with algorithm " + algorithm + "...");
        
        // Call the analysis function from SurveyResponses
        Map<Integer, List<User>> clusters = responses.analyzeSurvey(k, algorithm);

        if (clusters == null || clusters.isEmpty()) {
            System.out.println("Analysis returned no clusters.");
            return;
        }

        // Print the results as requested
        System.out.println("Cluster Analysis Results:");
        for (Map.Entry<Integer, List<User>> entry : clusters.entrySet()) {
            Integer clusterId = entry.getKey();
            List<User> users = entry.getValue();

            // Build a comma-separated list of usernames
            ArrayList<String> userNames = new ArrayList<>();
            for (User user : users) {
                userNames.add(user.getUsername());
            }
            String userList = String.join(", ", userNames);

            // Print in the format: int: List of users by its name
            System.out.println(clusterId + ": " + userList);
        }
    }

    /**
     * Exports the responses of the currently active survey to a JSON file.
     *
     * @param filepath The path (including filename) to export the responses to.
     * @return true if successful, false otherwise.
     */
    public boolean exportActiveSurveyResponses(String filepath) {
        if (this.activeSurvey == null) {
            System.out.println("Error: No active survey selected.");
            return false;
        }

        SurveyResponses responses = this.activeSurvey.getResponses();

        if (responses == null) {
            System.out.println("Error: The active survey has no responses to export.");
            return false;
        }

        try {
            responses.exportSurveyResponses(filepath);
            System.out.println("Survey responses exported successfully to " + filepath);
            return true;
        } catch (Exception e) {
            System.out.println("Error exporting survey responses: " + e.getMessage());
            return false;
        }
    }

    /**
     * Imports survey responses from a JSON file and associates them
     * with the currently active survey.
     *
     * @param filepath The path of the file to import.
     * @return The imported SurveyResponses object, or null if import failed.
     */
    public SurveyResponses importSurveyResponses(String filepath) {
        if (this.activeSurvey == null) {
            System.out.println("Error: No active survey to import responses into.");
            return null;
        }

        try {
            SurveyResponses tempImporter = new SurveyResponses();
            SurveyResponses importedResponses = tempImporter.importSurveyResponses(filepath);

            this.activeSurvey.setResponses(importedResponses);

            System.out.println("Survey responses imported successfully and set for active survey.");
            return importedResponses;
        } catch (Exception e) {
            System.out.println("Error importing survey responses: " + e.getMessage());
            return null;
        }
    }
}