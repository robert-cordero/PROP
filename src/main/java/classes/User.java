package classes;

import classes.Survey;

/**
 * User class - Base class for Admin and Respondent
 * @version 1.0
 * @author alex.sanfeliu
 */
public class User {
    private String username;
    private int userId;

    public User() {
        this.username = "";
        this.userId = -1;
    }

    /**
     * Constructor for User class
     * @param username username of the user
     */
    public User(String username, int id) {
        this.username = username;
        this.userId = id;
    }

    /**
     * Getter for username
     * @return username of the user
     */
    public String getUsername() {
        return username;
    }

    /**
     * Getter for userId
     * @return userId of the user
     */
    public int getUserId() {
        return userId;
    }

    /**
    * Setter for userId
    * @param id new userId
    */
    public int setUserId(int id) {
        this.userId = id;
        return this.userId;
    }

    /**
     * Setter for username
     * @param username new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Method to do a quiz
     * @param survey the survey to do the quiz on
     */
    public void doQuiz(Survey survey) {
        survey.doQuiz(this);
    }
}