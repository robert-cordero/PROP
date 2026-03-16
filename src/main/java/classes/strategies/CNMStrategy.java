package classes.strategies;

import java.util.ArrayList;

import classes.Response;
import classes.types.QuestionType;
import classes.StrategyFactory;

/**
 * Estratègia de normalització per al tipus de pregunta CNM
 * (Conjunt numèric no monòton).
 *
 * Aquesta estratègia redueix cada resposta múltiple a un únic
 * valor mitjançant la mitjana aritmètica i després delega la
 * normalització final a l’estratègia {@link NStrategy}.
 */
public class CNMStrategy implements NormalizeStrategy {

    /**
     * Normalitza una llista de respostes aplicant el procés CNM:
     * <ol>
     *     <li>Reduir cada resposta múltiple a un sol valor (mitjana).</li>
     *     <li>Construir un nou conjunt de respostes reduïdes.</li>
     *     <li>Aplicar l'estratègia NStrategy sobre el resultat reduït.</li>
     * </ol>
     *
     * @param questionResponses Llista de respostes originals amb múltiples valors.
     * @return Llista de valors flotants normalitzats.
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Response> questionResponsesN = new ArrayList<>();

        for (Response r : questionResponses) {
            // Reducció de la resposta (d’un conjunt a un valor mitjà)
            ArrayList<String> crN = reduce(r.getAnswer());

            // Construir nova resposta amb el valor reduït
            Response rN = new Response(r.getUser(), r.getQuestion(), crN);
            questionResponsesN.add(rN);
        }

        // Després de reduir, utilitzar la normalització lineal N
        NormalizeStrategy next = StrategyFactory.create(QuestionType.N);
        return next.normalize(questionResponsesN);
    }

    /**
     * Redueix un conjunt de valors numèrics representats com Strings
     * a un sol valor calculant-ne la mitjana aritmètica.
     *
     * @param values Llista de valors en format String.
     * @return Llista amb un sol element: la mitjana dels valors.
     */
    private ArrayList<String> reduce(ArrayList<String> values) {
        float total = 0f;
        int count = 0;

        for (String s : values) {
            total += Float.parseFloat(s);
            count++;
        }

        ArrayList<String> result = new ArrayList<>();
        result.add(Float.toString(total / count));

        return result;
    }
}
