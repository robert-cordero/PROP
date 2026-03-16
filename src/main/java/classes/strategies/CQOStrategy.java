package classes.strategies;

import classes.Response;
import java.util.ArrayList;

/**
 * Estratègia CQO (Conjunt Quantitatiu Ordinal).
 *
 * <p>
 * Aquesta estratègia treballa amb respostes que són conjunts de valors numèrics (floats),
 * en què sí existeix una noció d'ordre i distància. La normalització utilitza una
 * mesura de semblança difusa basada en la distància relativa dins del rang [min, max].
 * </p>
 *
 * <p>
 * Procediment:
 * <ol>
 *   <li>Recuperar min i max de la pregunta des de cada {@link Response}.</li>
 *   <li>Convertir totes les respostes de cadena → float.</li>
 *   <li>Per cada resposta, calcular la distància amb totes les altres.</li>
 *   <li>Normalitzar com: 1 - distància mitjana.</li>
 * </ol>
 * </p>
 */
public class CQOStrategy implements NormalizeStrategy {

    /**
     * Normalitza totes les respostes de la pregunta segons CQO.
     *
     * @param questionResponses llista de respostes dels usuaris
     * @return llista de valors normalitzats entre 0 i 1
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Float> normalizedValues = new ArrayList<>();

        if (questionResponses == null || questionResponses.isEmpty())
            return normalizedValues;

        // 1. Recuperar min i max definits en la pregunta via Response
        Float minVal = questionResponses.get(0).getQuestionMin();
        Float maxVal = questionResponses.get(0).getQuestionMax();

        // Rang per defecte si la pregunta no té min/max
        if (minVal == null) minVal = 0f;
        if (maxVal == null) maxVal = 1f;

        // 2. Convertir totes les respostes a floats
        ArrayList<ArrayList<Float>> floatResponses = new ArrayList<>();

        for (Response r : questionResponses) {
            ArrayList<Float> numeric = new ArrayList<>();
            for (String s : r.getAnswer()) {
                numeric.add(Float.parseFloat(s));
            }
            floatResponses.add(numeric);
        }

        // 3. Calcul de la distància difusa per cada resposta
        for (int i = 0; i < floatResponses.size(); i++) {
            ArrayList<Float> current = floatResponses.get(i);

            float totalDistance = 0f;
            int count = 0;

            for (int j = 0; j < floatResponses.size(); j++) {
                if (i == j) continue;

                float dist = distCQO(current, floatResponses.get(j), minVal, maxVal);

                totalDistance += dist;
                count++;
            }

            float normalized;
            if (count == 0) {
                normalized = 0.5f;  // només una resposta a tota la pregunta
            } else {
                float avg = totalDistance / count;
                normalized = 1f - avg;  // convertim distància en similitud normalitzada
            }

            normalizedValues.add(normalized);
        }

        return normalizedValues;
    }

    /**
     * Calcula la distància CQO entre dos conjunts numèrics.
     *
     * Fórmula:
     * <pre>
     * similarity(n1,n2) = 1 - |n1 - n2| / (max - min)
     * simConjunt = mitjana dels millors emparellaments A→B i B→A
     * dist = 1 - simConjunt
     * </pre>
     *
     * @param a conjunt A
     * @param b conjunt B
     * @param minVal mínim de la pregunta
     * @param maxVal màxim de la pregunta
     * @return distància ∈ [0,1]
     */
    private float distCQO(ArrayList<Float> a, ArrayList<Float> b, float minVal, float maxVal) {

        if (a.isEmpty() && b.isEmpty()) return 0f;
        if (a.isEmpty() || b.isEmpty()) return 1f;

        final float range = maxVal - minVal;
        if (range == 0f) return 0f;

        float totalSim = 0f;

        // A → B
        for (float n1 : a) {
            float best = 0f;
            for (float n2 : b) {
                float sim = 1f - Math.abs(n1 - n2) / range;
                best = Math.max(best, sim);
            }
            totalSim += best;
        }

        // B → A
        for (float n2 : b) {
            float best = 0f;
            for (float n1 : a) {
                float sim = 1f - Math.abs(n1 - n2) / range;
                best = Math.max(best, sim);
            }
            totalSim += best;
        }

        float similarity = totalSim / (a.size() + b.size());
        return 1f - similarity;
    }
}
