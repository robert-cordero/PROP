package classes;

import java.lang.String;
import classes.AnswerValidator;

public class QuantitativeValidator implements AnswerValidator{
    @Override
    public boolean validateAnswer(String answer) {
        if (answer == null) return false;
        try {
            int num = Integer.parseInt(answer.trim());
            return num <= 5 &&  num >= 1;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
