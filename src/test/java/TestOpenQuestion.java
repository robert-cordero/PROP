//package test;

import org.junit.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;


import classes.*;
import classes.types.*;

import java.util.ArrayList;

public class TestOpenQuestion {
    @Test
    public void testOpenQuestionConstructors(){
        OpenQuestion q1 = new OpenQuestion("What is your age?", "SET_DESCRIPTION", QuestionType.N, 1.0f);
        assertEquals("What is your age?", q1.getTitle());
        assertEquals("SET_DESCRIPTION", q1.getDescription());
        assertEquals(QuestionType.N, q1.getType());
        assertEquals(1.0f, q1.getWeight(), 0.0001);

        OpenQuestion q2 = new OpenQuestion("Rate our service", "Please rate our service from 1 to 5", QuestionType.QN, 2.0f);
        assertEquals("Rate our service", q2.getTitle());
        assertEquals("Please rate our service from 1 to 5", q2.getDescription());
        assertEquals(QuestionType.QN, q2.getType());
        assertEquals(2.0f, q2.getWeight(), 0.0001);

        OpenQuestion q3 = new OpenQuestion("SET_TITLE", "SET_DESCRIPTION", QuestionType.S, 1.5f);
        assertEquals("SET_TITLE", q3.getTitle());
        assertEquals("SET_DESCRIPTION", q3.getDescription());
        assertEquals(QuestionType.S, q3.getType());
        assertEquals(1.5f, q3.getWeight(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor1() {
        new OpenQuestion("Provide feedback", "SET_DESCRIPTION", QuestionType.QO, 3.0f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor2() {
        new OpenQuestion("Provide feedback", "description", QuestionType.QO, 3.0f);
    }

    @Test
    public void testisTypeValid(){
        assertTrue(OpenQuestion.isTypeValid(QuestionType.N));
        assertTrue(OpenQuestion.isTypeValid(QuestionType.QN));
        assertTrue(OpenQuestion.isTypeValid(QuestionType.S));
        assertFalse(OpenQuestion.isTypeValid(QuestionType.CQO));
        assertFalse(OpenQuestion.isTypeValid(QuestionType.QO));
        assertFalse(OpenQuestion.isTypeValid(QuestionType.CNS));
        assertFalse(OpenQuestion.isTypeValid(QuestionType.CNM));
        assertFalse(OpenQuestion.isTypeValid(QuestionType.CQN));
        assertFalse(OpenQuestion.isTypeValid(QuestionType.CS));
    }


    @Test
    public void testOpenQuestionSettersAndGetters(){
        OpenQuestion q = new OpenQuestion("Sample Title", "Sample Description", QuestionType.S, 2.5f);

        assertEquals("OpenChoiceQuestion", q.getSubclass());
    }

    @Test
    public void testQuestionSettersAndGetters(){
        OpenQuestion q = new OpenQuestion("Initial Title", "Initial Description", QuestionType.N, 1.0f);

        assertEquals("Initial Title", q.getTitle());

        assertEquals("Initial Description", q.getDescription());

        assertEquals(QuestionType.N, q.getType());

        assertEquals(1.0f, q.getWeight(), 0.0001);

        q.setTitle("Updated Title");
        assertEquals("Updated Title", q.getTitle());

        q.setDescription("Updated Description");
        assertEquals("Updated Description", q.getDescription());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testInvalidQuestionMethod1() {
        OpenQuestion q = new OpenQuestion("Sample Title", "Sample Description", QuestionType.S, 2.5f);
        q.addChoice("Choice 1");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testInvalidQuestionMethod2() {
        OpenQuestion q = new OpenQuestion("Sample Title", "Sample Description", QuestionType.S, 2.5f);
        q.removeChoice(1);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testInvalidQuestionMethod3() {
        OpenQuestion q = new OpenQuestion("Sample Title", "Sample Description", QuestionType.S, 2.5f);
        q.getNumChoices();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testInvalidQuestionMethod4() {
        OpenQuestion q = new OpenQuestion("Sample Title", "Sample Description", QuestionType.S, 2.5f);
        q.getChoice(1);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testInvalidQuestionMethod5() {
        OpenQuestion q = new OpenQuestion("Sample Title", "Sample Description", QuestionType.S, 2.5f);
        q.getChoices();
    }

    @Test
    public void testResponseParser(){
        OpenQuestion q = new OpenQuestion("What is your age?", "abba", QuestionType.N, 1.0f);
        ArrayList<String> r1 = new ArrayList<String>();
        r1.add("25");
        assertEquals(q.responseParser("25"), r1);
        ArrayList<String> r2 = new ArrayList<String>();
        r2.add("-10");
        r2.add("1");
        assertEquals(q.responseParser("-10, 1"), r2);
        ArrayList<String> r3 = new ArrayList<String>();
        r3.add("1.5");
        r3.add("2");
        assertEquals(q.responseParser("1.5, 2"), r3);
    }

    @Test
    public void testEquals(){
        OpenQuestion q1 = new OpenQuestion("Title", "Description", QuestionType.N, 1.0f);
        OpenQuestion q2 = new OpenQuestion("Title", "Description", QuestionType.N, 1.0f);
        OpenQuestion q3 = new OpenQuestion("Different Title", "Description", QuestionType.N, 1.0f);

        assertTrue(q1.equals(q2));
        assertFalse(q1.equals(q3));
    }
}