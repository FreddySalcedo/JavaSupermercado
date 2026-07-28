package com.senati.supermercado.clustering;

import smile.clustering.KMeans;

/**
 * Envuelve el algoritmo K-Means de la librería Smile ML.
 *
 * Recibe la matriz de datos YA ESCALADA (ver StandardScaler) y un valor de K
 * (número de clusters, entre 3 y 5 según el enunciado), y devuelve la
 * asignación de cluster para cada cliente, junto con la matriz de centroides.
 */
public class KMeansModel {

    private KMeans modelo;
    private int k;

    /**
     * Entrena el modelo K-Means sobre los datos escalados.
     *
     * @param datosEscalados matriz [numClientes][numVariables], ya estandarizada
     * @param k número de clusters a formar (entre 3 y 5)
     */
    public void entrenar(double[][] datosEscalados, int k) {
        this.k = k;
        // Smile ejecuta internamente varias corridas de K-Means con distintas
        // inicializaciones y se queda con la mejor (menor distorsión interna).
        this.modelo = KMeans.fit(datosEscalados, k);
    }

    /**
     * Devuelve el arreglo de asignaciones: para cada fila (cliente) del
     * dataset original, indica a qué cluster (0 a k-1) pertenece.
     */
    public int[] getAsignaciones() {
        return modelo.y;
    }

    /**
     * Devuelve la matriz de centroides: una fila por cluster, con el
     * promedio (en escala estandarizada) de cada variable.
     * Dimensión: [k][numVariables]
     */
    public double[][] getCentroides() {
        return modelo.centroids;
    }

    /**
     * Métrica de qué tan compactos son los clusters (suma de distancias
     * al cuadrado de cada punto a su centroide). Útil para comparar
     * distintos valores de K si se quiere justificar la elección en el informe.
     */
    public double getDistorsion() {
        return modelo.distortion;
    }

    public int getK() {
        return k;
    }
}