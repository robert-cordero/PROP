package classes.strategies;

import java.util.ArrayList;
import classes.Response;

/**
 * Estratègia N (Numèrica simple).
 *
 * <p>Normalitza valors numèrics simples (respostes de mida 1) 
 * dins el rang [0,1] basant-se en la seva distància a min i max.</p>
 *
 * Fórmula:
 * <pre>
 * dMin = |x - min|
 * dMax = |x - max|
 * valorNormalitzat = dMin / (dMin + dMax)
 * </pre>
 *
 * Quan min == max → totes les respostes reben 0.5.
 */
public class NStrategy implements NormalizeStrategy {

    /**
     * Normalitza totes les respostes numèriques d'una pregunta.
     *
     * @param questionResponses respostes dels usuaris, cadascuna amb un únic float dins un String
     * @return valors normalitzats dins de [0,1]
     */
    @Override
    public ArrayList<Float> normalize(ArrayList<Response> questionResponses) {

        ArrayList<Float> normalizedValues = new ArrayList<>();

        if (questionResponses == null || questionResponses.isEmpty())
            return normalizedValues;

        // 1. Convertir a floats i calcular min/max
        FloatStats stats = responsesToFloatsWithMinMax(questionResponses);

        // 2. Normalitzar cada valor segons la distància relativa
        for (float f : stats.values) {
            float dMin = distance(f, stats.min);
            float dMax = distance(f, stats.max);

            float val = 0.5f;  // cas min == max

            if (dMin + dMax != 0) {
                val = dMin / (dMin + dMax);
            }

            normalizedValues.add(val);
        }

        return normalizedValues;
    }

    /**
     * Converteix totes les respostes a floats
     * i calcula el valor mínim i màxim.
     */
    private FloatStats responsesToFloatsWithMinMax(ArrayList<Response> responses) {

        ArrayList<Float> floatValues = new ArrayList<>();

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;

        for (Response r : responses) {

            // Cada Response té EXACTAMENT un valor → responses.get(0)
            float f = Float.parseFloat(r.getAnswer().get(0));

            floatValues.add(f);

            if (f < min) min = f;
            if (f > max) max = f;
        }

        return new FloatStats(floatValues, min, max);
    }

    /**
     * Distància absoluta entre dos valors numèrics.
     */
    private float distance(float a, float b) {
        return Math.abs(a - b);
    }

    /**
     * Contenidor per valors + min + max.
     */
    private static class FloatStats {
        public final ArrayList<Float> values;
        public final float min;
        public final float max;

        public FloatStats(ArrayList<Float> values, float min, float max) {
            this.values = values;
            this.min = min;
            this.max = max;
        }
    }
}
