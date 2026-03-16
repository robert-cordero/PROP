package classes.strategies;

import java.util.ArrayList;
import classes.Response;

/**
 * Interfície que defineix el comportament de totes les estratègies de
 * normalització utilitzades en el sistema.
 *
 * Cada implementació transforma una llista de respostes d'una mateixa
 * pregunta en una llista de valors numèrics normalitzats segons un criteri
 * concret (lineal, per rang, ordinal, etc.).
 *
 * Aquesta interfície forma part del patró Strategy i permet que el procés
 * de normalització sigui interchangeable depenent del tipus de pregunta.
 */
public interface NormalizeStrategy {

    /**
     * Aplica l'algoritme de normalització definit per la implementació
     * concreta de l'estratègia.
     *
     * @param questionResponses  Llista de respostes d'una mateixa pregunta,
     *                           proporcionades com a objectes {@link Response}.
     *
     * @return Una llista de valors flotants que representen les respostes
     *         normalitzades segons l'estratègia aplicada.
     */
    ArrayList<Float> normalize(ArrayList<Response> questionResponses);
}
