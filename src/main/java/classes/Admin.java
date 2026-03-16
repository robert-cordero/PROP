package classes;

import classes.types.QuestionType;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * Admin class - specialized User that manages surveys
 * @version 1.0
 * @author alex.sanfeliu
 */
public class Admin extends User {

    /**
     * List of surveys created by this admin. Admin can only delete surveys
     * that are present in this list (i.e., surveys he created).
     */
    private ArrayList<Survey> surveys;

    /**
     * Constructor for Admin class
     * @param username username of the admin
     */
    public Admin(String username, int id) {
        super(username, id);
        this.surveys = new ArrayList<Survey>();
    }

    /**
     * Method to create a new survey
     */
    public Survey createSurvey() {
        Survey survey = new Survey();
        this.surveys.add(survey);
        return survey;
    }

    /**
     * Returns the list of surveys created by this admin.
     * Caller should avoid modifying the returned list directly.
     * @return list of surveys
     */
    public ArrayList<Survey> getSurveys() {
        return this.surveys;
    }

    /**
     * Delete a survey created by this admin. This only removes the Survey
     * instance from this admin's list; it does not affect other references
     * to the Survey elsewhere in the program.
     * @param survey the survey to remove (must belong to this admin)
     * @return true if the survey was removed, false if it wasn't found
     */
    public boolean deleteSurvey(Survey survey) {
        if (survey == null) {
            throw new IllegalArgumentException("Survey cannot be null");
        }

        return this.surveys.remove(survey);
    }

    /**
     * Method to edit survey title
     * @param survey the survey to edit
     * @param title new title
     */
    public void editSurveyTitle(Survey survey, String title) {
        survey.setTitle(title);
    }

    /**
     * Method to edit survey description
     * @param survey the survey to edit
     * @param description new description
     */
    public void editSurveyDescription(Survey survey, String description) {
        survey.setDescription(description);
    }

    /**
     * Method to add single choice question to a survey
     * @param survey the survey to add the question to
     * @param title title of the question
     * @param description description of the question
     * @param type type of the question
     * @param choices list of choices for the question
     * @param weight weight of the question
     */
    public void addSingleChoiceQuestionToSurvey(Survey survey, String title, String description, String type, ArrayList<String> choices, int weight) {
        QuestionType qType;
        if (type.equals("N")) {
            qType = QuestionType.N;
        } else if (type.equals("QN")) {
            qType = QuestionType.QN;
        } else if (type.equals("S")) {
            qType = QuestionType.S;
        } else {
            // QO no es válido aquí, debe usar el constructor min/max
            throw new IllegalArgumentException("Invalid question type for this constructor: " + type + ". Use the min/max overload for QO.");
        }

        survey.addQuestion("singlechoicequestion", title, description, qType, weight, choices);
    }

    /**
     * Parameterized overload that accepts min and max (for types that need ranges,
     * e.g. QO).
     */
    public void addSingleChoiceQuestionToSurvey(Survey survey, String title, String description, String type, int weight, float min, float max) {
        QuestionType qType;
        if (type.equals("QO")) {
            qType = QuestionType.QO;
        } else {
            // N, QN, S no son válidos aquí, deben usar el constructor de choices
            throw new IllegalArgumentException("Invalid question type for this constructor: " + type + ". Use the choices overload for N, QN, or S.");
        }

        survey.addQuestion("singlechoicequestion", title, description, qType, weight, min, max);
    }

