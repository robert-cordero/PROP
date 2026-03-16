
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;

import org.junit.Test;

import classes.KMeansPP;

public class KMeansPPTest {

    /**
     * Helper per crear una matriu de dades petita i controlada.
     */
    private ArrayList<ArrayList<Float>> sampleData() {
        ArrayList<ArrayList<Float>> data = new ArrayList<>();

        data.add(new ArrayList<>(Arrays.asList(1.0f, 2.0f)));
        data.add(new ArrayList<>(Arrays.asList(2.0f, 3.0f)));
        data.add(new ArrayList<>(Arrays.asList(3.0f, 4.0f)));
        data.add(new ArrayList<>(Arrays.asList(10.0f, 10.0f)));

        return data;
    }

    /**
     * Vector de pesos senzill (tots a 1).
     */
    private ArrayList<Float> sampleWeights() {
        return new ArrayList<>(Arrays.asList(1.0f, 1.0f));
    }

    // ------------------------------------------------------------------
    // 1. TEST: initializeCentroids crea exactament k centroides
    // ------------------------------------------------------------------
    @Test
    public void testInitializeCentroidsCreatesCorrectNumber() {

        ArrayList<ArrayList<Float>> data = sampleData();
        ArrayList<Float> weights = sampleWeights();

        int k = 3;

        KMeansPP model = new KMeansPP(data, weights, k);
        model.execute();

        assertEquals("S'han de crear exactament k centroides",
                k, model.getCentroids().size());
    }

    // ------------------------------------------------------------------
    // 2. TEST: cada centroide és un vector vàlid
    // ------------------------------------------------------------------
    @Test
    public void testCentroidsAreValidVectors() {

        ArrayList<ArrayList<Float>> data = sampleData();
        ArrayList<Float> weights = sampleWeights();

        int k = 2;
        KMeansPP model = new KMeansPP(data, weights, k);
        model.execute();

        int dims = data.get(0).size();

        for (ArrayList<Float> centroid : model.getCentroids()) {
            assertNotNull("El centroide no pot ser null", centroid);
            assertEquals("Cada centroide ha de tenir el mateix nombre de dimensions que les dades",
                    dims, centroid.size());
        }
    }

    // ------------------------------------------------------------------
    // 3. TEST: el primer centroide prové de les dades originals
    // ------------------------------------------------------------------
    @Test
    public void testFirstCentroidIsFromData() {

        ArrayList<ArrayList<Float>> data = sampleData();
        ArrayList<Float> weights = sampleWeights();

        int k = 3;
        KMeansPP model = new KMeansPP(data, weights, k);
        model.execute();

        ArrayList<Float> first = model.getCentroids().get(0);

        boolean found = false;
        for (ArrayList<Float> row : data) {
            if (row.equals(first)) {
                found = true;
                break;
            }
        }

        assertTrue("El primer centroide s'ha d'escollir d'entre les dades originals", found);
    }

    // ------------------------------------------------------------------
    // 4. TEST: cap centroide és null ni buit
    // ------------------------------------------------------------------
    @Test
    public void testCentroidsNotNullOrEmpty() {

        ArrayList<ArrayList<Float>> data = sampleData();
        ArrayList<Float> weights = sampleWeights();

        int k = 3;

        KMeansPP model = new KMeansPP(data, weights, k);
        model.execute();

        for (ArrayList<Float> centroid : model.getCentroids()) {
            assertNotNull("Cap centroide pot ser null", centroid);
            assertFalse("Cap centroide pot ser buit", centroid.isEmpty());
        }
    }

    // ------------------------------------------------------------------
    // 5. TEST: initializeCentroids no llença excepcions en cap cas
    // ------------------------------------------------------------------
    @Test
    public void testCentroidsDoesNotThrowExceptions() {
        ArrayList<ArrayList<Float>> data = sampleData();
        ArrayList<Float> weights = sampleWeights();

        int k = 4;

        KMeansPP model = new KMeansPP(data, weights, k);

        try {
            model.execute();
        } catch (Exception e) {
            e.printStackTrace();
            fail("KMeansPP no hauria de llençar excepcions durant la inicialització");
        }
    }
}
