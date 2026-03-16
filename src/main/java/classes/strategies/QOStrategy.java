package classes.strategies;

import java.util.ArrayList;
import classes.Response;

/**
 * Estratègia QO (Quantitativa Ordinal simple).
 *
 * <p>Aquesta estratègia tracta respostes numèriques simples però que formen
 * part d'una escala ordinal amb mínim i màxim definits.
 *
 * <p>La normalització situa cada valor dins l'interval [0,1] utilitzant:
 *
 * <pre>
 * dMin = (f - min) / (max - min)
 * dMax = (max - f) / (max - min)
 * valor = dMin / (dMin + dMax)
 * </pre>
 *
 * <p>Això assegura que:
 * <ul>
 *     <li>min → 0</li>
 *     <li>max → 1</li>
 *     <li>valors centrals → entre 0 i 1 segons la seva distància proporcional</li>
 *     <li>min == max → totes les respostes són 0.5 (cas degenerate)</li>
 * </ul>
 */
public class QOStrategy implements NormalizeStrategy {

    /**
     * Normalitza totes les respostes d'una pregunta quantitativa ordinal.
     *
     * @param questionResponses Llista de respostes dels usuaris. Cada Response
     *                          conté exactament un string numèric.
     * @return Llista de valors normalitzats dins de [0, 1].
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Float> normalizedValues = new ArrayList<>();

        if (questionResponses == null || questionResponses.isEmpty())
            return normalizedValues;

        // Obtenir min i max des de la pregunta (a través de Response)
        Float min = questionResponses.get(0).getQuestionMin();
        Float max = questionResponses.get(0).getQuestionMax();

        // Si no n'hi ha, valors per defecte
        if (min == null) min = 0f;
        if (max == null) max = 1f;

        // Cas degenerate: min == max
        if (max - min == 0f) {
            for (int i = 0; i < questionResponses.size(); i++)
                normalizedValues.add(0.5f);
            return normalizedValues;
        }

        // Normalització individual
        for (Response r : questionResponses) {

            float f = Float.parseFloat(r.getAnswer().get(0));

            float dMin = (f - min) / (max - min);
            float dMax = (max - f) / (max - min);

            float val = 0.5f;

            if (dMin + dMax != 0f)
                val = dMin / (dMin + dMax);

            normalizedValues.add(val);
        }

        return normalizedValues;
    }
}
