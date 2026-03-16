package classes;

import java.util.ArrayList;
import java.util.Random;

/**
 * Implementació de l'algorisme K-Means++ per a la inicialització intel·ligent
 * dels centroides en un procés de clustering.
 *
 * <p>K-Means++ selecciona els centroides inicials de manera probabilística,
 * prioritzant punts que estan lluny dels ja seleccionats. Això millora la
 * qualitat i la convergència respecte al K-Means tradicional.</p>
 */
public class KMeansPP extends Clustering {

    /**
     * Constructor del model KMeans++.
     *
     * @param data Matriu de dades normalitzades (files = persones, columnes = preguntes).
     * @param weights Vector de pesos d'importància de cada pregunta.
     * @param k Nombre de clústers.
     */
    public KMeansPP(ArrayList<ArrayList<Float>> data, ArrayList<Float> weights, int k) {
        super(data, weights, k);
    }

    /**
     * Inicialitza els centroides utilitzant l'estratègia K-Means++:
     *
     * <ol>
     *   <li>Selecciona un primer centre aleatoriament entre els punts de dades.</li>
     *   <li>Per a cada nou centre:
     *       <ul>
     *         <li>Calcula la distància mínima al quadrat a qualsevol centre existent.</li>
     *         <li>Assigna probabilitats proporcionalment a aquestes distàncies.</li>
     *         <li>Selecciona el nou centre en base a aquesta distribució.</li>
     *       </ul>
     *   </li>
     * </ol>
     *
     * <p>Aquesta inicialització tendeix a generar centroides més separats
     * i millorar la qualitat del clustering.</p>
     */
    @Override
    protected void initializeCentroids() {
        Random rand = new Random();

        // Assegurem centroids buits
        centroids.clear();

        // 1. Primer centroide: un punt aleatori
        int firstCentroidIndex = rand.nextInt(numPeople);
        centroids.add(new ArrayList<>(data.get(firstCentroidIndex)));

        // 2. Seleccionar la resta de centroides
        for (int c = 1; c < k; c++) {

            ArrayList<Double> distances = new ArrayList<>();
            double totalDistanceSq = 0.0;

            // Distància mínima al quadrat per cada punt
            for (int i = 0; i < numPeople; i++) {
                double minDist = Double.MAX_VALUE;

                // Distància al centre més proper
                for (ArrayList<Float> centroid : centroids) {
                    double dist = squaredDistance(data.get(i), centroid);
                    if (dist < minDist) {
                        minDist = dist;
                    }
                }

                distances.add(minDist);
                totalDistanceSq += minDist;
            }

            // Selecció probabilística del següent centroide
            double randomValue = rand.nextDouble() * totalDistanceSq;
            double cumulative = 0.0;
            int selectedIndex = -1;

            for (int i = 0; i < numPeople; i++) {
                cumulative += distances.get(i);
                if (cumulative >= randomValue) {
                    selectedIndex = i;
                    break;
                }
            }

            // Cas extrem: si no s'ha seleccionat cap punt
            if (selectedIndex == -1) {
                selectedIndex = rand.nextInt(numPeople);
            }

            centroids.add(new ArrayList<>(data.get(selectedIndex)));
        }
    }

    /**
     * Calcula la distància euclidiana al quadrat entre dos punts.
     *
     * @param point1 Primer vector de valors.
     * @param point2 Segon vector de valors.
     * @return La distància al quadrat (sense arrel quadrada).
     */
    private double squaredDistance(ArrayList<Float> point1, ArrayList<Float> point2) {
        double sum = 0.0;
        double totalWeight = 0.0;

        for (int i = 0; i < point1.size(); i++) {
            float weight = weights.get(i);
            double diff = point1.get(i) - point2.get(i);
            sum += weight * diff * diff;
            totalWeight += weight;
        }

        return (totalWeight > 0) ? sum / totalWeight : sum;
    }
}
