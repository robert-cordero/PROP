package classes;

import java.util.ArrayList;
import java.util.List;

public class ClusteringFactory {

    public static Clustering create(String algorithm,
                                    ArrayList<ArrayList<Float>> data,
                                    List<Float> weights,
                                    int k) {

        switch (algorithm.toUpperCase()) {

            case "KMEANS":
                return new KMeans(data, new ArrayList<>(weights), k);

            case "KMEANSPP":
                return new KMeansPP(data, new ArrayList<>(weights), k);

            default:
                throw new IllegalArgumentException("Algoritme no suportat: " + algorithm);
        }
    }
}
