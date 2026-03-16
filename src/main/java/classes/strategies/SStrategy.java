package classes.strategies;

import java.util.ArrayList;
import classes.Response;

/**
 * Estratègia S (String simple).
 *
 * <p>
 * Les respostes són cadenes individuals (1 string per Response) i es vol mesurar
 * la similitud textual entre elles utilitzant distància de Levenshtein.
 * </p>
 *
 * <p>
 * Procediment de normalització:
 *
 * <ol>
 *     <li>Obtenir la resposta mínima i màxima segons ordre lexicogràfic.</li>
 *     <li>Calcular dMin = dist( respostaActual , min )</li>
 *     <li>Calcular dMax = dist( respostaActual , max )</li>
 *     <li>Normalitzar amb la fórmula:
 *         <pre>valor = dMin / (dMin + dMax)</pre>
 *     </li>
 *     <li>Si dMin + dMax = 0 → resposta única → valor = 0.5</li>
 * </ol>
 *
 * <p>La distància utilitzada és Levenshtein normalitzat a [0,1].</p>
 */
public class SStrategy implements NormalizeStrategy {

    /**
     * Normalitza una llista de respostes S (string simple).
     *
     * @param questionResponses Respostes dels usuaris (1 string per Response).
     * @return Llista de valors normalitzats dins [0,1].
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Float> normalizedValues = new ArrayList<>();

        if (questionResponses == null || questionResponses.isEmpty())
            return normalizedValues;

        // 1. Trobar min i max alfabèticament
        MinMaxStrings minMax = getMinMaxStrings(questionResponses);

        // 2. Normalitzar cadascuna
        for (Response r : questionResponses) {

            String curr = r.getAnswer().get(0);

            float dMin = levDistance(curr, minMax.min);
            float dMax = levDistance(curr, minMax.max);

            float val = 0.5f; // per defecte si min == max

            if (dMin + dMax != 0)
                val = dMin / (dMin + dMax);

            normalizedValues.add(val);
        }

        return normalizedValues;
    }

    /**
     * Retorna la cadena mínima i màxima segons ordre lexicogràfic.
     *
     * @param responses Llista de respostes (cada Response conté 1 string).
     * @return Objecte MinMaxStrings amb min i max.
     */
    private MinMaxStrings getMinMaxStrings(ArrayList<Response> responses) {

        String minStr = responses.get(0).getAnswer().get(0);
        String maxStr = responses.get(0).getAnswer().get(0);

        for (Response r : responses) {

            String curr = r.getAnswer().get(0);

            if (curr.compareTo(minStr) < 0)
                minStr = curr;

            if (curr.compareTo(maxStr) > 0)
                maxStr = curr;
        }

        return new MinMaxStrings(minStr, maxStr);
    }

    /**
     * Contenidor per la mínima i màxima resposta.
     */
    private static class MinMaxStrings {
        public final String min;
        public final String max;

        public MinMaxStrings(String min, String max) {
            this.min = min;
            this.max = max;
        }
    }

    /**
     * Distància de Levenshtein normalitzada entre dues cadenes.
     *
     * @param a primera cadena
     * @param b segona cadena
     * @return distància ∈ [0,1], on 0 = iguals i 1 = completament diferents
     */
    private float levDistance(String a, String b) {

        int n = a.length();
        int m = b.length();

        // Casos especials: cadena buida
        if (n * m == 0)
            return (n + m > 0) ? 1.0f : 0.0f;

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
                        prev + (a.charAt(i - 1) != b.charAt(j - 1) ? 1 : 0)
                );

                prev = temp;
            }
        }

        return (float) dp[m] / Math.max(n, m);
    }
}
