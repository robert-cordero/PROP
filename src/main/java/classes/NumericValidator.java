package classes;

import classes.AnswerValidator;

public class NumericValidator implements AnswerValidator {
    @Override
    public boolean validateAnswer(String answer) {
        if (answer == null) return false;
        try {
            Float.parseFloat(answer.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}