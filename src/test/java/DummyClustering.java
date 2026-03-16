
import java.util.ArrayList;
import classes.Clustering;

public class DummyClustering extends Clustering {

    public DummyClustering(ArrayList<ArrayList<Float>> data,
                           ArrayList<Float> weights,
                           int k) {
        super(data, weights, k);
    }

    @Override
    protected void initializeCentroids() {
        centroids.clear();

        // Centroides fixos: (0.5, 0.5)
        for (int i = 0; i < k; i++) {
            ArrayList<Float> c = new ArrayList<>();
            for (int j = 0; j < numQuestions; j++) {
                c.add(0.5f);
            }
            centroids.add(c);
        }

        // Clusters inicials buits
        clusters.clear();
        for (int i = 0; i < k; i++) clusters.put(i, new ArrayList<>());
    }

    // --- AÑADE ESTO ---
    /**
     * Mètode 'wrapper' públic per poder provar el càlcul de
     * distància (que és 'protected') des del test JUnit.
     */
    public float testDistance(ArrayList<Float> v, ArrayList<Float> w) {
        // Com que DummyClustering HERETA de Clustering,
        // té permís per cridar a 'distance'.
        return super.distance(v, w);
    }

    /**
     * Wrapper públic per provar 'calculateQuality' (que és protected)
     */
    public float testCalculateQuality() {
        // Cridem al mètode 'protected' de la superclasse
        return super.calculateQuality();
    }

    /**
     * Wrapper públic per provar 'assignClusters' (que és protected)
     */
    public void testAssignClusters() {
        // Cridem al mètode 'protected' de la superclasse
        super.assignClusters();
    }

    /**
     * Wrapper públic per provar 'recalculateCentroids' (que és protected)
     */
    public void testRecalculateCentroids() {
        // Cridem al mètode 'protected' de la superclasse
        super.recalculateCentroids();
    }
}
