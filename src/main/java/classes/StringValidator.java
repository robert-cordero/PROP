package classes;

import java.lang.String;
import classes.AnswerValidator;

public class StringValidator implements AnswerValidator {
    @Override
    public boolean validateAnswer(String answer) {
        // example: non-empty and only alphanumerics + spaces
        return answer.trim().matches("[A-Za-z0-9 .,]+");
    }
}