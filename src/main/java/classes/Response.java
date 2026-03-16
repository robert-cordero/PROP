package classes;

import java.util.ArrayList;
import classes.User;
import classes.Question;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Representa la resposta d'un usuari a una pregunta concreta.
 * Conté tant l'usuari que respon com la pregunta i el contingut de la resposta.
 */
public class Response {

    private User user;// Usuari que ha respost
    @JsonIgnore
    private Question question;        // Pregunta a la qual es respon
    private ArrayList<String> answer; // Contingut de la resposta (una o més entrades)

    /**
     * Crea una nova resposta buida.
     */
    public Response() { }

    /**
     * Crea una nova resposta d'un usuari a una pregunta.
     *
     * @param user      Usuari que realitza la resposta.
     * @param question  Pregunta a la qual es dona resposta.
     * @param answer    Contingut de la resposta en format llista de strings.
     */
    public Response(User user, Question question, ArrayList<String> answer) {
        this.user = user;
        this.question = question;
        this.answer = answer;
    }

    /**
     * Retorna l'usuari que ha realitzat la resposta.
     *
     * @return Usuari que respon.
     */
    public User getUser() { 
        return user; 
    }

    /**
     * Retorna la pregunta associada a aquesta resposta.
     *
     * @return Pregunta contestada.
     */
    public Question getQuestion() { 
        return question; 
    }

    /**
     * Retorna el contingut de la resposta.
     * Pot contenir un únic valor o diversos segons el tipus de pregunta.
     *
     * @return Llista de valors de la resposta.
     */
    public ArrayList<String> getAnswer() { 
        return answer; 
    }
    
    // ---------- SETTERS (necessaris per Jackson) ----------

    public void setUser(User user) {
        this.user = user;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public void setAnswer(ArrayList<String> answer) {
        this.answer = answer;
    }

    /**
     * Retorna aquest mateix objecte Response.
     * Mètode mantingut per compatibilitat amb el diagrama.
     *
     * @return La mateixa instància de Response.
     */
    //@JsonIgnore
    public Response getResponse() { 
        return this; 
    }

    /**
     * Retorna el valor mínim admès per la pregunta associada.
     *
     * @return Valor mínim definit a la pregunta.
     */
    //@JsonIgnore
    public Float getQuestionMin() { 
        return question.getMin(); 
    }

    /**
     * Retorna el valor màxim admès per la pregunta associada.
     *
     * @return Valor màxim definit a la pregunta.
     */
    //@JsonIgnore
    public Float getQuestionMax() { 
        return question.getMax(); 
    }
}
