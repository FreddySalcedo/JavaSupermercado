package com.senati.supermercado.preprocessing;

import java.util.HashMap;
import java.util.Map;

/**
 * Convierte una variable categórica de texto (ej. formato_predominante)
 * a valores numéricos, ya que K-Means solo puede calcular distancias
 * entre números, no entre cadenas de texto.
 *
 * Ejemplo: {"MERCADO": 0, "SUPERMERCADO": 1, "HIPERMERCADO": 2}
 */
public class LabelEncoder {

    private final Map<String, Integer> mapaCodigos = new HashMap<>();
    private int siguienteCodigo = 0;

    /**
     * Devuelve el código numérico para una categoría de texto.
     * Si la categoría no se ha visto antes, le asigna un nuevo código.
     */
    public int codificar(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            categoria = "DESCONOCIDO";
        }

        // computeIfAbsent: si la categoría ya existe en el mapa, devuelve su
        // código; si no existe, la agrega con el siguiente código disponible.
        return mapaCodigos.computeIfAbsent(categoria, k -> siguienteCodigo++);
    }

    /**
     * Devuelve el mapa completo de categoría -> código, útil para
     * imprimirlo en el reporte final y que quede documentado qué
     * número representa a cada formato.
     */
    public Map<String, Integer> getMapaCodigos() {
        return mapaCodigos;
    }
}