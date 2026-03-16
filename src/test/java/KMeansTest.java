
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

import classes.KMeans;

/**
 * Tests unitaris per a la classe KMeans.
 * Adaptats per a la implementació REAL del projecte.
 */
public class KMeansTest {

    private ArrayList<ArrayList<Float>> data;
    private ArrayList<Float> weights;

    @Before
    public void setup() {

        // Dades deterministes i normalitzades (rang [0,1])
        data = new ArrayList<>();

        data.add(new ArrayList<>(Arrays.asList(0.1f, 0.2f, 0.3f)));
        data.add(new ArrayList<>(Arrays.asList(0.9f, 0.8f, 0.7f)));
        data.add(new ArrayList<>(Arrays.asList(0.15f, 0.25f, 0.35f)));
        data.add(new ArrayList<>(Arrays.asList(0.85f, 0.75f, 0.65f)));

        // Pesos uniformes
        weights = new ArrayList<>(Arrays.asList(1f, 1f, 1f));
    }

    /**
     * Comprova que initializeCentroids crea k centroides.
     */
    @Test
    public void testInitializeCentroidsCount() {
        int k = 3;
        KMeans km = new KMeans(data, weights, k);

        km.execute();

        assertEquals("El nombre de centroides ha de ser igual a k",
                k, km.getCentroids().size());
    }

    /**
     * Comprova que cada centroide té la mateixa dimensionalitat que les dades.
     */
    @Test
    public void testInitializeCentroidsDimensionality() {

        int k = 2;
        KMeans km = new KMeans(data, weights, k);

        km.execute();

        for (ArrayList<Float> centroid : km.getCentroids()) {
            assertEquals("Cada centroide ha de tenir 3 dimensions",
                    3, centroid.size());
        }
    }

    /**
     * Comprova que els valors inicials dels centroides són dins [0,1],
     * tal com fa Clustering.recalculatedCentroids() i randomFill.
     */
    @Test
    public void testInitializedValuesInRange() {

        int k = 2;
        KMeans km = new KMeans(data, weights, k);

        km.execute();

        for (ArrayList<Float> centroid : km.getCentroids()) {
            for (float v : centroid) {
                assertTrue("Els valors del centroide han d'estar en [0,1]",
                        v >= 0f && v <= 1f);
            }
        }
    }

    /**
     * Comprova que execute() funciona sense llençar excepcions.
     */
    @Test
    public void testExecuteDoesNotThrow() {
        int k = 2;
        KMeans km = new KMeans(data, weights, k);

        try {
            km.execute();
        } catch (Exception e) {
            e.printStackTrace();
            fail("execute() no hauria de llençar excepcions");
        }
    }

    /**
     * Comprova que després de run(), existeixen clústers no buits.
     */
    @Test
    public void testClustersNotEmptyAfterExecute() {
        int k = 2;
        KMeans km = new KMeans(data, weights, k);

        km.execute();

        var clusters = km.getClusters();

        boolean algunNoBuit = clusters.values().stream()
                .anyMatch(list -> !list.isEmpty());

        assertTrue(
                "Després d'executar KMeans, almenys un clúster ha de tenir elements",
                algunNoBuit
        );
    }
}
