package classes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Classe abstracta que implementa el patró Template Method per a algoritmes de clustering.
 *
 * <p>Defineix l'esquelet general del procés:
 * <ol>
 *   <li>Inicialització de centroides ({@link #initializeCentroids()}) – varia segons l'algoritme.</li>
 *   <li>Assignació iterativa de punts a clústers.</li>
 *   <li>Recalcul dels centroides.</li>
 *   <li>Càlcul de qualitat fins a convergència.</li>
 * </ol>
 *
 * <p>Aquesta classe conté tota la lògica comuna de clustering,
 * mentre que subclasses com {@link KMeans} i {@link KMeansPP}
 * només implementen la inicialització.</p>
 */
public abstract class Clustering {

    /** Matriu de dades (files = persones, columnes = preguntes normalitzades). */
    protected ArrayList<ArrayList<Float>> data;

    /** Pes de cada dimensió per al càlcul de distàncies. */
    protected ArrayList<Float> weights;

    /** Nombre de clústers. */
    protected int k;

    /** Nombre de persones (files del dataset). */
    protected int numPeople;

    /** Nombre de preguntes (dimensions). */
    protected int numQuestions;

    /** Qualitat del clustering mesurada amb silhouette. */
    protected float quality;

    /** Llista de centroides (cada centroide és un vector de Floats). */
    protected ArrayList<ArrayList<Float>> centroids;

    /** Assignació final: clúster → llista d'índexs de persones. */
    protected Map<Integer, ArrayList<Integer>> clusters;

    /** Iteracions màximes per evitar bucles infinits. */
    protected static final int MAX_ITERATIONS = 1000;

    /**
     * Constructor: inicialitza l’estat base del model.
     *
     * @param data     Matriu de dades normalitzades.
     * @param weights  Vector de pesos d’importància per dimensió.
     * @param k        Nombre de clústers.
     */
    public Clustering(ArrayList<ArrayList<Float>> data, ArrayList<Float> weights, int k) {
        this.data = data;
        this.weights = weights;
        this.k = k;

        this.numPeople = data.size();
        this.numQuestions = data.get(0).size();

        this.quality = -Float.MAX_VALUE;
        this.centroids = new ArrayList<>();
        this.clusters = new HashMap<>();
    }

    // ==========================================================
    //               TEMPLATE METHOD PRINCIPAL
    // ==========================================================

    /**
     * Executa el procés complet de clustering:
     *
     * <ul>
     *   <li>Inicialitzar centroides (definit per la subclasse).</li>
     *   <li>Iterar assignació + recalcul + qualitat.</li>
     * </ul>
     *
     * <p>Aquest mètode és final per evitar que subclasses trenquin el flux.</p>
     */
    public final void execute() {
        initializeCentroids();
        run();
    }

    /**
     * Bucle principal del clustering:
     * <ol>
     *   <li>Buidar i reassignar els clústers.</li>
     *   <li>Recalcular centroides.</li>
     *   <li>Mesurar la qualitat (silhouette score).</li>
     * </ol>
     *
     * <p>Finalitza quan la qualitat deixa d’augmentar.</p>
     */
    protected void run() {
        float prevQuality = -Float.MAX_VALUE;

        for (int i = 0; i < MAX_ITERATIONS; ++i) {

            // 1. Reinicialitzar contenidors
            clusters.clear();
            for (int c = 0; c < k; ++c) clusters.put(c, new ArrayList<>());

            // 2. Assignació
            assignClusters();

            // 3. Recalcular centroides
            recalculateCentroids();

            // 4. Calcular qualitat
            quality = calculateQuality();

            // 5. Comprovació de convergència
            if (Math.abs(quality - prevQuality) < 1e-6) break;

            prevQuality = quality;
        }
    }

    // ==========================================================
    //                  ASSIGNACIÓ DE PUNTS
    // ==========================================================

    /**
     * Assigna cada punt al centroide més proper.
     */
    protected void assignClusters() {
        for (int p = 0; p < numPeople; ++p) {

            float dMin = Float.MAX_VALUE;
            int cMin = 0;

            for (int c = 0; c < k; ++c) {
                float dist = distance(data.get(p), centroids.get(c));
                if (dist < dMin) {
                    dMin = dist;
                    cMin = c;
                }
            }

            clusters.get(cMin).add(p);
        }
    }

    // ==========================================================
    //                  RECALCUL DE CENTROIDES
    // ==========================================================

    /**
     * Recalcula els centroides com la mitjana dels punts del clúster.
     * Si un clúster queda buit, es reinicialitza aleatòriament.
     */
    protected void recalculateCentroids() {
        if (centroids.size() != k)
            throw new IllegalStateException(
                "Nombre incorrecte de centroides: esperat " + k + " però hi ha " + centroids.size()
            );

        for (int c = 0; c < k; ++c) {

            ArrayList<Integer> clusterPoints = clusters.get(c);
            if (clusterPoints == null)
                throw new IllegalStateException("Clúster " + c + " no inicialitzat correctament.");

            int size = clusterPoints.size();

            if (size == 0) {
                // Clúster buit → estratègia fallback
                int farthestPoint = findFarthestPointFromCentroids();
                if (farthestPoint < 0)
                    throw new IllegalStateException("No s'ha pogut trobar cap punt llunyà.");
                centroids.set(c, new ArrayList<>(data.get(farthestPoint)));
                continue;
            }

            // Validació del centroide
            if (centroids.get(c).size() != numQuestions)
                throw new IllegalStateException("Centroide " + c + " amb mida incorrecta.");

            // Reinicialitzar valors
            for (int q = 0; q < numQuestions; ++q)
                centroids.get(c).set(q, 0.0f);

            // Suma de punts
            for (int pointIdx : clusterPoints) {
                if (pointIdx < 0 || pointIdx >= numPeople)
                    throw new IllegalStateException("Índex de punt invàlid al clúster.");
                for (int q = 0; q < numQuestions; ++q) {
                    float current = centroids.get(c).get(q);
                    centroids.get(c).set(q, current + data.get(pointIdx).get(q));
                }
            }

            // Mitjana
            for (int q = 0; q < numQuestions; ++q)
                centroids.get(c).set(q, centroids.get(c).get(q) / size);
        }
    }

    private int findFarthestPointFromCentroids() {
        int farthestIndex = 0;
        float maxMinDistance = -1f;

        for (int i = 0; i < numPeople; ++i) {
            float minDistance = Float.MAX_VALUE;
            
            // Trobar la distància mínima als centroides
            for (ArrayList<Float> centroid : centroids) {
                float dist = distance(data.get(i), centroid);
                if (dist < minDistance) {
                    minDistance = dist;
                }
            }
            
            // Actualitzar el punt més llunyà
            if (minDistance > maxMinDistance) {
                maxMinDistance = minDistance;
                farthestIndex = i;
            }
        }

        return farthestIndex;
    }



    // ==========================================================
    //                  DISTÀNCIA PONDERADA
    // ==========================================================

    /**
     * Calcula distància Euclidiana ponderada entre dos vectors.
     *
     * @param v Primer vector.
     * @param w Segon vector.
     * @return Distància ponderada, o -1 si hi ha error.
     */
    protected float distance(ArrayList<Float> v, ArrayList<Float> w) {
        if (v == null || w == null)
            throw new IllegalArgumentException("Els vectors de distància no poden ser nuls.");

        if (v.size() != w.size())
            throw new IllegalArgumentException(
                "Dimensions inconsistents: " + v.size() + " vs " + w.size()
            );

        if (v.size() != weights.size())
            throw new IllegalStateException(
                "El vector de pesos no coincideix amb les dimensions."
            );

        float totalDistance = 0f;
        float totalWeight = 0f;

        for (int q = 0; q < v.size(); ++q) {

            float weight = weights.get(q);
            if (weight <= 0)
                throw new IllegalArgumentException("Els pesos han de ser positius. Error a la dimensió " + q);

            float diff = v.get(q) - w.get(q);
            totalDistance += weight * diff * diff;
            totalWeight += weight;
        }

        return (float) Math.sqrt(totalDistance / totalWeight);
    }


    // ==========================================================
    //                  SILHOUETTE SCORE
    // ==========================================================

    /**
     * Calcula el silhouette score global del clustering.
     *
     * @return Valor de qualitat entre [-1, 1].
     */
    protected float calculateQuality() {

        if (clusters.isEmpty() || clusters.size() < 2) {
            this.quality = 0f;
            return 0f;
        }

        float totalSilhouette = 0f;
        int validPoints = 0;

        for (int c = 0; c < k; ++c) {

            ArrayList<Integer> points = clusters.get(c);
            int size = points.size();

            if (size == 0) continue;

            for (int i = 0; i < size; ++i) {

                int pointIdx = points.get(i);

                // ---------------- a(i): distància intra-clúster
                float a_i = 0f;
                for (int j = 0; j < size; ++j) {
                    if (i != j)
                        a_i += distance(data.get(pointIdx), data.get(points.get(j)));
                }
                a_i = (size > 1) ? a_i / (size - 1) : 0f;

                // ---------------- b(i): distància al clúster més proper
                float b_i = Float.MAX_VALUE;

                for (int other = 0; other < k; ++other) {
                    if (other == c) continue;

                    ArrayList<Integer> otherCluster = clusters.get(other);
                    if (otherCluster.isEmpty()) continue;

                    float sumOther = 0f;
                    for (int op : otherCluster) {
                        sumOther += distance(data.get(pointIdx), data.get(op));
                    }
                    float avgDist = sumOther / otherCluster.size();

                    b_i = Math.min(b_i, avgDist);
                }

                // ---------------- silhouette del punt
                float s_i;

                if (a_i == 0 && b_i == 0) s_i = 0f;             // Cas especial
                else if (b_i == Float.MAX_VALUE) s_i = 0f;      // Només 1 clúster
                else s_i = (b_i - a_i) / Math.max(a_i, b_i);

                totalSilhouette += s_i;
                validPoints++;
            }
        }

        this.quality = (validPoints > 0) ? totalSilhouette / validPoints : 0f;
        return this.quality;
    }

    // ==========================================================
    //                  GETTERS
    // ==========================================================

    public Map<Integer, ArrayList<Integer>> getClusters() {
        return clusters;
    }

    public ArrayList<ArrayList<Float>> getCentroids() {
        return centroids;
    }

    public float getQuality() {
        return quality;
    }

    /**
     * Genera un vector aleatori de Floats dins de [0,1].
     */
    public static ArrayList<Float> randomFloatArray(int size) {
        ArrayList<Float> list = new ArrayList<>(size);
        Random rand = new Random();
        for (int i = 0; i < size; i++) list.add(rand.nextFloat());
        return list;
    }

    /**
     * Mètode que les subclasses han d'implementar per definir
     * com s’inicialitzen els centroides.
     */
    protected abstract void initializeCentroids();
}
