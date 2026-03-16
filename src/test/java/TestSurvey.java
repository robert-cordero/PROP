//package test;

import org.junit.*;

import static org.junit.Assert.assertEquals;


import classes.*;
import classes.types.*;

import java.util.ArrayList;

public class TestSurvey {
    @Test
    public void testSurveyConstructors() {
        Survey s = new Survey();
        assertEquals("unnamed", s.getTitle());
        assertEquals("No description", s.getDescription());
    }

    @Test
    public void testSurveySettersAndGetters() {
        Survey s = new Survey();
        s.setTitle("Customer Satisfaction Survey");
        s.setDescription("A survey to measure customer satisfaction levels.");

        assertEquals("Customer Satisfaction Survey", s.getTitle());
        assertEquals("A survey to measure customer satisfaction levels.", s.getDescription());
    }

    @Test
    public void testAddQuestion() {
        Survey s = new Survey();
        s.addQuestion("OpenQuestion", "What is your age?", "SET_DESCRIPTION", QuestionType.N, 1.0f);

        assertEquals(1, s.getQuestions().size());
        assertEquals("What is your age?", s.getQuestion(1).getTitle());
        assertEquals("SET_DESCRIPTION", s.getQuestion(1).getDescription());
        assertEquals(QuestionType.N, s.getQuestion(1).getType());
        assertEquals(1.0f, s.getQuestion(1).getWeight(), 0.0001);

        //TODO: add choices to MCQ questions and test them
        s.addQuestion("MultipleChoiceQuestion", "Rate our service", "Options", QuestionType.CNS, 2.0f, null);
        assertEquals(2, s.getQuestions().size());
        assertEquals("Rate our service", s.getQuestion(2).getTitle());
        assertEquals("Options", s.getQuestion(2).getDescription());
        assertEquals(QuestionType.CNS, s.getQuestion(2).getType());
        assertEquals(2.0f, s.getQuestion(2).getWeight(), 0.0001);

        s.addQuestion("SingleChoiceQuestion", "Rate our service", "Options", QuestionType.QO, 2.0f, 1.0f, 5.0f);
        assertEquals(3, s.getQuestions().size());
        assertEquals("Rate our service", s.getQuestion(3).getTitle());
        assertEquals("Options", s.getQuestion(3).getDescription());
        assertEquals(QuestionType.QO, s.getQuestion(3).getType());
        assertEquals(1.0f, ((SingleChoiceQuestion)s.getQuestion(3)).getMin(), 0.0001);
        assertEquals(5.0f, ((SingleChoiceQuestion)s.getQuestion(3)).getMax(), 0.0001);
        assertEquals(2.0f, s.getQuestion(3).getWeight(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidAddQuestion1() {
        Survey s = new Survey();
        s.addQuestion("SingleChoiceQuestion","Sample Title", "Sample Description", QuestionType.S, 2.5f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidAddQuestion2() {
        Survey s = new Survey();
        s.addQuestion("OpenQuestion","Sample Title", "Sample Description", QuestionType.S, 2.5f, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidAddQuestion3() {
        Survey s = new Survey();
        s.addQuestion("OpenQuestion","Sample Title", "Sample Description", QuestionType.S, 2.5f, 1.f, 5.f);
    }

    @Test
    public void testRemoveQuestion() {
        Survey s = new Survey();
        s.addQuestion("OpenQuestion", "What is your age?", "SET_DESCRIPTION", QuestionType.N, 1.0f);
        s.addQuestion("MultipleChoiceQuestion", "Rate our service", "Options", QuestionType.CNS, 2.0f, null);
        s.addQuestion("SingleChoiceQuestion", "Rate our service", "Options", QuestionType.QO, 2.0f, 1.0f, 5.0f);

        assertEquals(3, s.getQuestions().size());

        s.removeQuestion(2);
        assertEquals(2, s.getQuestions().size());
        assertEquals("What is your age?", s.getQuestion(1).getTitle());
        assertEquals("Rate our service", s.getQuestion(2).getTitle());

        s.removeLastQuestion();
        assertEquals(1, s.getQuestions().size());
        assertEquals("What is your age?", s.getQuestion(1).getTitle());
    }
}


