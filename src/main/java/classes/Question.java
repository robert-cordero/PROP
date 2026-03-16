package classes;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import classes.types.QuestionType;

import java.util.ArrayList;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "subclass"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = SingleChoiceQuestion.class, name = "SingleChoiceQuestion"),
        @JsonSubTypes.Type(value = MultipleChoiceQuestion.class, name = "MultipleChoiceQuestion"),
        @JsonSubTypes.Type(value = OpenQuestion.class, name = "OpenQuestion"),
})

/**
 * Question class
 * @version 1.0
 * @author alex.novoa
 */
 public abstract class Question{
    private String title;
    private String description;
    private final QuestionType type;
    private final float weight;
    protected AnswerValidator validator;
    /**
     * Constructor for Question class
     * @param title title for the question
     * @param description description for the question
     * @param type type of the question(enum QuestionType)
     */
    public Question(String title, String description, QuestionType type, float weight){
        this.type = type;
        this.title = title;
        this.description = description;
        this.weight = weight;
        this.validator = AnswerValidatorFactory.getValidator(type);
    }

    /**
     * setter for title
     * @param title title of the question
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * setter for description
     * @param description description of the question
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * getter for title
     * @return title of the question
     */
    public String getTitle(){
        return this.title;
    }

    /**
     * getter for description
     * @return description of the question
     */
    public String getDescription(){
        return this.description;
    }

    /**
     * getter for the type of the question
     * @return type of the question
     */
    public QuestionType getType(){
        return this.type;
    }

    /**
     * getter for the weight of the question
     */
    public float getWeight(){ return this.weight; }

    /**
     * getter for the subclass of the question for json serialization
     * @return subclass of the question
     */
    @JsonIgnore
    public abstract String getSubclass();

    /**
     * Method to ask a question
     * prints title and description
     * for choice prints the available choices
     * then listens for an answer
     * @return the answer given by the user
     */
    public ArrayList<String> askQuestion(){
        printQuestion();
        return generateAnswer();
    }

    public abstract ArrayList<String> generateAnswer();

    /**
     * Method to print a question, used to print the whole Survey
     */
    public void printQuestion(){
        System.out.println("Question title: " + this.getTitle());
        System.out.println("Question description: " + this.getDescription());
        System.out.println("Question type: " + this.getType());
        System.out.println("Question weight: " + this.getWeight());
        this.additionalPrint();
    }

    /**
     * private method to print the additional info from the questions(template pattern)
     */
    protected void additionalPrint(){}

    public static void main(String args[]){
        System.out.println("hello :D");
    }

    /**
     * Method to add a choice to the question
     * @param choice The choice to be added
     */
    @JsonIgnore
    public void addChoice(String choice){
        throw new UnsupportedOperationException("This question type does not support choices.");
    }

    /**
     * Method to remove a choice in a Question
     * @param index determines which choice will be removed (1..n)
     */
    public void removeChoice(int index){
        throw new UnsupportedOperationException("This question type does not support choices.");
    }

    /**
     *  Method to get a choice by index
     *  @param index index of the choice to get
     *  @return choice at the given index
     */
    @JsonIgnore
    public String getChoice(int index){
        throw new UnsupportedOperationException("This question type does not support choices.");
    }

    /**
     * Method to get the number of choices
     * @return number of choices(int)
     */
    @JsonIgnore
    public int getNumChoices(){
        throw new UnsupportedOperationException("This question type does not support choices.");
    }

    /**
     * getter for the choices of the question
     * @return the answer given by the user in an ArrayList<String> with multiple elements
     */
    @JsonIgnore
    public ArrayList<String> getChoices() {
        throw  new UnsupportedOperationException("This question type does not support choices.");
    }

    @JsonIgnore
    public void removeLastChoice(){
        throw  new UnsupportedOperationException("This question type does not support choices.");
    }

    @JsonIgnore
    public float getMax(){
        throw  new UnsupportedOperationException("This question type does not support choices.");
    }

    @JsonIgnore
    public float getMin(){
        throw  new UnsupportedOperationException("This question type does not support choices.");
    }

    public boolean equals(Question q) {
        return this.getTitle().equals(q.getTitle()) &&
               this.getDescription().equals(q.getDescription()) &&
               this.getType() == q.getType() &&
               this.getWeight() == q.getWeight() &&
                this.getSubclass().equals(q.getSubclass());
    }
}