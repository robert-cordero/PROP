
import static org.junit.Assert.*;

import java.util.ArrayList;

import classes.Clustering;

import org.junit.Before;
import org.junit.Test;

public class ClusteringTest {

    ArrayList<ArrayList<Float>> data;
    ArrayList<Float> weights;

    @Before
    public void setup() {

        // Dataset senzill:
        // Punt A: (0.0, 0.0)
        // Punt B: (1.0, 1.0)
        data = new ArrayList<>();

        ArrayList<Float> p1 = new ArrayList<>();
        p1.add(0.0f); p1.add(0.0f);

        ArrayList<Float> p2 = new ArrayList<>();
        p2.add(1.0f); p2.add(1.0f);

        data.add(p1);
        data.add(p2);

        // Mateix pes a cada dimensió
        weights = new ArrayList<>();
        weights.add(1.0f);
        weights.add(1.0f);
    }

    // -------------------------------------------------------------
    //   1. TEST distance()
    // -------------------------------------------------------------
    @Test
    public void testDistance() {
        DummyClustering dc = new DummyClustering(data, weights, 1);

        float d = dc.testDistance(data.get(0), data.get(1));

        assertEquals(Math.sqrt(2), d, 1e-6);
    }

    // -------------------------------------------------------------
    //   2. TEST initializeCentroids()
    // -------------------------------------------------------------
    @Test
    public void testInitializeCentroids() {

        DummyClustering dc = new DummyClustering(data, weights, 2);
        dc.initializeCentroids();

        assertEquals(2, dc.getCentroids().size());
        assertEquals(2, dc.getCentroids().get(0).size());

        assertEquals(0.5f, dc.getCentroids().get(0).get(0), 1e-6);
        assertEquals(0.5f, dc.getCentroids().get(0).get(1), 1e-6);
    }

    // -------------------------------------------------------------
    //   3. TEST assignClusters()
    // -------------------------------------------------------------
    @Test
    public void testAssignClusters() {
        DummyClustering dc = new DummyClustering(data, weights, 2);

        // 1. PREPARACIÓ:
        // Buidem tot per començar de zero
        dc.getClusters().clear();
        dc.getCentroids().clear();
        
        // Configurem els CENTROIDES (els punts centrals)
        // El centroide 0 serà exactament el punt 0 -> (0,0)
        dc.getCentroids().add(new ArrayList<>(data.get(0))); 
        // El centroide 1 serà exactament el punt 1 -> (1,1)
        dc.getCentroids().add(new ArrayList<>(data.get(1))); 

        // Inicialitzem els contenidors de CLUSTERS (on aniran els punts)
        dc.getClusters().put(0, new ArrayList<>());
        dc.getClusters().put(1, new ArrayList<>());

        // 2. EXECUCIÓ:
        // Cridem al wrapper públic
        dc.testAssignClusters(); 

        // 3. VERIFICACIÓ:
        // Mirem el MAPA de CLÚSTERS (NO els centroides)
        
        // El clúster 0 hauria de contenir el punt 0
        assertTrue(dc.getClusters().get(0).contains(0)); 
        // El clúster 1 hauria de contenir el punt 1
        assertTrue(dc.getClusters().get(1).contains(1)); 
    }

    // -------------------------------------------------------------
    //   4. TEST recalculateCentroids()
    // -------------------------------------------------------------
    @Test
    public void testRecalculateCentroids() {
        DummyClustering dc = new DummyClustering(data, weights, 2);

        dc.getClusters().put(0, new ArrayList<>());
        dc.getClusters().put(1, new ArrayList<>());

        dc.getClusters().get(0).add(0);
        dc.getClusters().get(1).add(1);

        dc.testRecalculateCentroids();

        assertEquals(0.0f, dc.getCentroids().get(0).get(0), 1e-6);
        assertEquals(0.0f, dc.getCentroids().get(0).get(1), 1e-6);

        assertEquals(1.0f, dc.getCentroids().get(1).get(0), 1e-6);
        assertEquals(1.0f, dc.getCentroids().get(1).get(1), 1e-6);
    }

    // -------------------------------------------------------------
    //   5. TEST calculateQuality()
    // -------------------------------------------------------------
    @Test
    public void testCalculateQuality() {
        DummyClustering dc = new DummyClustering(data, weights, 2);

        dc.getClusters().put(0, new ArrayList<>());
        dc.getClusters().put(1, new ArrayList<>());

        dc.getClusters().get(0).add(0);
        dc.getClusters().get(1).add(1);

        float q = dc.testCalculateQuality();

        assertEquals(0.0f, q, 1e-6);
    }

    // -------------------------------------------------------------
    //   6. TEST execute()
    // -------------------------------------------------------------
    @Test
    public void testExecute() {
        DummyClustering dc = new DummyClustering(data, weights, 2);

        dc.execute();

        assertEquals(2, dc.getCentroids().size());
        assertEquals(2, dc.getCentroids().size());
    }

    // -------------------------------------------------------------
    //   7. TEST randomFloatArray()
    // -------------------------------------------------------------
    @Test
    public void testRandomFloatArray() {
        ArrayList<Float> arr = Clustering.randomFloatArray(5);

        assertEquals(5, arr.size());

        for (Float f : arr) {
            assertTrue(f >= 0.0 && f <= 1.0);
        }
    }
}
