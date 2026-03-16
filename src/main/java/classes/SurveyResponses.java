package classes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.HashMap;
import classes.User;
import classes.Response;
import classes.QuestionResponses;
import classes.Question;
import classes.Clustering;
import classes.ClusteringFactory;
import classes.types.QuestionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Gestiona totes les respostes d’una enquesta, agrupades per preguntes.
 *
 * Cada pregunta té associada una columna de respostes (QuestionResponses).
 * Aquesta classe permet:
 *  - Afegir respostes ordenadament segons l’usuari.
 *  - Normalitzar totes les respostes segons l’estratègia del tipus de pregunta.
 *  - Obtenir la matriu de respostes normalitzades transposada.
 *  - Aplicar un algoritme de clustering (K-Means, KMeans++).
 *  - Exportar i importar respostes en format JSON.
 *
 * Aquesta classe actua com a controlador principal
 * en el subsistema d’anàlisi de respostes.
 */
public class SurveyResponses {

    /** Llista de columnes de respostes, una per cada pregunta. */
    private List<QuestionResponses> surveyAnswers = new ArrayList<>();

    /** Llindar per al càlcul automàtic de k amb el mètode del colze. */
    private static final float ELBOW_THRESHOLD = 0.07f;

    /**
     * Crea un contenidor buit de respostes d’enquesta.
     */
    public SurveyResponses() { }

    /**
     * Crea un contenidor inicialitzat amb un conjunt de columnes de respostes.
     *
     * @param cols Columnes de respostes ja existents.
     */
    public SurveyResponses(List<QuestionResponses> cols) {
        Objects.requireNonNull(cols, "columns");
        this.surveyAnswers.addAll(cols);
    }

    /**
     * Retorna la columna de respostes associada a una pregunta.
     * Si no existeix, es crea automàticament.
     *
     * @param q Pregunta per a la qual es vol obtenir les respostes.
     * @return La columna de respostes corresponent.
     */
    private QuestionResponses getOrCreateColumn(Question q) {
        for (QuestionResponses qr : surveyAnswers) {
            if (qr.getQuestion().equals(q)) {
                return qr; // ja existia
            }
        }

        // Si no existeix, la creem
        QuestionResponses newQR = new QuestionResponses(q);
        surveyAnswers.add(newQR);
        return newQR;
    }

    /**
     * Afegeix una resposta r a la columna corresponent a la seva pregunta.
     * Si la columna no existeix, es crea automàticament.
     *
     * @param r Resposta que s’ha d’afegir.
     */
    public void addResponse(Response r) {
        Question q = r.getQuestion();
        QuestionResponses qr = getOrCreateColumn(q);
        qr.addResponse(r);
    }

    /**
     * Retorna aquesta mateixa instància.
     * Mètode mantingut per compatibilitat amb l’UML.
     *
     * @return La mateixa instància de SurveyResponses.
     */
    @JsonIgnore
    public SurveyResponses getSurveyResponses() {
        return this;
    }

    /**
     * Retorna totes les columnes de respostes, una per pregunta.
     *
     * @return Llista de QuestionResponses.
     */
    public List<QuestionResponses> getSurveyAnswers() {
        return surveyAnswers;
    }

    /**
     * Normalitza totes les columnes de respostes aplicant l’estratègia adequada
     * segons el tipus de cada pregunta.
     *
     * @return Matriu de valors normalitzats (files = preguntes, columnes = usuaris).
     */
    public ArrayList<ArrayList<Float>> normalize() {
        ArrayList<ArrayList<Float>> result = new ArrayList<>();
        for (QuestionResponses qr : surveyAnswers) {
            result.add(qr.normalize());
        }
        return result;
    }

    /**
     * Retorna la matriu normalitzada transposada, on cada fila representa
     * un usuari i cada columna una pregunta. Aquesta representació és la que
     * requereixen els algoritmes de clustering.
     *
     * @return Matriu transposada de valors normalitzats.
     */
    public ArrayList<ArrayList<Float>> normalizeTransposed() {
        ArrayList<ArrayList<Float>> original = normalize();

        if (original.isEmpty()) {
            return new ArrayList<>();
        }

        int rows = original.size();        
        int cols = original.get(0).size(); 

        ArrayList<ArrayList<Float>> transposed = new ArrayList<>();

        for (int c = 0; c < cols; c++) {
            ArrayList<Float> newRow = new ArrayList<>();
            for (int r = 0; r < rows; r++) {
                newRow.add(original.get(r).get(c));
            }
            transposed.add(newRow);
        }

        return transposed;
    }

