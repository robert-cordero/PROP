
import classes.QuestionResponses;
import classes.Response;
import classes.User;
import classes.types.QuestionType;


import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

public class QuestionResponsesTest {

    private TestQuestion q1;
    private QuestionResponses qr;

    @Before
    public void setup() {
        q1 = new TestQuestion(1, "Pregunta test", QuestionType.N);
        qr = new QuestionResponses(q1);
    }

    // ------------------------------------------
    // ✔ Test 1: Inserció ordenada per ID d’usuari
    // ------------------------------------------
    @Test
    public void testAddResponseOrdered() {

        Response r3 = new Response(new User("u3", 3), q1, new ArrayList<>());
        Response r1 = new Response(new User("u1", 1), q1, new ArrayList<>());
        Response r2 = new Response(new User("u2", 2), q1, new ArrayList<>());

        qr.addResponse(r3);
        qr.addResponse(r1);
        qr.addResponse(r2);

        ArrayList<Response> list = qr.getQuestionAnswers();

        assertEquals(1, list.get(0).getUser().getUserId());
        assertEquals(2, list.get(1).getUser().getUserId());
        assertEquals(3, list.get(2).getUser().getUserId());
    }

    // ---------------------------------------------------
    // ✔ Test 2: Error si la resposta és d’una altra pregunta
    // ---------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testAddResponseWrongQuestionThrows() {
        TestQuestion q2 = new TestQuestion(2, "Pregunta 2", QuestionType.N);
        Response wrong = new Response(new User("u1", 1), q2, new ArrayList<>());
        qr.addResponse(wrong);
    }

    // --------------------------------------------------------
    // ✔ Test 3: Error si un usuari intenta respondre dues vegades
    // --------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testAddResponseDuplicateThrows() {
        Response r1 = new Response(new User("u1", 1), q1, new ArrayList<>());
        Response dup = new Response(new User("u1", 1), q1, new ArrayList<>());

        qr.addResponse(r1);
        qr.addResponse(dup); // ha de fallar
    }

    // ----------------------------
    // ✔ Test 4: getQuestion funciona
    // ----------------------------
    @Test
    public void testGetQuestion() {
        assertEquals(q1, qr.getQuestion());
    }

    // -----------------------------------------------
    // ✔ Test 5: getQuestionAnswers comença buit
    // -----------------------------------------------
    @Test
    public void testGetAnswersInitiallyEmpty() {
        assertTrue(qr.getQuestionAnswers().isEmpty());
    }

    // ----------------------------------------------------------
    // ✔ Test 6: normalize() s’executa sense errors
    // ----------------------------------------------------------
    @Test
    public void testNormalizeRuns() {

        Response r1 = new Response(new User("u1", 1), q1, new ArrayList<>());
        r1.getAnswer().add("5"); // necessari per NStrategy

        qr.addResponse(r1);

        try {
            qr.normalize();
        } catch (Exception e) {
            fail("normalize() ha llençat una excepció: " + e);
        }
    }
}
