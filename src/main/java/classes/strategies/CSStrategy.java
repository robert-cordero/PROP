package classes.strategies;

import java.util.ArrayList;
import java.util.HashMap;

import classes.Response;

/**
 * Estratègia CS (Conjunt de Strings) per preguntes qualitatives sense ordre.
 *
 * <p>
 * Les respostes són conjunts de paraules. La normalització es fa comparant
 * cada resposta amb la mínima i màxima segons ordre lexicogràfic.
 * </p>
 *
 * <p>
 * Procés:
 * <ol>
 *     <li>Trobar resposta mínima i màxima segons ordre lexicogràfic.</li>
 *     <li>Per cada resposta, calcular distància a min i max amb similitud de Levenshtein.</li>
 *     <li>Normalitzar amb: dMin / (dMin + dMax)</li>
 * </ol>
 * </p>
 */
public class CSStrategy implements NormalizeStrategy {

    /**
     * Normalitza totes les respostes d'una pregunta CS (conjunt de strings).
     *
     * @param questionResponses respostes dels usuaris
     * @return valors normalitzats entre 0 i 1
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Float> normalizedValues = new ArrayList<>();

        if (questionResponses == null || questionResponses.isEmpty())
            return normalizedValues;

        // 1. Calcular resposta mínima i màxima
        MinMaxResponses minMax = getMinMaxResponses(questionResponses);

        // 2. Normalitzar cada resposta
        for (Response r : questionResponses) {

            ArrayList<String> current = r.getAnswer();

            float dMin = distance(current, minMax.min);
            float dMax = distance(current, minMax.max);

            float val = 0.5f;   // per defecte si min == max

            if (dMin + dMax != 0)
                val = dMin / (dMin + dMax);

            normalizedValues.add(val);
        }

        return normalizedValues;
    }

    /**
     * Obté la resposta mínima i màxima segons ordre lexicogràfic.
     *
     * @param responses llista de respostes
     * @return contenidor amb min i max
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
     * @param a primera llista
     * @param b segona llista
     * @return <0 si a<b, >0 si a>b, 0 si iguals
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
     * Calcula la distància entre dos conjunts de strings utilitzant
     * Levenshtein normalitzat com a mesura de similitud.
     *
     * <p>
     * Distància final = 1.0 - (similitud mitjana simètrica)
     * </p>
     *
     * @param a conjunt 'a'
     * @param b conjunt 'b'
     * @return distància ∈ [0,1]
     */
    private float distance(ArrayList<String> a, ArrayList<String> b) {

        if (a.isEmpty() && b.isEmpty()) return 0f;
        if (a.isEmpty() || b.isEmpty()) return 1f;

        float totalSim = 0f;

        // Similaritat A → B
        for (String s1 : a) {
            float best = 0f;
            for (String s2 : b) {
                best = Math.max(best, 1f - levenshtein(s1, s2));
            }
            totalSim += best;
        }

        // Similaritat B → A
        for (String s2 : b) {
            float best = 0f;
            for (String s1 : a) {
                best = Math.max(best, 1f - levenshtein(s1, s2));
            }
            totalSim += best;
        }

        float similarity = totalSim / (a.size() + b.size());
        return 1f - similarity;
    }

    /**
     * Calcula la distància de Levenshtein normalitzada entre dues cadenes.
     *
     * @param a primera cadena
     * @param b segona cadena
     * @return distància normalitzada ∈ [0,1]
     */
    private float levenshtein(String a, String b) {
        int n = a.length();
        int m = b.length();

        if (n * m == 0)
            return (n + m > 0) ? 1f : 0f;

        int[] dp = new int[m + 1];
        for (int j = 0; j <= m; j++)
            dp[j] = j;

        for (int i = 1; i <= n; i++) {
            int prev = dp[0];
            dp[0] = i;

            for (int j = 1; j <= m; j++) {
                int temp = dp[j];

                dp[j] = Math.min(
                    Math.min(dp[j] + 1, dp[j - 1] + 1),
                    prev + ((a.charAt(i - 1) != b.charAt(j - 1)) ? 1 : 0)
                );

                prev = temp;
            }
        }

        return (float) dp[m] / Math.max(n, m);
    }

    /**
     * Contenidor per guardar min i max.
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
