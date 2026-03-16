//package test;

import org.junit.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;


import classes.*;
import classes.types.*;

import java.util.ArrayList;

//MCQ -> {CNS, CNM, CQO, CQN, CS}
public class TestMultipleChoiceQuestion {
    @Test
    public void testMultipleChoiceQuestionConstructors(){
        MultipleChoiceQuestion q1 = new MultipleChoiceQuestion("What is your age?", "SET_DESCRIPTION", QuestionType.CNM, 1.0f, null);
        assertEquals("What is your age?", q1.getTitle());
        assertEquals("SET_DESCRIPTION", q1.getDescription());
        assertEquals(QuestionType.CNM, q1.getType());
        assertEquals(1.0f, q1.getWeight(), 0.0001);

        MultipleChoiceQuestion q2 = new MultipleChoiceQuestion("Rate our service", "Options", QuestionType.CNS, 2.0f, null);
        assertEquals("Rate our service", q2.getTitle());
        assertEquals("Options", q2.getDescription());
        assertEquals(QuestionType.CNS, q2.getType());
        assertEquals(2.0f, q2.getWeight(), 0.0001);

        MultipleChoiceQuestion q3 = new MultipleChoiceQuestion("Rate our service", "Options", QuestionType.CQO, 2.0f, 1.0f, 5.0f);
        assertEquals("Rate our service", q3.getTitle());
        assertEquals("Options", q3.getDescription());
        assertEquals(QuestionType.CQO, q3.getType());
        assertEquals(1.0f, q3.getMin(), 0.0001);
        assertEquals(5.0f, q3.getMax(), 0.0001);
        assertEquals(2.0f, q3.getWeight(), 0.0001);

        MultipleChoiceQuestion q4 = new MultipleChoiceQuestion("Rate our service", "SET_DESCRIPTION" ,QuestionType.CQO, 2.0f, 1.0f, 5.0f);
        assertEquals("Rate our service", q4.getTitle());
        assertEquals("SET_DESCRIPTION", q4.getDescription());
        assertEquals(QuestionType.CQO, q4.getType());
        assertEquals(1.0f, q3.getMin(), 0.0001);
        assertEquals(5.0f, q3.getMax(), 0.0001);
        assertEquals(2.0f, q4.getWeight(), 0.0001);

        MultipleChoiceQuestion q5 = new MultipleChoiceQuestion("SET_TITLE", "SET_DESCRIPTION", QuestionType.CS, 1.5f, null);
        assertEquals("SET_TITLE", q5.getTitle());
        assertEquals("SET_DESCRIPTION", q5.getDescription());
        assertEquals(QuestionType.CS, q5.getType());
        assertEquals(1.5f, q5.getWeight(), 0.0001);

        MultipleChoiceQuestion q6 = new MultipleChoiceQuestion("SET_TITLE", "SET_DESCRIPTION", QuestionType.CQO, 1.5f, 1.0f, 5.0f);
        assertEquals("SET_TITLE", q6.getTitle());
        assertEquals("SET_DESCRIPTION", q6.getDescription());
        assertEquals(QuestionType.CQO, q6.getType());
        assertEquals(1.0f, q3.getMin(), 0.0001);
        assertEquals(5.0f, q3.getMax(), 0.0001);
        assertEquals(1.5f, q6.getWeight(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor1() {
        new MultipleChoiceQuestion("Provide feedback", "abba",QuestionType.QO, 3.0f, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor2() {
        new MultipleChoiceQuestion("Provide feedback", "description", QuestionType.S, 3.0f,null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor3() {
        new MultipleChoiceQuestion("Provide feedback", "description", QuestionType.CS, 3.0f, 1.0f, 5.0f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor4() {
        new MultipleChoiceQuestion("Provide feedback", "description", QuestionType.CS, 3.0f, 10.0f, 5.0f);
    }

    //MCQ -> {CNS, CNM, CQO, CQN, CS}
    @Test
    public void testisTypeValid(){
        assertFalse(MultipleChoiceQuestion.isTypeValid(QuestionType.N));
        assertFalse(MultipleChoiceQuestion.isTypeValid(QuestionType.QN));
        assertFalse(MultipleChoiceQuestion.isTypeValid(QuestionType.S));
        assertFalse(MultipleChoiceQuestion.isTypeValid(QuestionType.CQO));
        assertFalse(MultipleChoiceQuestion.isTypeValid(QuestionType.QO));
        assertTrue(MultipleChoiceQuestion.isTypeValid(QuestionType.CNS));
        assertTrue(MultipleChoiceQuestion.isTypeValid(QuestionType.CNM));
        assertTrue(MultipleChoiceQuestion.isTypeValid(QuestionType.CQN));
        assertTrue(MultipleChoiceQuestion.isTypeValid(QuestionType.CS));
    }


    @Test
    public void testMultipleChoiceQuestionSettersAndGetters(){
        MultipleChoiceQuestion q = new MultipleChoiceQuestion("Sample Title", "Sample Description", QuestionType.CS, 2.5f,null);

        assertEquals("MultipleChoiceQuestion", q.getSubclass());
    }

    @Test
    public void testQuestionSettersAndGetters(){
        MultipleChoiceQuestion q = new MultipleChoiceQuestion("Initial Title", "Initial Description", QuestionType.CNM, 1.0f, null);

        assertEquals("Initial Title", q.getTitle());

        assertEquals("Initial Description", q.getDescription());

        assertEquals(QuestionType.CNM, q.getType());

        assertEquals(1.0f, q.getWeight(), 0.0001);

        q.setTitle("Updated Title");
        assertEquals("Updated Title", q.getTitle());

        q.setDescription("Updated Description");
        assertEquals("Updated Description", q.getDescription());
    }


    @Test
    public void testQuestionMethods(){
        MultipleChoiceQuestion q = new MultipleChoiceQuestion("Sample Title", "Sample Description", QuestionType.CS, 2.5f, null);
        q.addChoice("Choice 1");
        q.addChoice("Choice 2");
        assertEquals(2, q.getNumChoices());
        assertEquals("Choice 1", q.getChoice(1));
        q.removeChoice(1);
        assertEquals(1, q.getNumChoices());
        assertEquals("Choice 2", q.getChoice(1));
        q.removeLastChoice();
        assertEquals(0, q.getNumChoices());
        q.addChoice("Choice 3");
        ArrayList<String> expectedChoices = new ArrayList<>();
        expectedChoices.add("Choice 3");
        assertEquals(expectedChoices, q.getChoices());
    }

    @Test
    public void testResponseParser(){
        MultipleChoiceQuestion q = new MultipleChoiceQuestion("What is your age?", "abba", QuestionType.CNM, 1.0f, null);
        q.addChoice("25");
        q.addChoice("-10");
        q.addChoice("1");
        q.addChoice("1.5");
        ArrayList<String> r1 = new ArrayList<String>();
        r1.add("25");
        assertEquals(q.responseParser("1"), r1);
        ArrayList<String> r2 = new ArrayList<String>();
        r2.add("-10");
        r2.add("1");
        assertEquals(q.responseParser("2, 3"), r2);
        ArrayList<String> r3 = new ArrayList<String>();
        r3.add("-10");
        r3.add("1");
        r3.add("1.5");
        assertEquals(q.responseParser("2, 3, 4"), r3);
    }

    @Test
    public void testEquals(){
        MultipleChoiceQuestion q1 = new MultipleChoiceQuestion("Title", "Description", QuestionType.CS, 1.0f, null);
        q1.addChoice("Choice 1");
        q1.addChoice("Choice 2");

        MultipleChoiceQuestion q2 = new MultipleChoiceQuestion("Title", "Description", QuestionType.CS, 1.0f, null);
        q2.addChoice("Choice 1");
        q2.addChoice("Choice 2");

        MultipleChoiceQuestion q3 = new MultipleChoiceQuestion("Different Title", "Description", QuestionType.CS, 1.0f, null);
        q3.addChoice("Choice 1");
        q3.addChoice("Choice 2");

        Assert.assertTrue(q1.equals(q2));
        Assert.assertFalse(q1.equals(q3));

        MultipleChoiceQuestion q4 = new MultipleChoiceQuestion("Title", "Description", QuestionType.CQO, 1.0f, 1.0f, 5.0f);
        MultipleChoiceQuestion q5 = new MultipleChoiceQuestion("Title", "Description", QuestionType.CQO, 1.0f, 1.0f, 5.0f);
        Assert.assertTrue(q4.equals(q5));
    }
}