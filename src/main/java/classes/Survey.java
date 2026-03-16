package classes;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import classes.types.QuestionType;

import classes.SurveyResponses;
import classes.QuestionResponses;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import java.io.File;
import java.io.IOException;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
/**
 * Survey class
 * @version 1.0
 * @author alex.novoa
 */
public class Survey {
    /**
     * title of the survey, for presentation and user interface purposes
     */
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String title;
    /**
     * description of the survey, for presentation and user interface purposes
     */
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String description;

    /**
     * list of questions in the survey
     */
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private ArrayList<Question> questions;

    /**
     * list of responses to the survey
     */
    @JsonIgnore
    private SurveyResponses responses;


    /**
     * Constructor for Survey class
     */
    public Survey() {
        this.title = "unnamed";
        this.description = "No description";
        this.questions = new ArrayList<Question>();
        this.responses = new SurveyResponses();
    }

    /**
     * Constructor for Survey class
     * @param title title of the survey
     * @param description description of the survey
     * @param questions list of questions in the survey
     */
    public Survey(String title, String description, ArrayList<Question> questions) {
        this.title = title;
        this.description = description;
        this.questions = questions;
        this.responses = new SurveyResponses();
    }

    /**
     * setter for title
     * @param title title of the survey
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * getter for title
     * @return title of the Survey
     */
    public String getTitle() {return this.title;}

    /**
     * setter for description
     * @param description description of the survey
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * getter for description
     * @return description of the Survey
     */
    public String getDescription() {return this.description;}

    /**
     * method to add question to the survey
     * @param subclass subclass of the question, type of question (SingleChoiceQuestion, MultipleChoiceQuestion, OpenQuestion)
     * @param title title of the question
     * @param description description of the question
     * @param type type of evaluation of the question, for clustering purposes(enum QuestionType)
     * @param weight weight of the question in the clustering process
     * @return Question object
     */

    public Question addQuestion(String subclass, String title, String description, QuestionType type, float weight){
        Question question;
        switch (subclass.toLowerCase()) {
            case "singlechoicequestion" -> throw new IllegalArgumentException("Not able to create this question subclass: " + subclass);
            case "multiplechoicequestion" -> throw new IllegalArgumentException("Not able to create this question subclass: " + subclass);
            case "openquestion" -> question = new OpenQuestion(title, description, type, weight);
            default -> throw new IllegalArgumentException("Unknown question subclass: " + subclass);
        }
        this.questions.add(question);
        return question;
    }

    /**
     * method to add question to the survey
     * @param subclass subclass of the question, type of question (SingleChoiceQuestion, MultipleChoiceQuestion, OpenQuestion)
     * @param title title of the question
     * @param description description of the question
     * @param type type of evaluation of the question, for clustering purposes(enum QuestionType)
     * @param weight weight of the question in the clustering process
     * @param choices choices of the question (only for SingleChoiceQuestion and MultipleChoiceQuestion)
     * @return Question object
     */
    public Question addQuestion(String subclass, String title, String description, QuestionType type, float weight, ArrayList<String> choices){
        Question question;
        switch (subclass.toLowerCase()) {
            case "singlechoicequestion" -> question = new SingleChoiceQuestion(title, description, type, weight, choices);
            case "multiplechoicequestion" -> question = new MultipleChoiceQuestion(title, description, type, weight, choices);
            case "openquestion" -> throw new IllegalArgumentException("Not able to create this question subclass: " + subclass);
            default -> throw new IllegalArgumentException("Unknown question subclass: " + subclass);
        }
        this.questions.add(question);
        return question;
    }


    /**
     * method to add question to the survey
     * @param subclass subclass of the question, type of question (SingleChoiceQuestion, MultipleChoiceQuestion, OpenQuestion)
     * @param title title of the question
     * @param description description of the question
     * @param type type of evaluation of the question, for clustering purposes(enum QuestionType)
     * @param weight weight of the question in the clustering process
     * @return Question object
     */
    public Question addQuestion(String subclass, String title, String description, QuestionType type, float weight, float min, float max){
        Question question;
        switch (subclass.toLowerCase()) {
            case "singlechoicequestion" -> question = new SingleChoiceQuestion(title, description, type, weight, min , max);
            case "multiplechoicequestion" -> question = new MultipleChoiceQuestion(title, description, type, weight, min, max);
            case "openquestion" -> throw new IllegalArgumentException("Not allowed question subclass: " + subclass);
            default -> throw new IllegalArgumentException("Unknown question subclass: " + subclass);
        };
        this.questions.add(question);
        return question;
    }

    public void exportSurvey(String filePath) throws IOException{
        ObjectMapper mapper = new ObjectMapper();
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        ObjectWriter writer = mapper.writerWithDefaultPrettyPrinter();
        writer.writeValue(new File(filePath), this);
    }

    public static Survey importSurvey(String filePath) throws IOException{
        ObjectMapper mapper = new ObjectMapper();
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        return mapper.readValue(new File(filePath), Survey.class);
    }


    public void doQuiz(User user){
        for(Question q : this.questions){
            ArrayList<String> ans = q.askQuestion();
            Response r = new Response(user, q, ans);
            this.responses.addResponse(r);
        }
    }


    /**
     * Getter for the responses of the survey
     * @return SurveyResponses object
     */
    public SurveyResponses getResponses(){
        return this.responses;
    }

    /**
     * Setter for the responses of the survey
     * @param responses SurveyResponses object
     */
    public void setResponses(SurveyResponses responses){
        this.responses = responses;
    }

    /**
     * Method to print the Survey
     */
    public void printSurvey(){
        System.out.println("Survey Title: " + this.getTitle());
        System.out.println("Survey description: " + this.getDescription());
        for(int i = 0; i < this.questions.size(); i++){
            int num = i + 1;
            System.out.println(num + ".");
            questions.get(i).printQuestion();
        }
    }

    /**
     * Getter for the questions in a Survey
     * @return ArrayList of Questions in the Survey
     */
    public ArrayList<Question> getQuestions(){
        return this.questions;
    }

    /**
     * Method to get a question in a Survey
     * @param index determines which question will be returned (1..n)
     * @return Question object
     */
    public Question getQuestion(int index){
        return this.questions.get(index-1);
    }

    /**
     * Method to remove a question in a Survey
     * @param index determines which question will be removed (1..n)
     */
    public void removeQuestion(int index){
        this.questions.remove(index-1);
    }

    /**
     * Method to remove the last question in a Survey
     */
    public void removeLastQuestion(){
        this.removeQuestion(this.questions.size());
    }


    public static void main(String args[]) {
        System.out.println("hello :D");
        Survey survey = new Survey();
        ArrayList<String> choices = new ArrayList<String>();
        choices.add("Red");
        choices.add("Blue");
        choices.add("Green");
        survey.addQuestion("SingleChoiceQuestion", "What is your favorite color?", "abba", QuestionType.S, 1.0f, choices);
        survey.addQuestion("MultipleChoiceQuestion", "What is your favorite color?", "abba", QuestionType.CQO, 1.0f, 1.0f, 5.0f);
        survey.addQuestion("OpenQuestion", "tittle", "description", QuestionType.S, 1.0f);

        try{
            survey.exportSurvey("survey_example.json");
        }
        catch (Exception e){
            System.out.println("An error occurred while exporting the survey: " + e.getMessage());
        }

        try{
            Survey importedSurvey = Survey.importSurvey("survey_example.json");
            System.out.println("Survey imported successfully");
            importedSurvey.printSurvey();
        }
        catch (Exception e){
            System.out.println("An error occurred while importing the survey: " + e.getMessage());
        }
    }
}