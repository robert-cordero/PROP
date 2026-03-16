package classes.strategies;

import java.util.ArrayList;

import classes.Response;
import classes.types.QuestionType;
import classes.StrategyFactory;

/**
 * Estratègia CNS — Conjunt Numèric Simples.
 *
 * <p>
 * La pregunta admet diverses respostes numèriques (p.ex. {3, 5, 4}),
 * que s'han de reduir a un únic valor abans de normalitzar.
 * </p>
 *
 * <p>
 * El procés és:
 * <ol>
 *     <li>Reduir cada resposta múltiple a un únic valor (mitjana).</li>
 *     <li>Crear un nou Response amb només aquest valor.</li>
 *     <li>Delegar la normalització final a NStrategy (quantitativa simple).</li>
 * </ol>
 * </p>
 */
public class CNSStrategy implements NormalizeStrategy {

    /**
     * Normalitza respostes de tipus CNS reduint-les i delegant la normalització
     * final a l'estratègia numèrica simple (NStrategy).
     *
     * @param questionResponses llista de respostes originals (multivalor)
     * @return valors normalitzats entre [0,1]
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Response> reducedResponses = new ArrayList<>();

        // Per cada resposta (p.ex. ["3","5","4"]) → reduïm a un únic valor (mitjana)
        for (Response r : questionResponses) {
            ArrayList<String> reduced = reduce(r.getAnswer());  // retorna ["4.0"]
            Response rReduced = new Response(r.getUser(), r.getQuestion(), reduced);
            reducedResponses.add(rReduced);
        }

        // Cridem NStrategy per normalitzar els valors reduïts
        NormalizeStrategy next = StrategyFactory.create(QuestionType.N);
        return next.normalize(reducedResponses);
    }

    /**
     * Redueix un conjunt de valors numèrics a un únic valor.
     *
     * <p>
     * Atenent a la definició de CNS, el mètode correcte és la mitjana
     * (NO la suma). S'ha corregit.
     * </p>
     *
     * @param values llista de Strings numèrics (p.ex. ["3","5","4"])
     * @return llista de mida 1 amb la mitjana (p.ex. ["4.0"])
     */
    private ArrayList<String> reduce(ArrayList<String> values) {
        float total = 0f;
        int count = 0;

        for (String s : values) {
            total += Float.parseFloat(s);
            count++;
        }

        float avg = (count == 0 ? 0f : total / count);

        ArrayList<String> result = new ArrayList<>();
        result.add(Float.toString(avg));
        return result;
    }
}
