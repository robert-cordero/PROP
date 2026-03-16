package classes;

import java.util.Scanner;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import classes.types.QuestionType;

import java.util.ArrayList;

/**
 * MultipleChoiceQuestion class
 * @version 1.0
 * @author alex.novoa
 */
public class MultipleChoiceQuestion extends Question{
    /**
     * private static attribute that stores the allowed question types for MultipleChoiceQuestion
     */
    public static final QuestionType[] allowedTypes = {
            QuestionType.CNS,
            QuestionType.CNM,
            QuestionType.CQN,
            QuestionType.CS
    };//CQO not added because it has its own constructor

    /**
     * private attribute that stores the choices for the question
     */
    private ArrayList<String> choices;

    private float max = -1;
    private float min = -1;

    /**
     * private method that checks if the type is valid for MultipleChoiceQuestion, used to assist the constructor
     * @param type type we want to put to the question
     * @return boolean indicating if the type is valid for MultipleChoiceQuestion
     */
    public static boolean isTypeValid(QuestionType type) {
        for (QuestionType allowedType : allowedTypes) {
            if (type == allowedType) return true;
        }
        return false;
    }

    /**
     * Constructor for MultipleChoiceQuestion class
     * @param title title for the question
     * @param description description for the question
     * @param type type of the question(enum QuestionType)
     * @param weight weight of the question(for the clustering algorithms)
     * @param choices The answer choices for the question
     */
    public MultipleChoiceQuestion(String title, String description, QuestionType type, float weight, ArrayList<String> choices){
        super(title, description, type, weight);
        if(!isTypeValid(type))  throw new IllegalArgumentException("Question creation failed: type is not valid for this subclass");
        this.choices = new ArrayList<>();
        if(choices != null && !choices.isEmpty()){
            for(String choice : choices) this.addChoice(choice);
        }
    }

    /**
     * Constructor for MultipleChoiceQuestion class
     * @param title title for the question
     * @param description description for the question
     * @param type type of the question(enum QuestionType)
     * @param weight weight of the question(for the clustering algorithms)
     * @param min minimum choice of the QO
     * @param max maximum choice of the QO
     */
    public MultipleChoiceQuestion(String title, String description, QuestionType type, float weight, float min, float max){
        super(title, description, type, weight);
        if(type != QuestionType.CQO) throw new IllegalArgumentException("Question creation failed: type is not valid for this constructor");
        this.max = max;
        this.min = min;
        if(min >= max) throw new IllegalArgumentException("Question creation failed: min >= max");
        makeChoicesCQO(min, max);
    }

    /**
     * private Constructor for MultipleChoiceQuestion class used for json deserialization
     * @param title title for the question
     * @param description description for the question
     * @param type type of the question(enum QuestionType)
     * @param weight weight of the question(for the clustering algorithms)
     * @param min minimum choice of the QO
     * @param max maximum choice of the QO
     */
    @JsonCreator
    private MultipleChoiceQuestion(@JsonProperty("title") String title,
                                   @JsonProperty("description") String description,
                                   @JsonProperty("type") QuestionType type,
                                   @JsonProperty("weight") float weight,
                                   @JsonProperty("min") int min,
                                   @JsonProperty("max") int max,
                                   @JsonProperty("choices") ArrayList<String> choices){

        super(title, description, type, weight);
        this.max = max;
        this.min = min;
        this.choices = new ArrayList<>(choices);
    }

    private void makeChoicesCQO(float min, float max){
        this.choices = new ArrayList<>();
        for(float i = min; i <= max; i++) this.choices.add(String.valueOf(i));
    }

    /**
     * Method to add a choice to the question
     * @param choice The choice to be added
     */
    @Override
    public void addChoice(String choice){
        if(!validator.validateAnswer(choice)) throw new IllegalArgumentException("Invalid choice");
        if(this.getType() == QuestionType.CQO) throw new  IllegalArgumentException("Question type is not allowed for this method");
        this.choices.add(choice);
    }

    /**
     *  Method to get a choice by index
     *  @param index index of the choice to get
     *  @return choice at the given index
     */
    @Override
    public String getChoice(int index){
        return this.choices.get(index-1);
    }

    /**
     * Method to get the number of choices
     * @return number of choices(int)
     */
    @Override
    public int getNumChoices(){
        return this.choices.size();
    }

    /**
     * private method to parse the response from the user
     * @param answer the answer given by the user in a String format
     * @return the answer given by the user in an ArrayList<String> with multiple elements
     */
    public ArrayList<String> responseParser(String answer){
        String[] answers = answer.split(",");
        ArrayList<String> response = new ArrayList<String>();
        for(String ans : answers){
            int choice = Integer.parseInt(ans.trim());
            if(choice < 1 || choice > this.getNumChoices()) {
                throw new IllegalArgumentException("Invalid choice");
            }
            response.add(this.getChoice(choice));
        }
        return response;
    }

    /**
     * getter for the choices of the question
     * @return the answer given by the user in an ArrayList<String> with multiple elements
     */
    @Override
    @JsonIgnore(false)
    public ArrayList<String> getChoices() {
        return this.choices;
    }
    /**
     * private method that auxiliates askQuestion by getting the users answer
     *
     * @return the answer given by the user in an ArrayList<String> with one element
     */
    public ArrayList<String> generateAnswer(){
        ArrayList<String> response = new ArrayList<String>();
        while(true){
            try{
                Scanner sc =  new Scanner(System.in);
                System.out.print("Please select any number of options (1-" + this.getNumChoices() + "): ");
                String answer = sc.nextLine();
                response = this.responseParser(answer);
                break;
            }   
            catch (Exception e) {
                System.out.println("Invalid input, please try again.");
            }
        }
        return response;
    }

    /**
     * getter for the subclass of the question for json serialization
     * @return subclass of the question
     */
    @Override
    public String getSubclass(){
        return "MultipleChoiceQuestion";
    }


    @Override
    protected void additionalPrint(){
        System.out.println("Choices:" + this.getNumChoices());
        for(int i=1; i<=this.getNumChoices(); i++){
            System.out.println(i + ". " + this.getChoice(i));
        }
    }

    @Override
    @JsonIgnore(false)
    public float getMax() {
        return max;
    }

    @Override
    @JsonIgnore(false)
    public float getMin() {
        return min;
    }

    /**
     * Method to remove a choice in a Question
     * @param index determines which choice will be removed (1..n)
     */
    @Override
    public void removeChoice(int index){
        this.choices.remove(index-1);
    }

    /**
     * Method to remove the last choice in a Question
     */
    @Override
    public void removeLastChoice(){
        this.removeChoice(this.choices.size());
    }

    @Override
    public boolean equals(Question q) {
        boolean b = this.getTitle().equals(q.getTitle()) &&
                    this.getDescription().equals(q.getDescription()) &&
                    this.getType() == q.getType() &&
                    this.getWeight() == q.getWeight() &&
                    this.getChoices().equals(((MultipleChoiceQuestion) q).getChoices()) &&
                    this.getSubclass().equals(q.getSubclass());
        if(b && this.getType() == QuestionType.CQO){
            b = b && this.getMin() == ((MultipleChoiceQuestion) q).getMin() &&
                    this.getMax() == ((MultipleChoiceQuestion) q).getMax();
        }
        return b;
    }
}