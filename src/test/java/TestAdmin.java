import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;

//package test;

import org.junit.*;

import classes.*;
import classes.types.*;

import java.util.ArrayList;

/**
 * Test class for Admin.java using JUnit 4.
 * * ASSUMPTIONS (due to "no-mocks" constraint):
 * 1.  `Survey` class exists and its methods (setTitle, getTitle, addQuestion,
 * getQuestionCount, printSurvey, exportSurvey, importSurvey, etc.) work as expected.
 * 2.  `User` class (superclass) exists and its constructor is valid.
 * 3.  `classes.types.QuestionType` enum exists with the specified values (N, QO, etc.).
 * 4.  The console-interactive methods (e.g., `addSingleChoiceQuestionToSurvey(Survey)`)
 * are NOT tested here, as testing System.in without mocks is not feasible.
 */
public class TestAdmin {

    private Admin admin;
    private Survey testSurvey; // Una encuesta para usar en múltiples tests

    // Para capturar la salida de System.out (para printSurvey y errores)
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    // Para crear archivos y carpetas temporales para tests de E/S
    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Before
    public void setUp() {
        // Inicializa el admin antes de cada test
        admin = new Admin("testAdmin", 1);
        
        // Crea una encuesta base para no repetir código
        testSurvey = admin.createSurvey(); 
        
        // Redirige System.out para capturar la salida de la consola
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void tearDown() {
        // Restaura System.out
        System.setOut(originalOut);
    }

    @Test
    public void testConstructor() {
        // Crea un admin local SÓLO para este test
        Admin localAdmin = new Admin("constructorAdmin", 99); 

        assertNotNull("El admin no debería ser nulo", localAdmin);
        assertNotNull("La lista de encuestas no debe ser nula", localAdmin.getSurveys());
        // Esta aserción ahora sí funcionará
        assertEquals("La lista de encuestas debe estar vacía al inicio", 0, localAdmin.getSurveys().size());
    }

    @Test
    public void testCreateSurvey() {
        // La encuesta 'testSurvey' ya fue creada en setUp()
        assertEquals("Debería haber 1 encuesta después de setUp", 1, admin.getSurveys().size());
        assertSame("La encuesta en la lista debe ser la misma que la creada", testSurvey, admin.getSurveys().get(0));

        // Crea una segunda encuesta
        Survey survey2 = admin.createSurvey();
        assertEquals("Debería haber 2 encuestas", 2, admin.getSurveys().size());
        assertSame("La segunda encuesta debe estar en la lista", survey2, admin.getSurveys().get(1));
    }

    @Test
    public void testGetSurveys() {
        ArrayList<Survey> surveys = admin.getSurveys();
        assertNotNull(surveys);
        assertEquals(1, surveys.size()); // De la encuesta creada en setUp
    }

    @Test
    public void testDeleteSurvey() {
        assertTrue("Debería poder borrar la encuesta que creó", admin.deleteSurvey(testSurvey));
        assertEquals("La lista de encuestas debería estar vacía", 0, admin.getSurveys().size());

        // Probar a borrar una encuesta que no está en la lista
        Survey otherSurvey = new Survey(); // Asumiendo constructor público
        assertFalse("No debería poder borrar una encuesta que no creó", admin.deleteSurvey(otherSurvey));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeleteSurveyNull() {
        admin.deleteSurvey(null);
    }

    @Test
    public void testEditSurveyTitle() {
        admin.editSurveyTitle(testSurvey, "Nuevo Título");
        // Asumimos que Survey tiene un getter
        assertEquals("El título de la encuesta debió cambiar", "Nuevo Título", testSurvey.getTitle());
    }

    @Test
    public void testEditSurveyDescription() {
        admin.editSurveyDescription(testSurvey, "Nueva Descripción");
        // Asumimos que Survey tiene un getter
        assertEquals("La descripción debió cambiar", "Nueva Descripción", testSurvey.getDescription());
    }

    // --- Tests de añadir preguntas (Single Choice) ---

    @Test
    public void testAddSingleChoiceQuestionWithChoices() {
        ArrayList<String> choices = new ArrayList<>(Arrays.asList("Si", "No"));
        admin.addSingleChoiceQuestionToSurvey(testSurvey, "Pregunta 1", "Desc", "QN", choices, 1);
        
        // CORRECCIÓN 2: Usar getQuestions().size() en lugar de getQuestionCount()
        assertEquals("La encuesta debería tener 1 pregunta", 1, testSurvey.getQuestions().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddSingleChoiceQuestionWithChoicesInvalidType() {
        ArrayList<String> choices = new ArrayList<>(Arrays.asList("Si", "No"));
        admin.addSingleChoiceQuestionToSurvey(testSurvey, "Pregunta 1", "Desc", "TIPO_INVALIDO", choices, 1);
    }

    @Test
    public void testAddSingleChoiceQuestionWithRange() {
        admin.addSingleChoiceQuestionToSurvey(testSurvey, "Pregunta Rango", "Desc", "QO", 2, 1.0f, 5.0f);
        // CORRECCIÓN 2: Usar getQuestions().size()
        assertEquals("La encuesta debería tener 1 pregunta", 1, testSurvey.getQuestions().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddSingleChoiceQuestionWithRangeInvalidType() {
        admin.addSingleChoiceQuestionToSurvey(testSurvey, "Pregunta Rango", "Desc", "N", 2, 1.0f, 5.0f);
    }

    // --- Tests de añadir preguntas (Multiple Choice) ---

    @Test
    public void testAddMultipleChoiceQuestionWithChoices() {
        ArrayList<String> choices = new ArrayList<>(Arrays.asList("A", "B", "C"));
        admin.addMultipleChoiceQuestionToSurvey(testSurvey, "Pregunta Multi", "Desc", "CQN", choices, 1);
        // CORRECCIÓN 2: Usar getQuestions().size()
        assertEquals("La encuesta debería tener 1 pregunta", 1, testSurvey.getQuestions().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddMultipleChoiceQuestionWithChoicesInvalidType() {
        ArrayList<String> choices = new ArrayList<>(Arrays.asList("A", "B", "C"));
        admin.addMultipleChoiceQuestionToSurvey(testSurvey, "Pregunta Multi", "Desc", "N", choices, 1);
    }

    @Test
    public void testAddMultipleChoiceQuestionWithRange() {
        admin.addMultipleChoiceQuestionToSurvey(testSurvey, "Pregunta Rango Multi", "Desc", "CQO", 3, 0f, 10f);
        // CORRECCIÓN 2: Usar getQuestions().size()
        assertEquals("La encuesta debería tener 1 pregunta", 1, testSurvey.getQuestions().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddMultipleChoiceQuestionWithRangeInvalidType() {
        admin.addMultipleChoiceQuestionToSurvey(testSurvey, "Pregunta Rango Multi", "Desc", "INVALIDO", 3, 0f, 10f);
    }

    // --- Tests de añadir preguntas (Open) ---

    @Test
    public void testAddOpenQuestionToSurvey() {
        admin.addOpenQuestionToSurvey(testSurvey, "Pregunta Abierta", "Desc", "S", 1);
        // CORRECCIÓN 2: Usar getQuestions().size()
        assertEquals("La encuesta debería tener 1 pregunta", 1, testSurvey.getQuestions().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddOpenQuestionToSurveyInvalidType() {
        admin.addOpenQuestionToSurvey(testSurvey, "Pregunta Abierta", "Desc", "QO", 1);
    }

    // --- Tests de eliminar preguntas ---

    @Test
    public void testRemoveQuestionFromSurvey() {
        admin.addOpenQuestionToSurvey(testSurvey, "Q1", "D1", "N", 1);
        admin.addOpenQuestionToSurvey(testSurvey, "Q2", "D2", "S", 1);

        assertEquals(2, testSurvey.getQuestions().size());

        admin.removeQuestionFromSurvey(testSurvey, 1); 

        assertEquals(1, testSurvey.getQuestions().size());
    }

    @Test
    public void testRemoveLastQuestionFromSurvey() {
        admin.addOpenQuestionToSurvey(testSurvey, "Q1", "D1", "N", 1);
        admin.addOpenQuestionToSurvey(testSurvey, "Q2", "D2", "S", 1);
        // CORRECCIÓN 2: Usar getQuestions().size()
        assertEquals(2, testSurvey.getQuestions().size());

        admin.removeLastQuestionFromSurvey(testSurvey);
        // CORRECCIÓN 2: Usar getQuestions().size()
        assertEquals(1, testSurvey.getQuestions().size());
    }

    // --- Tests de E/S y Consola ---

    @Test
    public void testPrintSurvey() {
        admin.editSurveyTitle(testSurvey, "Encuesta para Imprimir");
        admin.printSurvey(testSurvey);
        
        // Asumimos que Survey.printSurvey() imprime el título
        assertTrue("La salida de la consola debe contener el título", 
            outContent.toString().contains("Encuesta para Imprimir"));
    }

    @Test
    public void testExportSurvey() throws IOException {
        File tempFile = tempFolder.newFile("testExport.txt");
        String path = tempFile.getAbsolutePath();
        
        admin.exportSurvey(testSurvey, path);

        assertTrue("El archivo de exportación debe existir", tempFile.exists());
        assertTrue("El archivo de exportación no debe estar vacío", tempFile.length() > 0);
    }

    @Test
    public void testExportSurveyError() {
        // Ruta inválida (directorio no existe)
        String invalidPath = "/ruta/invalida/que/no/existe/export.txt";
        admin.exportSurvey(testSurvey, invalidPath);

        // El método Admin.java imprime el error en la consola
        assertTrue("Debe imprimir un mensaje de error", 
            outContent.toString().contains("Error exporting survey:"));
    }

    @Test
    public void testImportSurvey() throws IOException {
        // Primero, creamos un archivo dummy para importar
        // Nota: para que esto funcione, Survey.importSurvey debe poder
        // manejar un archivo de texto simple (aunque en la práctica
        // requeriría un JSON válido, pero el test solo prueba la llamada)
        File tempFile = tempFolder.newFile("testImport.txt");
        Files.write(Paths.get(tempFile.getAbsolutePath()), "{\"title\":\"Test Import\"}".getBytes()); // JSON mínimo
        
        String path = tempFile.getAbsolutePath();
        
        // Guardamos el número de encuestas ANTES de importar
        int surveysBefore = admin.getSurveys().size();
        
        admin.importSurvey(path);

        // El método Admin.importSurvey() llama a Survey.importSurvey() (static)
        // PERO NO AÑADE la encuesta a la lista 'surveys' del admin.
        // Esto parece un posible error de diseño en Admin.java, pero lo probamos
        // tal cual está escrito.
        int surveysAfter = admin.getSurveys().size();
        assertEquals("ImportSurvey no debe añadir la encuesta a la lista del admin",
            surveysBefore, surveysAfter);
        
        // Verificamos que no haya impreso un error
        assertFalse("No debe haber error en la consola", 
            outContent.toString().contains("Error importing survey:"));
    }

    @Test
    public void testImportSurveyError() {
        String invalidPath = "/ruta/invalida/que/no/existe/import.txt";
        admin.importSurvey(invalidPath);

        // El método Admin.java imprime el error en la consola
        assertTrue("Debe imprimir un mensaje de error", 
            outContent.toString().contains("Error importing survey:"));
    }
}