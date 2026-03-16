
import classes.Response;
import classes.User;
import classes.types.QuestionType;
import classes.Question;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.ArrayList;

// ---------------------------------------------------------------------------
// SUBCLASSE NECESSÀRIA PER TESTEJAR (Question és abstracta en el projecte real)
// ---------------------------------------------------------------------------
class FakeQuestion extends Question {

    private float min = 0f;
    private float max = 10f;

    public FakeQuestion(String title, String description) {
        super(title, description, QuestionType.N, 1.0f);
    }

    @Override
    public float getMin() { return min; }

    @Override
    public float getMax() { return max; }

    @Override
    public String getSubclass() { return "FakeQuestion"; }

    @Override
    public ArrayList<String> generateAnswer() { return new ArrayList<>(); }
}

public class ResponseTest {

    private User user;
    private Question question;
    private ArrayList<String> answer;
    private Response response;

    @Before
    public void setup() {

        // ✔ Crear usuari (ordre correcte: username + id)
        user = new User("usuari_test", 1);

        // ✔ Crear una pregunta funcional per al test
        question = new FakeQuestion("P1", "Pregunta test");

        // ✔ Crear resposta
        answer = new ArrayList<>();
        answer.add("5");

        response = new Response(user, question, answer);
    }

    @Test
    public void testConstructor() {
        assertEquals(user, response.getUser());
        assertEquals(question, response.getQuestion());
        assertEquals(answer, response.getAnswer());
    }

    @Test
    public void testGetUser() {
        assertEquals(user, response.getUser());
    }

    @Test
    public void testGetQuestion() {
        assertEquals(question, response.getQuestion());
    }

    @Test
    public void testGetAnswer() {
        assertEquals(1, response.getAnswer().size());
        assertEquals("5", response.getAnswer().get(0));
    }

    @Test
    public void testGetResponse() {
        assertSame(response, response.getResponse());
    }

    @Test
    public void testGetQuestionMin() {
        assertEquals(0f, response.getQuestionMin(), 0.0001);
    }

    @Test
    public void testGetQuestionMax() {
        assertEquals(10f, response.getQuestionMax(), 0.0001);
    }
}
