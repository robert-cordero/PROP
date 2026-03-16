package classes;

import java.util.ArrayList;

/**
 * Implementació bàsica de l'algorisme K-Means.
 *
 * <p>A diferència de {@link KMeansPP}, aquesta versió inicialitza els
 * centroides de manera completament aleatòria dins del rang [0, 1].
 * Això pot provocar resultats més variables i una convergència més lenta,
 * però manté el funcionament clàssic del K-Means tradicional.</p>
 *
 * <p>La lògica principal del clustering està definida a la classe pare
 * {@link Clustering} mitjançant el patró Template Method.</p>
 */
public class KMeans extends Clustering {

    /**
     * Crea una instància de K-Means amb les dades, pesos i nombre de clústers.
     *
     * @param data     Matriu de dades normalitzades (files = persones, columnes = preguntes).
     * @param weights  Pes de cada dimensió utilitzat en el càlcul de distàncies.
     * @param k        Nombre de clústers a generar.
     */
    public KMeans(ArrayList<ArrayList<Float>> data, ArrayList<Float> weights, int k) {
        super(data, weights, k);
    }

    /**
     * Inicialitza els centroides generant vectors aleatoris dins del rang [0,1].
     *
     * <p>Aquest mètode:
     * <ul>
     *   <li>Es crida automàticament dins de {@link #execute()} (Template Method).</li>
     *   <li>Genera exactament {@code k} centroides.</li>
     *   <li>Cada centroide té la mateixa dimensionalitat que les respostes normalitzades.</li>
     *   <li>Fa servir {@link #randomFloatArray(int)} per crear valors aleatoris.</li>
     * </ul>
     * </p>
     *
     * <p>Aquesta inicialització és menys precisa que la de KMeans++ i
     * pot conduir a solucions locals pitjors, però és la versió
     * canònica de l'algorisme.</p>
     */
    @Override
    protected void initializeCentroids() {

        // Eliminar centroides anteriors (en cas d'execucions repetides)
        centroids.clear();

        // Crear tants centroides com k
        for (int c = 0; c < k; ++c) {
            centroids.add(randomFloatArray(numQuestions));
        }
    }
}
