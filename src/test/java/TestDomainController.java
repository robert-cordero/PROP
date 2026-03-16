import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.*;

//package test;

import classes.*;

/**
 * Test class for DomainController.java using JUnit 4.
 *
 * ASSUMPTIONS (due to "no-mocks" constraint):
 * 1.  Admin, User, Survey, SurveyResponses, and all Question types exist and function correctly.
 * 2.  The static admin password is "admin123" as defined in DomainController.
 * 3.  Survey.java's removeQuestion() method is 1-indexed, so controller.removeQuestion(1) is correct.
 * 4.  Interactive methods (ending in ...Interactive()) are not tested as they require System.in.
 * 5.  analyzeActiveSurvey() is not tested as it depends on a complex clustering implementation.
 */
public class TestDomainController {

    private DomainController controller;

    // Para capturar la salida de System.out
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    // Para crear archivos y carpetas temporales para tests de E/S
    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Before
    public void setUp() {
        // Inicializa el controlador antes de cada test
        controller = new DomainController();
        
        // Redirige System.out para capturar la salida de la consola
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void tearDown() {
        // Restaura System.out
        System.setOut(originalOut);
    }

    // --- Métodos de Ayuda ---

    /**
     * Helper to log in as a standard admin for tests.
     */
    private Admin logInAsAdmin() {
        controller.logIn("TestAdmin", 1, true, "admin123");
        outContent.reset(); // Limpiar el "Admin user logged in."
        return (Admin) controller.getActiveUser();
    }

    /**
     * Helper to log in as a standard user for tests.
     */
    private User logInAsUser() {
        controller.logIn("TestUser", 2, false, null);
        outContent.reset(); // Limpiar el "User logged in."
        return controller.getActiveUser();
    }

    // --- Tests de Constructor y Estado Inicial ---

    @Test
    public void testConstructor() {
        assertNotNull("El controlador no debe ser nulo", controller);
        assertNull("El usuario activo debe ser nulo al inicio", controller.getActiveUser());
        assertNull("La encuesta activa debe ser nula al inicio", controller.getActiveSurvey());
        assertNotNull("La lista global de encuestas no debe ser nula", controller.getAllSurveys());
        assertEquals("La lista global de encuestas debe estar vacía", 0, controller.getAllSurveys().size());
    }

    // --- Tests de Gestión de Sesión ---

    @Test
    public void testLogIn_User() {
        boolean success = controller.logIn("TestUser", 1, false, null);
        assertTrue("El inicio de sesión de usuario debe tener éxito", success);
        assertNotNull("El usuario activo no debe ser nulo", controller.getActiveUser());
        assertEquals("El nombre de usuario debe ser correcto", "TestUser", controller.getActiveUser().getUsername());
        assertFalse("El usuario activo no debe ser Admin", controller.getActiveUser() instanceof Admin);
        assertTrue("Debe imprimir mensaje de éxito", outContent.toString().contains("User TestUser logged in."));
    }

    @Test
    public void testLogIn_Admin_Success() {
        boolean success = controller.logIn("TestAdmin", 1, true, "admin123");
        assertTrue("El inicio de sesión de admin debe tener éxito", success);
        assertNotNull("El usuario activo no debe ser nulo", controller.getActiveUser());
        assertTrue("El usuario activo debe ser Admin", controller.getActiveUser() instanceof Admin);
        assertTrue("Debe imprimir mensaje de éxito", outContent.toString().contains("Admin user TestAdmin logged in."));
    }

    @Test
    public void testLogIn_Admin_Fail() {
        boolean success = controller.logIn("TestAdmin", 1, true, "badpassword");
        assertFalse("El inicio de sesión de admin debe fallar", success);
        assertNull("El usuario activo debe ser nulo", controller.getActiveUser());
        assertTrue("Debe imprimir mensaje de error", outContent.toString().contains("Invalid admin password. Login failed."));
    }

    @Test
    public void testLogOut() {
        logInAsUser(); // Inicia sesión
        controller.logOut();
        assertNull("El usuario activo debe ser nulo después de logout", controller.getActiveUser());
        assertTrue("Debe imprimir mensaje de logout", outContent.toString().contains("Logging out TestUser."));
    }

    @Test
    public void testLogOut_NoUser() {
        controller.logOut();
        assertTrue("Debe imprimir mensaje 'No user'", outContent.toString().contains("No user is currently logged in."));
    }

    @Test
    public void testCreateUser_Static() {
        User user = DomainController.createUser("StaticUser", 10, false, null);
        assertNotNull(user);
        assertFalse("El usuario creado no debe ser Admin", user instanceof Admin);
    }

    @Test
    public void testCreateAdmin_Static_Success() {
        User admin = DomainController.createUser("StaticAdmin", 11, true, "admin123");
        assertNotNull(admin);
        assertTrue("El usuario creado debe ser Admin", admin instanceof Admin);
    }

    @Test
    public void testCreateAdmin_Static_Fail() {
        User user = DomainController.createUser("StaticAdminFail", 12, true, "badpass");
        assertNotNull(user);
        assertFalse("El usuario creado no debe ser Admin si la pass falla", user instanceof Admin);
        assertTrue("Debe imprimir error", outContent.toString().contains("Invalid admin password provided. Creating regular User instead."));
    }

    // --- Tests de Gestión de Encuestas ---

    @Test
    public void testCreateSurvey_AsAdmin() {
        Admin admin = logInAsAdmin();
        Survey survey = controller.createSurvey("Test Survey", "Description");
        
        assertNotNull("La encuesta creada no debe ser nula", survey);
        assertEquals("El título debe ser correcto", "Test Survey", survey.getTitle());
        assertEquals("La lista global debe tener 1 encuesta", 1, controller.getAllSurveys().size());
        assertEquals("La encuesta debe estar en la lista global", survey, controller.getAllSurveys().get(0));
        assertEquals("La lista del admin debe tener 1 encuesta", 1, admin.getSurveys().size());
        assertEquals("La encuesta debe estar en la lista del admin", survey, admin.getSurveys().get(0));
    }

    @Test
    public void testCreateSurvey_AsUser() {
        logInAsUser();
        Survey survey = controller.createSurvey("Test Survey", "Description");
        assertNull("La encuesta debe ser nula si la crea un User", survey);
        assertEquals("La lista global debe estar vacía", 0, controller.getAllSurveys().size());
        assertTrue("Debe imprimir error", outContent.toString().contains("Only Admin users can create surveys."));
    }

    @Test
    public void testSetActiveSurvey() {
        logInAsAdmin(); // CORRECCIÓN: Eliminada variable 'admin' no usada
        Survey s1 = controller.createSurvey("S1", "D1");
        Survey s2 = controller.createSurvey("S2", "D2");

        controller.setActiveSurvey(s2);
        assertSame("La encuesta activa debe ser S2", s2, controller.getActiveSurvey());
    }

    @Test
    public void testSetActiveSurvey_ByIndex() {
        logInAsAdmin(); // CORRECCIÓN: Eliminada variable 'admin' no usada
        controller.createSurvey("S1", "D1"); // CORRECCIÓN: Eliminada variable 's1' no usada
        Survey s2 = controller.createSurvey("S2", "D2");

        assertTrue("Debe ser exitoso", controller.setActiveSurvey(1));
        assertSame("La encuesta activa debe ser S2", s2, controller.getActiveSurvey());
    }

    @Test
    public void testSetActiveSurvey_ByIndex_Fail() {
        logInAsAdmin();
        controller.createSurvey("S1", "D1");

        assertFalse("Debe fallar para índice fuera de rango", controller.setActiveSurvey(99));
        // NOTA: El activeSurvey es nulo por defecto, pero si la encuesta 0 se
        // autoseleccionara, esta prueba podría fallar. El código de DC no lo hace.
        assertNull("La encuesta activa debe seguir siendo nula", controller.getActiveSurvey());
        assertTrue("Debe imprimir error", outContent.toString().contains("Invalid survey index."));
    }

    @Test
    public void testEditSurveyTitle() {
        logInAsAdmin();
        Survey s1 = controller.createSurvey("Old Title", "D1");
        controller.setActiveSurvey(s1);

        assertTrue("La edición debe ser exitosa", controller.editSurveyTitle("New Title"));
        assertEquals("El título debe actualizarse", "New Title", s1.getTitle());
    }

    @Test
    public void testEditSurveyDescription() {
        logInAsAdmin();
        Survey s1 = controller.createSurvey("Title", "Old Description");
        controller.setActiveSurvey(s1);

        assertTrue("La edición debe ser exitosa", controller.editSurveyDescription("New Description"));
        assertEquals("La descripción debe actualizarse", "New Description", s1.getDescription());
    }

    @Test
    public void testEditSurveyTitle_AsUser() {
        logInAsUser();
        // CORRECCIÓN: Usar constructor por defecto Survey()
        controller.getAllSurveys().add(new Survey());
        controller.setActiveSurvey(0);
        
        assertFalse("La edición debe fallar", controller.editSurveyTitle("New Title"));
        assertTrue("Debe imprimir error", outContent.toString().contains("Only Admin users can edit surveys."));
    }

    @Test
    public void testDeleteSurvey_AsAdmin_Owner() {
        Admin admin = logInAsAdmin();
        Survey s1 = controller.createSurvey("To Delete", "D1");
        controller.setActiveSurvey(s1);

        assertEquals("Debe haber 1 encuesta global", 1, controller.getAllSurveys().size());
        assertEquals("El admin debe tener 1 encuesta", 1, admin.getSurveys().size());
        
        assertTrue("El borrado debe ser exitoso", controller.deleteSurvey());
        
        assertEquals("La lista global debe estar vacía", 0, controller.getAllSurveys().size());
        assertEquals("La lista del admin debe estar vacía", 0, admin.getSurveys().size());
        assertNull("La encuesta activa debe limpiarse", controller.getActiveSurvey());
        assertTrue("Debe imprimir éxito", outContent.toString().contains("deleted successfully"));
    }

    @Test
    public void testDeleteSurvey_AsAdmin_NotOwner() {
        // Admin 1 crea la encuesta
        Admin admin1 = (Admin) DomainController.createUser("Admin1", 1, true, "admin123");
        // CORRECCIÓN: Usar constructor por defecto Survey()
        Survey s1 = new Survey(); 
        admin1.getSurveys().add(s1); // Admin 1 es propietario
        controller.getAllSurveys().add(s1); // Añadir a la lista global

        // Admin 2 inicia sesión e intenta borrarla
        logInAsAdmin(); // Este es "TestAdmin", no "Admin1"
        controller.setActiveSurvey(s1);

        assertFalse("El borrado debe fallar", controller.deleteSurvey());
        assertEquals("La lista global debe tener 1 encuesta", 1, controller.getAllSurveys().size());
        assertTrue("Debe imprimir error de propiedad", outContent.toString().contains("does not own survey"));
    }

    @Test
    public void testDeleteSurvey_AsUser() {
        logInAsUser();
        // CORRECCIÓN: Usar constructor por defecto Survey()
        controller.getAllSurveys().add(new Survey());
        controller.setActiveSurvey(0);

        assertFalse("El borrado debe fallar", controller.deleteSurvey());
        assertTrue("Debe imprimir error", outContent.toString().contains("Only Admin users can delete surveys."));
    }

    @Test
    public void testPrintAllSurveys() {
        logInAsAdmin();
        controller.createSurvey("Survey One", "D1");
        controller.createSurvey("Survey Two", "D2");
        outContent.reset(); // Limpiar salida de la creación

        controller.printAllSurveys();
        String output = outContent.toString();
        assertTrue("Debe mostrar Survey One", output.contains("0: Survey One"));
        assertTrue("Debe mostrar Survey Two", output.contains("1: Survey Two"));
    }

    // --- Tests de Gestión de Preguntas ---

    @Test
    public void testAddSingleChoiceQuestion() {
        logInAsAdmin();
        Survey s1 = controller.createSurvey("S1", "D1");
        controller.setActiveSurvey(s1);

        ArrayList<String> choices = new ArrayList<>(Arrays.asList("A", "B"));
        assertTrue("Debe añadir la pregunta", controller.addSingleChoiceQuestion("Q1", "Desc", "QN", choices, 1));
        assertEquals("La encuesta debe tener 1 pregunta", 1, s1.getQuestions().size());
    }

    @Test
    public void testAddOpenQuestion_NoAdmin() {
        logInAsUser();
        // CORRECCIÓN: Usar constructor por defecto Survey()
        controller.getAllSurveys().add(new Survey());
        controller.setActiveSurvey(0);

        assertFalse("No debe añadir la pregunta", controller.addOpenQuestion("Q1", "Desc", "S", 1));
        assertTrue("Debe imprimir error", outContent.toString().contains("Only Admin users can add questions."));
    }

    @Test
    public void testAddMultipleChoiceQuestion_NoActiveSurvey() {
        logInAsAdmin();
        ArrayList<String> choices = new ArrayList<>(Arrays.asList("A", "B"));
        assertFalse("No debe añadir la pregunta", controller.addMultipleChoiceQuestion("Q1", "Desc", "CQN", choices, 1));
        assertTrue("Debe imprimir error", outContent.toString().contains("No active survey selected"));
    }

    @Test
    public void testRemoveQuestion() {
        logInAsAdmin();
        Survey s1 = controller.createSurvey("S1", "D1");
        controller.setActiveSurvey(s1);
        controller.addOpenQuestion("Q1", "Desc", "S", 1);
        assertEquals("Debe tener 1 pregunta", 1, s1.getQuestions().size());

        // Asumiendo que removeQuestion es 1-indexed (basado en Survey.java)
        assertTrue("El borrado debe ser exitoso", controller.removeQuestion(1));
        assertEquals("Debe tener 0 preguntas", 0, s1.getQuestions().size());
    }

    @Test
    public void testRemoveLastQuestion() {
        logInAsAdmin();
        Survey s1 = controller.createSurvey("S1", "D1");
        controller.setActiveSurvey(s1);
        controller.addOpenQuestion("Q1", "Desc", "S", 1);
        controller.addOpenQuestion("Q2", "Desc", "N", 1);
        assertEquals("Debe tener 2 preguntas", 2, s1.getQuestions().size());

        assertTrue("El borrado debe ser exitoso", controller.removeLastQuestion());
        assertEquals("Debe tener 1 pregunta", 1, s1.getQuestions().size());
        assertEquals("La pregunta restante debe ser Q1", "Q1", s1.getQuestions().get(0).getTitle());
    }

    // --- Tests de Import/Export ---

    @Test
    public void testExportActiveSurvey() throws IOException {
        logInAsAdmin();
        controller.createSurvey("Export Test", "D1");
        controller.setActiveSurvey(0);
        File exportFile = tempFolder.newFile("testExport.json");

        assertTrue("La exportación debe ser exitosa", controller.exportActiveSurvey(exportFile.getAbsolutePath()));
        assertTrue("El archivo debe existir", exportFile.exists());
        assertTrue("El archivo debe tener contenido", exportFile.length() > 0);
        assertTrue("Debe imprimir éxito", outContent.toString().contains("exported successfully"));
    }

    @Test
    public void testImportSurvey() throws IOException {
        Admin admin = logInAsAdmin(); // CORRECCIÓN: Variable 'admin' ahora sí se usa
        
        String jsonContent = "{\"title\":\"Imported Survey\",\"description\":\"Desc\",\"questions\":[]}";
        File importFile = tempFolder.newFile("testImport.json");
        Files.write(Paths.get(importFile.getAbsolutePath()), jsonContent.getBytes());

        Survey importedSurvey = controller.importSurvey(importFile.getAbsolutePath());

        assertNotNull("La encuesta importada no debe ser nula", importedSurvey);
        assertEquals("El título debe ser correcto", "Imported Survey", importedSurvey.getTitle());
        assertEquals("La lista global debe tener 1 encuesta", 1, controller.getAllSurveys().size());
        assertEquals("La lista del admin debe tener 1 encuesta", 1, admin.getSurveys().size());
        assertSame("La encuesta debe ser la misma en ambas listas", controller.getAllSurveys().get(0), admin.getSurveys().get(0));
    }

    @Test
    public void testImportSurvey_IOError() {
        logInAsAdmin();
        Survey importedSurvey = controller.importSurvey("bad/path/nonexistent.json");
        assertNull("La encuesta debe ser nula", importedSurvey);
        assertTrue("Debe imprimir error", outContent.toString().contains("Error importing survey"));
    }

    // --- Tests de Respuestas (Export/Import) ---

    @Test
    public void testExportActiveSurveyResponses() throws IOException {
        logInAsAdmin();
        controller.createSurvey("Response Test", "D1");
        controller.setActiveSurvey(0);
        // La encuesta tiene un objeto SurveyResponses vacío por defecto
        
        File exportFile = tempFolder.newFile("responses.json");

        assertTrue("La exportación debe ser exitosa", controller.exportActiveSurveyResponses(exportFile.getAbsolutePath()));
        assertTrue("El archivo debe existir", exportFile.exists());
        assertTrue("Debe imprimir éxito", outContent.toString().contains("responses exported successfully"));
    }

    @Test
    public void testImportSurveyResponses() throws IOException {
        logInAsAdmin();
        controller.createSurvey("Response Test", "D1");
        controller.setActiveSurvey(0);

        // Crear un JSON de respuestas dummy (basado en la estructura probable)
        String jsonContent = "{\"surveyAnswers\":[]}";
        File importFile = tempFolder.newFile("responses.json");
        Files.write(Paths.get(importFile.getAbsolutePath()), jsonContent.getBytes());

        SurveyResponses responses = controller.importSurveyResponses(importFile.getAbsolutePath());
        assertNotNull("El objeto de respuestas no debe ser nulo", responses);
        assertNotNull("Las respuestas deben asignarse a la encuesta activa", controller.getActiveSurvey().getResponses());
    }

    @Test
    public void testImportSurveyResponses_NoActiveSurvey() {
        SurveyResponses responses = controller.importSurveyResponses("dummy/path");
        assertNull("Debe devolver nulo", responses);
        assertTrue("Debe imprimir error", outContent.toString().contains("No active survey to import responses into."));
    }

    @Test
    public void testAnalyzeActiveSurvey_KMEANSPP() {
        // --- 1. PREPARAR DATOS (Arrange) ---
        
        // Iniciar sesión como Admin
        Admin admin = logInAsAdmin();
        
        // Crear la encuesta y las preguntas
        Survey survey = controller.createSurvey("Test de Clustering", "Desc");
        controller.setActiveSurvey(survey);
        
        // Q1: Numérica (puntuación)
        controller.addOpenQuestion("Puntuación", "Del 1 al 10", "N", 1);
        // Q2: Cualitativa (animal)
        ArrayList<String> choices = new ArrayList<>(Arrays.asList("Perro", "Gato"));
        controller.addSingleChoiceQuestion("Animal Favorito", "Elige uno", "QN", choices, 1);
        
        // Obtener las preguntas para crear respuestas
        // Asumimos que getQuestion(index) es 1-indexado
        Question q1 = survey.getQuestion(1);
        Question q2 = survey.getQuestion(2);

        // Crear los usuarios
        User userAlice = new User("Alice", 101);
        User userBob = new User("Bob", 102);
        User userCharlie = new User("Charlie", 103);
        User userDavid = new User("David", 104);

        // Obtener el objeto de respuestas
        SurveyResponses responses = survey.getResponses();

        // Añadir respuestas del "Cluster A" (Perros, Puntuación alta)
        responses.addResponse(new Response(userAlice, q1, new ArrayList<>(Arrays.asList("10"))));
        responses.addResponse(new Response(userAlice, q2, new ArrayList<>(Arrays.asList("Perro"))));
        responses.addResponse(new Response(userBob, q1, new ArrayList<>(Arrays.asList("9"))));
        responses.addResponse(new Response(userBob, q2, new ArrayList<>(Arrays.asList("Perro"))));

        // Añadir respuestas del "Cluster B" (Gatos, Puntuación baja)
        responses.addResponse(new Response(userCharlie, q1, new ArrayList<>(Arrays.asList("1"))));
        responses.addResponse(new Response(userCharlie, q2, new ArrayList<>(Arrays.asList("Gato"))));
        responses.addResponse(new Response(userDavid, q1, new ArrayList<>(Arrays.asList("2"))));
        responses.addResponse(new Response(userDavid, q2, new ArrayList<>(Arrays.asList("Gato"))));

        // Limpiar la consola antes de ejecutar
        outContent.reset();

        // --- 2. EJECUTAR (Act) ---
        // Pedimos k=2 clusters usando el algoritmo "KMEANSPP"
        controller.analyzeActiveSurvey(2.0f, "KMEANSPP");

        // --- 3. VERIFICAR (Assert) ---
        String output = outContent.toString();

        System.out.println("--- SALIDA CAPTURADA ---");
        System.out.println(output);
        System.out.println("------------------------");

        assertTrue("La salida debe contener el título de resultados", 
            output.contains("Cluster Analysis Results:"));

        // --- LÓGICA DE ASERCIÓN CORREGIDA ---
        // Dividimos la salida en líneas
        String[] lines = output.split("\\R"); // \\R salta de línea universal

        boolean clusterA_found = false;
        boolean clusterB_found = false;

        for (String line : lines) {
            // Buscamos la línea que tiene a Alice Y Bob
            if (line.contains("Alice") && line.contains("Bob")) {
                // Nos aseguramos de que no esté mezclada
                if (!line.contains("Charlie") && !line.contains("David")) {
                    clusterA_found = true;
                }
            }
            
            // Buscamos la línea que tiene a Charlie Y David
            if (line.contains("Charlie") && line.contains("David")) {
                // Nos aseguramos de que no esté mezclada
                if (!line.contains("Alice") && !line.contains("Bob")) {
                    clusterB_found = true;
                }
            }
        }

        assertTrue("El clúster 'A' (Alice, Bob) no se encontró o está mezclado.", clusterA_found);
        assertTrue("El clúster 'B' (Charlie, David) no se encontró o está mezclado.", clusterB_found);
    }

    @Test
    public void testAnalyzeActiveSurvey_KMEANS() {
        // --- 1. PREPARAR DATOS (Arrange) ---
        
        // Iniciar sesión como Admin
        Admin admin = logInAsAdmin();
        
        // Crear la encuesta y las preguntas
        Survey survey = controller.createSurvey("Test de Clustering", "Desc");
        controller.setActiveSurvey(survey);
        
        // Q1: Numérica (puntuación)
        controller.addOpenQuestion("Puntuación", "Del 1 al 10", "N", 1);
        // Q2: Cualitativa (animal)
        ArrayList<String> choices = new ArrayList<>(Arrays.asList("Perro", "Gato"));
        controller.addSingleChoiceQuestion("Animal Favorito", "Elige uno", "QN", choices, 1);
        
        // Obtener las preguntas para crear respuestas
        // Asumimos que getQuestion(index) es 1-indexado
        Question q1 = survey.getQuestion(1);
        Question q2 = survey.getQuestion(2);

        // Crear los usuarios
        User userAlice = new User("Alice", 101);
        User userBob = new User("Bob", 102);
        User userCharlie = new User("Charlie", 103);
        User userDavid = new User("David", 104);

        // Obtener el objeto de respuestas
        SurveyResponses responses = survey.getResponses();

        // Añadir respuestas del "Cluster A" (Perros, Puntuación alta)
        responses.addResponse(new Response(userAlice, q1, new ArrayList<>(Arrays.asList("10"))));
        responses.addResponse(new Response(userAlice, q2, new ArrayList<>(Arrays.asList("Perro"))));
        responses.addResponse(new Response(userBob, q1, new ArrayList<>(Arrays.asList("9"))));
        responses.addResponse(new Response(userBob, q2, new ArrayList<>(Arrays.asList("Perro"))));

        // Añadir respuestas del "Cluster B" (Gatos, Puntuación baja)
        responses.addResponse(new Response(userCharlie, q1, new ArrayList<>(Arrays.asList("1"))));
        responses.addResponse(new Response(userCharlie, q2, new ArrayList<>(Arrays.asList("Gato"))));
        responses.addResponse(new Response(userDavid, q1, new ArrayList<>(Arrays.asList("2"))));
        responses.addResponse(new Response(userDavid, q2, new ArrayList<>(Arrays.asList("Gato"))));

        // Limpiar la consola antes de ejecutar
        outContent.reset();

        // --- 2. EJECUTAR (Act) ---
        // Pedimos k=2 clusters usando el algoritmo "KMEANSPP"
        controller.analyzeActiveSurvey(2.0f, "KMEANS");

        // --- 3. VERIFICAR (Assert) ---
        String output = outContent.toString();

        System.out.println("--- SALIDA CAPTURADA ---");
        System.out.println(output);
        System.out.println("------------------------");

        assertTrue("La salida debe contener el título de resultados", 
            output.contains("Cluster Analysis Results:"));

        // --- LÓGICA DE ASERCIÓN CORREGIDA ---
        // Dividimos la salida en líneas
        String[] lines = output.split("\\R"); // \\R salta de línea universal

        boolean clusterA_found = false;
        boolean clusterB_found = false;

        for (String line : lines) {
            // Buscamos la línea que tiene a Alice Y Bob
            if (line.contains("Alice") && line.contains("Bob")) {
                // Nos aseguramos de que no esté mezclada
                if (!line.contains("Charlie") && !line.contains("David")) {
                    clusterA_found = true;
                }
            }
            
            // Buscamos la línea que tiene a Charlie Y David
            if (line.contains("Charlie") && line.contains("David")) {
                // Nos aseguramos de que no esté mezclada
                if (!line.contains("Alice") && !line.contains("Bob")) {
                    clusterB_found = true;
                }
            }
        }

        assertTrue("El clúster 'A' (Alice, Bob) no se encontró o está mezclado.", clusterA_found);
        assertTrue("El clúster 'B' (Charlie, David) no se encontró o está mezclado.", clusterB_found);
    }
}
