import classes.*;
import classes.types.*;

import classes.User;
import classes.Question;
import classes.types.QuestionType;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class SurveyResponsesTest {

    private SurveyResponses survey;
    private Question q1;
    private Question q2;
    private User u1;
    private User u2;

    @Before
    public void setup() {
        survey = new SurveyResponses();

        // El teu Question real demana: title, description, type, weight
        q1 = new TestQuestion(1, "P1", QuestionType.N);
        q2 = new TestQuestion(2, "P2", QuestionType.N);


        u1 = new User("Marc", 1);
        u2 = new User("Anna", 2);
    }

    private Response createResponse(User u, Question q, String value) {
        ArrayList<String> vals = new ArrayList<>();
        vals.add(value);
        return new Response(u, q, vals);
    }

    @Test
    public void testAddResponseCreatesColumnIfMissing() {
        assertEquals(0, survey.getSurveyAnswers().size());

        survey.addResponse(createResponse(u1, q1, "5"));

        assertEquals(1, survey.getSurveyAnswers().size());
        assertEquals(q1, survey.getSurveyAnswers().get(0).getQuestion());
        assertEquals(1, survey.getSurveyAnswers().get(0).getQuestionAnswers().size());
    }

    @Test
    public void testAddResponseMaintainsOrderByUserId() {

        survey.addResponse(createResponse(u2, q1, "7")); // user 2
        survey.addResponse(createResponse(u1, q1, "5")); // user 1

        List<Response> list = survey.getSurveyAnswers().get(0).getQuestionAnswers();
        assertEquals(1, list.get(0).getUser().getUserId());
        assertEquals(2, list.get(1).getUser().getUserId());
    }

    @Test
    public void testNormalize() {
        survey.addResponse(createResponse(u1, q1, "2"));
        survey.addResponse(createResponse(u2, q1, "4"));

        ArrayList<ArrayList<Float>> norm = survey.normalize();

        assertEquals(1, norm.size());
        assertEquals(Arrays.asList(0.0f, 1.0f), norm.get(0));
    }

    @Test
    public void testNormalizeTransposed() {
        survey.addResponse(createResponse(u1, q1, "2"));
        survey.addResponse(createResponse(u2, q1, "4"));

        ArrayList<ArrayList<Float>> trans = survey.normalizeTransposed();

        assertEquals(2, trans.size());
        assertEquals(1, trans.get(0).size());
        assertEquals(1, trans.get(1).size());

        assertEquals(0.0f, trans.get(0).get(0), 0.0001);
        assertEquals(1.0f, trans.get(1).get(0), 0.0001);
    }

    @Test
    public void testAnalyzeSurveyWithKMeans() {
        survey.addResponse(createResponse(u1, q1, "1"));
        survey.addResponse(createResponse(u2, q1, "10"));

        Map<Integer, List<User>> clusters = survey.analyzeSurvey(2, "KMEANS");

        assertEquals(2, clusters.size());
    }

    @Test
    public void testAnalyzeSurveyAutomaticK() {
        User u3 = new User("Third", 3);

        survey.addResponse(createResponse(u1, q1, "1"));
        survey.addResponse(createResponse(u2, q1, "2"));
        survey.addResponse(createResponse(u3, q1, "3"));

        Map<Integer, List<User>> clusters = survey.analyzeSurvey(0, "KMEANS");

        assertTrue(clusters.size() >= 1);
    }

    @Test
    public void testExportAndImportSurvey() throws Exception {
        survey.addResponse(createResponse(u1, q1, "5"));
        survey.addResponse(createResponse(u2, q1, "7"));

        String path = "test_export.json";
        survey.exportSurveyResponses(path);

        assertTrue(new File(path).exists());

        SurveyResponses loaded = new SurveyResponses().importSurveyResponses(path);

        assertEquals(1, loaded.getSurveyAnswers().size());
        assertEquals(2, loaded.getSurveyAnswers().get(0).getQuestionAnswers().size());

        new File(path).delete();
    }
}