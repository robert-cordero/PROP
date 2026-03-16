package classes.strategies;

import java.util.ArrayList;

import classes.Response;

/**
 * Estratègia QN (Qualitativa Nominal simple).
 *
 * <p>
 * Les respostes són cadenes individuals (string) sense cap
 * tipus d’ordre ni relació semàntica. L’única informació
 * existent és si dues respostes són iguals o diferents.
 * </p>
 *
 * <p>
 * La normalització assigna un valor dins [0,1] basant-se en:
 *
 * <pre>
 * dMin = distance(resp, min)
 * dMax = distance(resp, max)
 * valor = dMin / (dMin + dMax)
 *
 * distance(a, b) = 0 si a=b, 1 si a≠b
 * </pre>
 * </p>
 */
public class QNStrategy implements NormalizeStrategy {

    /**
     * Normalitza totes les respostes nominal simples.
     *
     * @param questionResponses respostes dels usuaris (cadascuna conté 1 string)
     * @return valors normalitzats dins [0,1]
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Float> normalizedValues = new ArrayList<>();

        if (questionResponses == null || questionResponses.isEmpty())
            return normalizedValues;

        // 1. Obtenir resposta mínima i màxima lexicogràficament
        MinMaxStrings minMax = getMinMaxStrings(questionResponses);

        // 2. Normalitzar cada string
        for (Response r : questionResponses) {

            String curr = r.getAnswer().get(0);

            float dMin = distance(curr, minMax.min);
            float dMax = distance(curr, minMax.max);

            float val = 0.5f;  // valor per defecte per si dMin+dMax == 0

            if (dMin + dMax != 0)
                val = dMin / (dMin + dMax);

            normalizedValues.add(val);
        }

        return normalizedValues;
    }

    /**
     * Determina la resposta mínima i màxima segons ordre alfabètic.
     *
     * <p>
     * Totes les respostes són una llista de mida 1, així que
     * només es compara el primer i únic element.
     * </p>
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
     * Classe contenidor per retornar min i max.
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
     * Distància nominal entre dues cadenes.
     *
     * <p>
     * Només hi ha dues possibilitats:
     * </p>
     * <ul>
     *     <li>0 → si les dues cadenes són iguals</li>
     *     <li>1 → si són diferents</li>
     * </ul>
     *
     * <p>
     * Això reflecteix perfectament el comportament d'una variable
     * qualitat NOMINAL sense ordre ni relació.
     * </p>
     */
    private float distance(String a, String b) {
        return a.equals(b) ? 0.0f : 1.0f;
    }
}
