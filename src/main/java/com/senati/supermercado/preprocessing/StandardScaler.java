package com.senati.supermercado.preprocessing;

/**
 * Estandariza (Z-score) un conjunto de variables numéricas para que todas
 * queden en una escala comparable (media 0, desviación estándar 1).
 *
 * Esto es indispensable antes de aplicar K-Means, porque el algoritmo usa
 * distancia euclidiana: sin escalamiento, las variables con rangos más
 * grandes (ej. gasto_total_anual, en miles) dominarían el cálculo frente
 * a variables con rangos pequeños (ej. porcentajes entre 0.0 y 1.0),
 * distorsionando los clusters resultantes.
 */
public class StandardScaler {

    private double[] medias;
    private double[] desviaciones;

    /**
     * Calcula la media y desviación estándar de cada columna a partir de
     * la matriz de datos original (filas = clientes, columnas = variables).
     * Debe llamarse ANTES de transformar() por primera vez.
     */
    public void ajustar(double[][] datos) {
        int numFilas = datos.length;
        int numColumnas = datos[0].length;

        medias = new double[numColumnas];
        desviaciones = new double[numColumnas];

        // 1. Calcular la media de cada columna
        for (int col = 0; col < numColumnas; col++) {
            double suma = 0.0;
            for (int fila = 0; fila < numFilas; fila++) {
                suma += datos[fila][col];
            }
            medias[col] = suma / numFilas;
        }

        // 2. Calcular la desviación estándar de cada columna
        for (int col = 0; col < numColumnas; col++) {
            double sumaCuadrados = 0.0;
            for (int fila = 0; fila < numFilas; fila++) {
                double diferencia = datos[fila][col] - medias[col];
                sumaCuadrados += diferencia * diferencia;
            }
            double varianza = sumaCuadrados / numFilas;
            desviaciones[col] = Math.sqrt(varianza);

            // Evitar división por cero si una columna no tiene variación
            if (desviaciones[col] == 0.0) {
                desviaciones[col] = 1.0;
            }
        }
    }

    /**
     * Aplica la transformación Z-score: (valor - media) / desviación.
     * Debe llamarse DESPUÉS de ajustar().
     */
    public double[][] transformar(double[][] datos) {
        int numFilas = datos.length;
        int numColumnas = datos[0].length;
        double[][] resultado = new double[numFilas][numColumnas];

        for (int fila = 0; fila < numFilas; fila++) {
            for (int col = 0; col < numColumnas; col++) {
                resultado[fila][col] = (datos[fila][col] - medias[col]) / desviaciones[col];
            }
        }

        return resultado;
    }

    /**
     * Atajo: ajusta y transforma en un solo paso (lo más común en la práctica).
     */
    public double[][] ajustarYTransformar(double[][] datos) {
        ajustar(datos);
        return transformar(datos);
    }

    public double[] getMedias() {
        return medias;
    }

    public double[] getDesviaciones() {
        return desviaciones;
    }
}