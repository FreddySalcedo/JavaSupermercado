package com.senati.supermercado.report;

import com.senati.supermercado.model.Cliente;

import java.util.List;

/**
 * Calcula la matriz de centroides EN VALORES ORIGINALES (no escalados)
 * y genera un reporte de texto interpretando comercialmente cada cluster.
 *
 * Requerimiento 4 del enunciado.
 */
public class ClusterReport {

    // Nombres de las 19 variables numéricas, en el mismo orden en que
    // las vamos a recorrer para calcular promedios (ver calcularCentroides).
    private static final String[] NOMBRES_VARIABLES = {
            "gasto_total_anual", "frecuencia_anual", "recencia_dias",
            "ticket_promedio", "antiguedad_meses", "pct_visitas_hiper",
            "pct_visitas_super", "pct_visitas_mercado", "num_ciudades_visitadas",
            "pct_gasto_frescos", "pct_gasto_abarrotes", "pct_gasto_electro",
            "variedad_categorias", "ticket_maximo", "pct_compras_descuento",
            "pct_gasto_marca_propia", "pct_transacciones_app", "pct_compras_fin_semana"
    };

    /**
     * Calcula el promedio de cada variable (en valores reales, no escalados)
     * para cada cluster. Devuelve una matriz [k][numVariables].
     */
    public double[][] calcularCentroides(List<Cliente> clientes, int k) {
        double[][] sumas = new double[k][NOMBRES_VARIABLES.length];
        int[] conteo = new int[k];

        for (Cliente c : clientes) {
            int cluster = c.getClusterId();
            conteo[cluster]++;

            double[] valores = extraerValores(c);
            for (int col = 0; col < valores.length; col++) {
                sumas[cluster][col] += valores[col];
            }
        }

        double[][] centroides = new double[k][NOMBRES_VARIABLES.length];
        for (int cluster = 0; cluster < k; cluster++) {
            for (int col = 0; col < NOMBRES_VARIABLES.length; col++) {
                centroides[cluster][col] = conteo[cluster] == 0
                        ? 0.0
                        : sumas[cluster][col] / conteo[cluster];
            }
        }

        return centroides;
    }

    /**
     * Extrae los valores numéricos de un cliente en el mismo orden que
     * NOMBRES_VARIABLES, para poder sumarlos por cluster.
     */
    private double[] extraerValores(Cliente c) {
        return new double[]{
                c.getGastoTotalAnual(), c.getFrecuenciaAnual(), c.getRecenciaDias(),
                c.getTicketPromedio(), c.getAntiguedadMeses(), c.getPctVisitasHiper(),
                c.getPctVisitasSuper(), c.getPctVisitasMercado(), c.getNumCiudadesVisitadas(),
                c.getPctGastoFrescos(), c.getPctGastoAbarrotes(), c.getPctGastoElectro(),
                c.getVariedadCategorias(), c.getTicketMaximo(), c.getPctComprasDescuento(),
                c.getPctGastoMarcaPropia(), c.getPctTransaccionesApp(), c.getPctComprasFinSemana()
        };
    }

    /**
     * Imprime en consola la matriz de centroides junto con el porcentaje
     * de clientes que representa cada cluster.
     */
    public void imprimirReporte(List<Cliente> clientes, int k) {
        double[][] centroides = calcularCentroides(clientes, k);
        int[] conteo = new int[k];
        for (Cliente c : clientes) {
            conteo[c.getClusterId()]++;
        }

        System.out.println("\n===================== MATRIZ DE CENTROIDES =====================");
        for (int cluster = 0; cluster < k; cluster++) {
            double porcentaje = 100.0 * conteo[cluster] / clientes.size();
            System.out.printf("%nCLUSTER %d  (%d clientes, %.1f%% de la muestra)%n",
                    cluster, conteo[cluster], porcentaje);
            System.out.println("--------------------------------------------------------------");
            for (int col = 0; col < NOMBRES_VARIABLES.length; col++) {
                System.out.printf("  %-28s: %10.2f%n", NOMBRES_VARIABLES[col], centroides[cluster][col]);
            }
        }
        System.out.println("\n=================================================================");
    }

    public String[] getNombresVariables() {
        return NOMBRES_VARIABLES;
    }
}