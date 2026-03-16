package classes;

import java.util.ArrayList;
import classes.Question;
import classes.Response;
import classes.StrategyFactory;
import classes.strategies.*;

import com.fasterxml.jackson.annotation.JsonIgnore;


public class QuestionResponses {

    private Question question;                  // Pregunta asociada al conjunto de respuestas
    private ArrayList<Response> questionAnswers; // Respuestas de los usuarios a esta pregunta

    /**
     * Crea un nuevo contenedor de respuestas vacio.
     */
    public QuestionResponses() { }

    /**
     * Crea un nuevo contenedor de respuestas para una pregunta.
     *
     * @param q Pregunta a la que pertenecen las respuestas.
     */
    public QuestionResponses(Question q) {
        this.question = q;
        this.questionAnswers = new ArrayList<>();
    }

    /**
     * Crea un contenedor de respuestas inicializado con una lista ya existente.
     *
     * @param q  Pregunta asociada.
     * @param qr Lista de respuestas iniciales.
     */
    public QuestionResponses(Question q, ArrayList<Response> qr) {
        this.question = q;
        this.questionAnswers = qr;
    }

    public void addResponse(Response r) {
        if (!r.getQuestion().equals(question)) {
            throw new IllegalArgumentException("La respuesta no pertenece a esta pregunta.");
        }

        int userId = r.getUser().getUserId();
        int index = 0;

        // Recorrer la lista hasta encontrar posición de inserción
        while (index < questionAnswers.size()) {
            int currentId = questionAnswers.get(index).getUser().getUserId();

            // Si ya existe una respuesta del mismo usuario → error
            if (currentId == userId) {
                throw new IllegalStateException("El usuario ya ha respondido a esta pregunta.");
            }

            // Si encontramos un ID mayor, aquí debe insertarse
            if (currentId > userId) {
                break;
            }

            index++;
        }

        // Insertar manteniendo orden ascendente por ID
        questionAnswers.add(index, r);
    }


    /**
     * Devuelve este mismo objeto. Método incluido por compatibilidad.
     *
     * @return El propio objeto QuestionResponses.
     */
    @JsonIgnore
    public QuestionResponses getQuestionResponses() {
        return this;
    }

    /**
     * Devuelve todas las respuestas registradas para esta pregunta.
     *
     * @return Lista de respuestas de los usuarios.
     */
    public ArrayList<Response> getQuestionAnswers() {
        return questionAnswers;
    }

    /**
     * Devuelve la pregunta asociada a este conjunto de respuestas.
     *
     * @return La pregunta correspondiente.
     */
    public Question getQuestion() {
        return question;
    }

    /**
     * Normaliza las respuestas usando la estrategia correspondiente
     * al tipo de la pregunta (obtenida desde StrategyFactory).
     *
     * @return Lista de valores normalizados.
     */
    public ArrayList<Float> normalize() {
        return StrategyFactory.create(question.getType()).normalize(questionAnswers);
    }

    // ---------- SETTERS per JSON ----------

    public void setQuestion(Question q) {
        this.question = q;
    }

    public void setQuestionAnswers(ArrayList<Response> qr) {
        this.questionAnswers = qr;
    }
}