    /**
     * Aplica un algoritme de clustering sobre les respostes normalitzades
     * i retorna un mapa que associa cada clúster amb la llista d’usuaris que el formen.
     *
     * <p>El procés inclou:</p>
     * <ol>
     *   <li>Construir el vector de pesos de les preguntes.</li>
     *   <li>Obtenir la matriu normalitzada transposada.</li>
     *   <li>
     *       Si k < 1: aplicar el mètode del colze executant múltiples
     *       clusterings fins trobar la millora mínima acceptable.
     *   </li>
     *   <li>Crear el model definitiu mitjançant ClusteringFactory.</li>
     *   <li>Executar el model i obtenir els índexs dels usuaris per clúster.</li>
     *   <li>Convertir aquests índexs en objectes User.</li>
     * </ol>
     *
     * @param k Nombre de clústers. Si és menor que 1, es calcula automàticament.
     * @param algorithm Algoritme de clustering ("KMEANS", "KMEANSPP"...).
     * @return Mapa de clústers a llista d’objectes User.
     */
    public Map<Integer, List<User>> analyzeSurvey(float k, String algorithm) {

        // 1. Crear vector de pesos
        List<Float> weights = new ArrayList<>();
        for (QuestionResponses qr : surveyAnswers) {
            weights.add(qr.getQuestion().getWeight());
        }

        // 2. Matriu normalitzada transposada
        ArrayList<ArrayList<Float>> data = normalizeTransposed();

        // 3. Càlcul automàtic de k amb el mètode del colze
        if (k < 1) {
            float prevQuality = -Float.MAX_VALUE;
            int bestK = 1;
            int maxK = data.size();

            for (int tempK = 1; tempK <= maxK; tempK++) {

                Clustering tempModel = ClusteringFactory.create(algorithm, data, weights, tempK);
                tempModel.execute();
                float quality = tempModel.getQuality();

                float improvement =
                    (prevQuality == -Float.MAX_VALUE)
                    ? Float.MAX_VALUE
                    : (quality - prevQuality) / Math.abs(prevQuality);

                if (improvement < ELBOW_THRESHOLD) {
                    bestK = tempK - 1;
                    break;
                }

                bestK = tempK;
                prevQuality = quality;
            }

            k = bestK;
        }

        // 4. Crear model definitiu
        Clustering clustering = ClusteringFactory.create(algorithm, data, weights, (int) k);
        clustering.execute();

        // 5. Map<clusterId, índexs>
        Map<Integer, ArrayList<Integer>> clusterIndexes = clustering.getClusters();

        // 6. Convertir índexs a objectes User
        Map<Integer, List<User>> result = new HashMap<>();
        List<Response> firstResponses = surveyAnswers.get(0).getQuestionAnswers();

        for (Map.Entry<Integer, ArrayList<Integer>> entry : clusterIndexes.entrySet()) {
            List<User> usersInCluster = new ArrayList<>();
            for (Integer idx : entry.getValue()) {
                usersInCluster.add(firstResponses.get(idx).getUser());
            }
            result.put(entry.getKey(), usersInCluster);
        }

        return result;
    }

    /**
     * Exporta un objecte SurveyResponses a un fitxer JSON.
     *
     * @param filePath Ruta del fitxer.
     * @param survey Objecte a exportar.
     * @throws Exception Si no es pot escriure el fitxer.
     */
    public void exportSurveyResponses(String filePath) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        String json = mapper.writeValueAsString(this);
        Files.writeString(Path.of(filePath), json);
    }


    /**
     * Importa un objecte SurveyResponses des d’un fitxer JSON.
     *
     * @param filePath Ruta del fitxer JSON.
     * @return L’objecte SurveyResponses carregat.
     * @throws Exception Si el fitxer no es pot llegir o el JSON és invàlid.
     */
    public SurveyResponses importSurveyResponses(String filePath) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String json = Files.readString(Path.of(filePath));
        return mapper.readValue(json, SurveyResponses.class);
    }

    public static void main(String[] args) {
        System.out.println("SurveyResponses class works!");
        MultipleChoiceQuestion q = new MultipleChoiceQuestion("What is your favorite color?", "desc", QuestionType.CQO ,1.0f, 1.0f, 5.0f);
        SingleChoiceQuestion q2 = new SingleChoiceQuestion("title", "description", QuestionType.S, 1.0f, null);
        OpenQuestion q3 = new OpenQuestion("title", "description", QuestionType.S, 2.0f);
        User u = new User("user1", 12);
        Response r = new Response(u, q, new ArrayList<String>(List.of("2.0f")));
        Response r2 = new Response(u, q2, new ArrayList<String>(List.of("Blue")));
        Response r3 = new Response(u, q3, new ArrayList<String>(List.of("Green")));
        SurveyResponses sr = new SurveyResponses();
        sr.addResponse(r);
        try {
            sr.exportSurveyResponses("survey_responses_test.json");
            SurveyResponses sr2 = sr.importSurveyResponses("survey_responses_test.json");
            System.out.println("Imported SurveyResponses successfully!");
        } catch (Exception e) {
            System.out.println("Error during export/import: " + e.getMessage());
        }
    }
}
