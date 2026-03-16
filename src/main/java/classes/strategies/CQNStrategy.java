package classes.strategies;

import java.util.ArrayList;
import java.util.HashMap;

import classes.Response;

/**
 * Estratègia CQN (Conjunt Qualitatiu Nominal).
 *
 * <p>Aquesta estratègia treballa amb respostes formades per conjunts de cadenes.
 * No existeix un ordre inherent, així que la normalització es basa en distàncies
 * entre conjunts mitjançant una mesura similar a Jaccard.</p>
 *
 * <p>El procés és:</p>
 * <ol>
 *   <li>Localitzar la resposta mínima i màxima segons ordre lexicogràfic.</li>
 *   <li>Per cada resposta, calcular distància a min i max.</li>
 *   <li>Normalitzar amb: dMin / (dMin + dMax).</li>
 * </ol>
 */
public class CQNStrategy implements NormalizeStrategy {

    /**
     * Normalitza totes les respostes d'una pregunta qualitativa nominal.
     *
     * @param questionResponses Respostes originals dels usuaris.
     * @return Llista de valors flotants normalitzats entre 0 i 1.
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Float> normalizedValues = new ArrayList<>();

        if (questionResponses.isEmpty()) return normalizedValues;

        // 1. Obtenir min i max segons ordre lexicogràfic
        MinMaxResponses minMax = getMinMaxResponses(questionResponses);

        // 2. Normalitzar cada resposta
        for (Response r : questionResponses) {
            ArrayList<String> current = r.getAnswer();

            float dMin = distance(current, minMax.min);
            float dMax = distance(current, minMax.max);

            float val;
            if (dMin + dMax == 0) {
                val = 0.5f; // casos idèntics → punt mig
            } else {
                val = dMin / (dMin + dMax);
            }

            normalizedValues.add(val);
        }

        return normalizedValues;
    }

    /**
     * Selecciona la resposta mínima i màxima segons ordre lexicogràfic.
     *
     * @param responses Respostes dels usuaris.
     * @return Objecte que conté min i max.
     */
    private MinMaxResponses getMinMaxResponses(ArrayList<Response> responses) {

        ArrayList<String> minResp = responses.get(0).getAnswer();
        ArrayList<String> maxResp = responses.get(0).getAnswer();

        for (Response r : responses) {
            ArrayList<String> current = r.getAnswer();

            if (compareStrings(current, minResp) < 0)
                minResp = current;

            if (compareStrings(current, maxResp) > 0)
                maxResp = current;
        }

        return new MinMaxResponses(minResp, maxResp);
    }

    /**
     * Compara lexicogràficament dues llistes de strings.
     *
     * <p>Es compara element a element;
     * si un és prefix de l’altre, guanya el més curt.</p>
     */
    private int compareStrings(ArrayList<String> a, ArrayList<String> b) {
        int size = Math.min(a.size(), b.size());

        for (int i = 0; i < size; i++) {
            int cmp = a.get(i).compareTo(b.get(i));
            if (cmp != 0) return cmp;
        }

        return Integer.compare(a.size(), b.size());
    }

    /**
     * Calcula la distància entre dos conjunts de paraules
     * basada en la fórmula:
     *
     *     dist = 1 - |A ∩ B| / |A ∪ B|
     *
     * @return distància entre 0 i 1.
     */
    private float distance(ArrayList<String> a, ArrayList<String> b) {

        int inter = intersectionSize(a, b);
        int uni = a.size() + b.size() - inter;

        return (uni == 0) ? 0.0f : 1.0f - ((float) inter / (float) uni);
    }

    /**
     * Calcula la mida de la intersecció entre dos multiconjunts.
     */
    private int intersectionSize(ArrayList<String> A, ArrayList<String> B) {

        HashMap<String, Integer> countA = new HashMap<>();

        for (String s : A)
            countA.put(s, countA.getOrDefault(s, 0) + 1);

        int common = 0;
        for (String s : B) {
            if (countA.containsKey(s) && countA.get(s) > 0) {
                common++;
                countA.put(s, countA.get(s) - 1);
            }
        }

        return common;
    }

    /**
     * Contenidor auxiliar per min i max segons ordre lexicogràfic.
     */
    private static class MinMaxResponses {
        public final ArrayList<String> min;
        public final ArrayList<String> max;

        public MinMaxResponses(ArrayList<String> min, ArrayList<String> max) {
            this.min = min;
            this.max = max;
        }
    }
}
