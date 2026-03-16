package classes;

import classes.types.QuestionType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * OpenQuestion class
 * @version 1.0
 * @author alex.novoa
 */
public class OpenQuestion extends Question{
    /**
     * private static attribute that stores the allowed question types for OpenQuestion
     */
    private static final QuestionType[] allowedTypes = {
            QuestionType.N,
            QuestionType.QN,
            QuestionType.S
    };

    /**
     * private method that checks if the type is valid for OpenQuestion, used to assist the constructor
     * @param type type we want to put to the question
     * @return boolean indicating if the type is valid for OpenQuestion
     */
    public static boolean isTypeValid(QuestionType type) {
        for (QuestionType allowedType : allowedTypes) {
            if (type == allowedType) return true;
        }
        return false;
    }

    /**
     * Constructor for OpenQuestion class
     * @param title title for the question
     * @param description description for the question
     * @param type type of the question(enum QuestionType)
     * @param weight weight of the question(for the clustering algorithms)
     */
    @JsonCreator
    public OpenQuestion(@JsonProperty("title")  String title,
                        @JsonProperty("description") String description,
                        @JsonProperty("type") QuestionType type,
                        @JsonProperty("weight") float weight){
        super(title, description, type, weight);
        if(!isTypeValid(type))  throw new IllegalArgumentException("Question creation failed: type is not valid for this subclass");
    }

    /**
     * Method to obtain the answer from the user
     *
     * @return the answer given by the user in an ArrayList<String> with one element
     */
    public ArrayList<String> generateAnswer(){
        ArrayList<String> response = new ArrayList<String>();
        Scanner sc =  new Scanner(System.in);
        String answer;
        while(true){
            try{
                answer = sc.nextLine();
                if(this.getType() == QuestionType.QN) return responseParser(answer);
                if(!validator.validateAnswer(answer)) throw new IllegalArgumentException("Answer is invalid");
                break;
            } catch (java.lang.Exception e) {
                System.out.println("Invalid input, please try again.");
            }
        }

        response.add(answer);
        return response;
    }

    /**
     * getter for the subclass of the question for json serialization
     * @return subclass of the question
     */
    public String getSubclass(){
        return "OpenChoiceQuestion";
    }

    /**
     * private method to parse the response from the user for QN type questions
     * @param answer the answer given by the user in a String format
     * @return the answer given by the user in an ArrayList<String> with multiple elements
     */
    public ArrayList<String> responseParser(String answer){
        String[] answers = answer.split(",");
        ArrayList<String> response = new ArrayList<String>();
        for (String ans : answers) {
            if(!validator.validateAnswer(ans)) throw new IllegalArgumentException("Answer is invalid");
            response.add(ans.trim());
        }
        return response;
    }
}