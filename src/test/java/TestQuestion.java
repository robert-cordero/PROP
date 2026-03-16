import classes.*;

import classes.types.QuestionType;
import java.util.ArrayList;

public class TestQuestion extends Question {

    private float min = 0f;
    private float max = 10f;

    public TestQuestion(int id, String title, QuestionType type) {
        super(title, "desc", type, 1.0f);
    }

    @Override
    public String getSubclass() {
        return "TestQuestion";
    }

    @Override
    public ArrayList<String> generateAnswer() {
        return new ArrayList<>();
    }

    @Override
    public float getMin() {
        return min;
    }

    @Override
    public float getMax() {
        return max;
    }

    public void setMin(float m) { min = m; }
    public void setMax(float M) { max = M; }
}