    /**
     * Console-guided version: asks on the console for title, description,
     * short type (N,QO,QN,S), choices (enter empty line to finish) and weight.
     * Delegates to the parameterized addSingleChoiceQuestionToSurvey for
     * validation/creation.
     * @param survey survey to add the question to
     */
    public void addSingleChoiceQuestionToSurvey(Survey survey) {
        if (survey == null) {
            throw new IllegalArgumentException("Survey cannot be null");
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter question title: ");
        String title = scanner.nextLine();

        System.out.print("Enter question description: ");
        String description = scanner.nextLine();

        System.out.print("Enter short question type (N, QO, QN, S): ");
        String type = scanner.nextLine().trim();

        // If type requires a min/max range (e.g. QO -> qualitativa ordenada),
        // ask for min and max and call the addQuestion overload that accepts them.
        if (type.equals("QO")) {
            float min = 0f;
            float max = 0f;
            while (true) {
                System.out.print("Enter min value (float): ");
                String s = scanner.nextLine().trim();
                try {
                    min = Float.parseFloat(s);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please enter a float for min.");
                }
            }
            while (true) {
                System.out.print("Enter max value (float): ");
                String s = scanner.nextLine().trim();
                try {
                    max = Float.parseFloat(s);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please enter a float for max.");
                }
            }

            int weight = 1;
            while (true) {
                System.out.print("Enter weight (integer): ");
                String w = scanner.nextLine().trim();
                try {
                    weight = Integer.parseInt(w);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please enter an integer for weight.");
                }
            }

            QuestionType qType;
            if (type.equals("N")) {
                qType = QuestionType.N;
            } else if (type.equals("QO")) {
                qType = QuestionType.QO;
            } else if (type.equals("QN")) {
                qType = QuestionType.QN;
            } else if (type.equals("S")) {
                qType = QuestionType.S;
            } else {
                throw new IllegalArgumentException("Invalid question type for single choice question");
            }

            survey.addQuestion("singlechoicequestion", title, description, qType, weight, min, max);
            return;
        }

        ArrayList<String> choices = new ArrayList<>();
        System.out.println("Enter choices one per line. Enter an empty line to finish:");
        while (true) {
            String choice = scanner.nextLine();
            if (choice == null || choice.trim().isEmpty()) {
                break;
            }
            choices.add(choice);
        }

        int weight = 1;
        while (true) {
            System.out.print("Enter weight (integer): ");
            String w = scanner.nextLine().trim();
            try {
                weight = Integer.parseInt(w);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter an integer for weight.");
            }
        }

        // Delegate to the existing overload which performs type mapping and
        // calls survey.addQuestion(...)
        this.addSingleChoiceQuestionToSurvey(survey, title, description, type, choices, weight);
        // Note: do not close the scanner because it would close System.in for the rest of the app
    }

    /**
     * Method to add multiple choice question to a survey
     * @param survey the survey to add the question to
     * @param title title of the question
     * @param description description of the question
     * @param type type of the question
     * @param choices list of choices for the question
     * @param weight weight of the question
     */
    public void addMultipleChoiceQuestionToSurvey(Survey survey, String title, String description, String type, ArrayList<String> choices, int weight) {
        QuestionType qType;
        if (type.equals("CNS")) {
            qType = QuestionType.CNS;
        } else if (type.equals("CNM")) {
            qType = QuestionType.CNM;
        } else if (type.equals("CQN")) {
            qType = QuestionType.CQN;
        } else if (type.equals("CS")) {
            qType = QuestionType.CS;
        } else {
            // Asumimos que CQO usa min/max, basándonos en la lógica de la versión de consola
            throw new IllegalArgumentException("Invalid question type for this constructor: " + type + ". Use the min/max overload for CQO.");
        }

        survey.addQuestion("multiplechoicequestion", title, description, qType, weight, choices);
    }

    /**
     * Parameterized overload that accepts min and max (for types that need ranges,
     * e.g. CQO).
     */
    public void addMultipleChoiceQuestionToSurvey(Survey survey, String title, String description, String type, int weight, float min, float max) {
        QuestionType qType;
         if (type.equals("CQO")) {
            qType = QuestionType.CQO;
        } else {
            // Asumimos que los otros tipos usan el constructor de choices
            throw new IllegalArgumentException("Invalid question type for this constructor: " + type + ". Use the choices overload for CNS, CNM, CQN, or CS.");
        }

        survey.addQuestion("multiplechoicequestion", title, description, qType, weight, min, max);
    }

    /**
     * Console-guided multiple-choice question adder.
     * Prompts for title, description, short type (CNS,CNM,CQO,CQN,CS),
     * choices (empty line to finish) and weight, then delegates to the
     * parameterized addMultipleChoiceQuestionToSurvey.
     * @param survey survey to add the question to
     */
    public void addMultipleChoiceQuestionToSurvey(Survey survey) {
        if (survey == null) {
            throw new IllegalArgumentException("Survey cannot be null");
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter question title: ");
        String title = scanner.nextLine();

        System.out.print("Enter question description: ");
        String description = scanner.nextLine();

        System.out.print("Enter short question type (CNS, CNM, CQO, CQN, CS): ");
        String type = scanner.nextLine().trim();
        // If type requires min/max (e.g. CQO -> conjunt de qualitatives ordenades), ask for them
        if (type.equals("CQO")) {
            float min = 0f;
            float max = 0f;
            while (true) {
                System.out.print("Enter min value (float): ");
                String s = scanner.nextLine().trim();
                try {
                    min = Float.parseFloat(s);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please enter a float for min.");
                }
            }
            while (true) {
                System.out.print("Enter max value (float): ");
                String s = scanner.nextLine().trim();
                try {
                    max = Float.parseFloat(s);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please enter a float for max.");
                }
            }

            int weight = 1;
            while (true) {
                System.out.print("Enter weight (integer): ");
                String w = scanner.nextLine().trim();
                try {
                    weight = Integer.parseInt(w);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Please enter an integer for weight.");
                }
            }

            QuestionType qType;
            if (type.equals("CNS")) {
                qType = QuestionType.CNS;
            } else if (type.equals("CNM")) {
                qType = QuestionType.CNM;
            } else if (type.equals("CQO")) {
                qType = QuestionType.CQO;
            } else if (type.equals("CQN")) {
                qType = QuestionType.CQN;
            } else if (type.equals("CS")) {
                qType = QuestionType.CS;
            } else {
                throw new IllegalArgumentException("Invalid question type for multiple choice question");
            }

            survey.addQuestion("multiplechoicequestion", title, description, qType, weight, min, max);
            return;
        }

        ArrayList<String> choices = new ArrayList<>();
        System.out.println("Enter choices one per line. Enter an empty line to finish:");
        while (true) {
            String choice = scanner.nextLine();
            if (choice == null || choice.trim().isEmpty()) {
                break;
            }
            choices.add(choice);
        }

        int weight = 1;
        while (true) {
            System.out.print("Enter weight (integer): ");
            String w = scanner.nextLine().trim();
            try {
                weight = Integer.parseInt(w);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter an integer for weight.");
            }
        }

        this.addMultipleChoiceQuestionToSurvey(survey, title, description, type, choices, weight);
        // do not close scanner to avoid closing System.in for the app
    }

    public void addOpenQuestionToSurvey(Survey survey, String title, String description, String type, int weight) {
        QuestionType qType;
        if (type.equals("N")) {
            qType = QuestionType.N;
        } else if (type.equals("QN")) {
            qType = QuestionType.QN;
        } else if (type.equals("S")) {
            qType = QuestionType.S;
        } else {
            throw new IllegalArgumentException("Invalid question type for open question");
        }

        survey.addQuestion("openquestion", title, description, qType, weight);
    }

    /**
     * Console-guided open-question adder.
     * Prompts for title, description, short type (N, QN, S) and weight, then
     * delegates to the parameterized addOpenQuestionToSurvey.
     * @param survey survey to add the question to
     */
    public void addOpenQuestionToSurvey(Survey survey) {
        if (survey == null) {
            throw new IllegalArgumentException("Survey cannot be null");
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter question title: ");
        String title = scanner.nextLine();

        System.out.print("Enter question description: ");
        String description = scanner.nextLine();

        System.out.print("Enter short question type (N, QN, S): ");
        String type = scanner.nextLine().trim();

        int weight = 1;
        while (true) {
            System.out.print("Enter weight (integer): ");
            String w = scanner.nextLine().trim();
            try {
                weight = Integer.parseInt(w);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter an integer for weight.");
            }
        }

        this.addOpenQuestionToSurvey(survey, title, description, type, weight);
        // do not close scanner to avoid closing System.in for the app
    }

    /**
     * Method to remove a question from a survey
     * @param survey the survey to remove the question from
     * @param questionIndex index of the question to remove
     */
    public void removeQuestionFromSurvey(Survey survey, int questionIndex) {
        survey.removeQuestion(questionIndex);
    }

    /**
     * Method to remove the last question from a survey
     * @param survey the survey to remove the last question from
     */
    public void removeLastQuestionFromSurvey(Survey survey) {
        survey.removeLastQuestion();
    }

    /**
     * Method to visualize a survey
     * @param survey the survey to visualize
     */
    public void printSurvey(Survey survey) {
        survey.printSurvey();
    }

    /**
     * Method to export a survey
     * @param survey the survey to export
     * @param filepath the path to where to export
     */
    public void exportSurvey(Survey survey, String filepath) {
        try{
            survey.exportSurvey(filepath);
        }
        catch (Exception e) {
            System.out.println("Error exporting survey: " + e.getMessage());
        }
    }

    /**
     * Method to import a survey
     * @param filepath the path of the file to import
     */
    public void importSurvey(String filepath) {
        try {
            Survey.importSurvey(filepath);
        }
        catch (Exception e) {
            System.out.println("Error importing survey: " + e.getMessage());
        }
    }
}