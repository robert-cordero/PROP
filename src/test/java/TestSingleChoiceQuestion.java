//package test;

import org.junit.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;


import classes.*;
import classes.types.*;

import java.util.ArrayList;

//SCQ -> {N, QO, QN, S}
public class TestSingleChoiceQuestion {
    @Test
    public void testSingleChoiceQuestionConstructors(){
        SingleChoiceQuestion q1 = new SingleChoiceQuestion("What is your age?", "SET_DESCRIPTION", QuestionType.N, 1.0f, null);
        assertEquals("What is your age?", q1.getTitle());
        assertEquals("SET_DESCRIPTION", q1.getDescription());
        assertEquals(QuestionType.N, q1.getType());
        assertEquals(1.0f, q1.getWeight(), 0.0001);

        SingleChoiceQuestion q2 = new SingleChoiceQuestion("Rate our service", "Options", QuestionType.QN, 2.0f, null);
        assertEquals("Rate our service", q2.getTitle());
        assertEquals("Options", q2.getDescription());
        assertEquals(QuestionType.QN, q2.getType());
        assertEquals(2.0f, q2.getWeight(), 0.0001);

        SingleChoiceQuestion q3 = new SingleChoiceQuestion("Rate our service", "Options", QuestionType.QO, 2.0f, 1.0f, 5.0f);
        assertEquals("Rate our service", q3.getTitle());
        assertEquals("Options", q3.getDescription());
        assertEquals(QuestionType.QO, q3.getType());
        assertEquals(1.0f, q3.getMin(), 0.0001);
        assertEquals(5.0f, q3.getMax(), 0.0001);
        assertEquals(2.0f, q3.getWeight(), 0.0001);

        SingleChoiceQuestion q4 = new SingleChoiceQuestion("Rate our service", "SET_DESCRIPTION", QuestionType.QO, 2.0f, 1.0f, 5.0f);
        assertEquals("Rate our service", q4.getTitle());
        assertEquals("SET_DESCRIPTION", q4.getDescription());
        assertEquals(QuestionType.QO, q4.getType());
        assertEquals(1.0f, q3.getMin(), 0.0001);
        assertEquals(5.0f, q3.getMax(), 0.0001);
        assertEquals(2.0f, q4.getWeight(), 0.0001);

        SingleChoiceQuestion q5 = new SingleChoiceQuestion("SET_TITLE", "SET_DESCRIPTION", QuestionType.S, 1.5f, null);
        assertEquals("SET_TITLE", q5.getTitle());
        assertEquals("SET_DESCRIPTION", q5.getDescription());
        assertEquals(QuestionType.S, q5.getType());
        assertEquals(1.5f, q5.getWeight(), 0.0001);

        SingleChoiceQuestion q6 = new SingleChoiceQuestion("SET_TITLE", "SET_DESCRIPTION",  QuestionType.QO, 1.5f, 1.0f, 5.0f);
        assertEquals("SET_TITLE", q6.getTitle());
        assertEquals("SET_DESCRIPTION", q6.getDescription());
        assertEquals(QuestionType.QO, q6.getType());
        assertEquals(1.0f, q3.getMin(), 0.0001);
        assertEquals(5.0f, q3.getMax(), 0.0001);
        assertEquals(1.5f, q6.getWeight(), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor1() {
        new SingleChoiceQuestion("Provide feedback", "Provide feedback", QuestionType.CQO, 3.0f, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor2() {
        new SingleChoiceQuestion("Provide feedback", "description", QuestionType.CS, 3.0f,null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor3() {
        new SingleChoiceQuestion("Provide feedback", "description", QuestionType.S, 3.0f, 1.0f, 5.0f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidConstructor4() {
        new SingleChoiceQuestion("Provide feedback", "description", QuestionType.N, 3.0f, 10.0f, 5.0f);
    }

    //MCQ -> {CNS, CNM, CQO, CQN, CS}
    @Test
    public void testisTypeValid(){
        assertTrue(SingleChoiceQuestion.isTypeValid(QuestionType.N));
        assertTrue(SingleChoiceQuestion.isTypeValid(QuestionType.QN));
        assertTrue(SingleChoiceQuestion.isTypeValid(QuestionType.S));
        assertFalse(SingleChoiceQuestion.isTypeValid(QuestionType.CQO));
        assertFalse(SingleChoiceQuestion.isTypeValid(QuestionType.QO));
        assertFalse(SingleChoiceQuestion.isTypeValid(QuestionType.CNS));
        assertFalse(SingleChoiceQuestion.isTypeValid(QuestionType.CNM));
        assertFalse(SingleChoiceQuestion.isTypeValid(QuestionType.CQN));
        assertFalse(SingleChoiceQuestion.isTypeValid(QuestionType.CS));
    }


    @Test
    public void testSingleChoiceQuestionSettersAndGetters(){
        SingleChoiceQuestion q = new SingleChoiceQuestion("Sample Title", "Sample Description", QuestionType.S, 2.5f, null);

        assertEquals("SingleChoiceQuestion", q.getSubclass());
    }

    @Test
    public void testQuestionSettersAndGetters(){
        SingleChoiceQuestion q = new SingleChoiceQuestion("Initial Title", "Initial Description", QuestionType.N, 1.0f, null);

        assertEquals("Initial Title", q.getTitle());

        assertEquals("Initial Description", q.getDescription());

        assertEquals(QuestionType.N, q.getType());

        assertEquals(1.0f, q.getWeight(), 0.0001);

        q.setTitle("Updated Title");
        assertEquals("Updated Title", q.getTitle());

        q.setDescription("Updated Description");
        assertEquals("Updated Description", q.getDescription());
    }


    @Test
    public void testQuestionMethods(){
        SingleChoiceQuestion q = new SingleChoiceQuestion("Sample Title", "Sample Description", QuestionType.S, 2.5f, null);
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
    public void testEquals(){
        SingleChoiceQuestion q1 = new SingleChoiceQuestion("Title", "Description", QuestionType.S, 1.0f, null);
        q1.addChoice("Choice 1");
        q1.addChoice("Choice 2");

        SingleChoiceQuestion q2 = new SingleChoiceQuestion("Title", "Description", QuestionType.S, 1.0f, null);
        q2.addChoice("Choice 1");
        q2.addChoice("Choice 2");

        SingleChoiceQuestion q3 = new SingleChoiceQuestion("Different Title", "Description", QuestionType.S, 1.0f, null);
        q3.addChoice("Choice 1");
        q3.addChoice("Choice 2");

        Assert.assertTrue(q1.equals(q2));
        Assert.assertFalse(q1.equals(q3));

        SingleChoiceQuestion q4 = new SingleChoiceQuestion("Title", "Description", QuestionType.QO, 1.0f, 1.0f, 5.0f);
        SingleChoiceQuestion q5 = new SingleChoiceQuestion("Title", "Description", QuestionType.QO, 1.0f, 1.0f, 5.0f);
        Assert.assertTrue(q4.equals(q5));
    }
}