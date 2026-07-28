package com.senati.supermercado;

import com.senati.supermercado.clustering.KMeansModel;
import com.senati.supermercado.generator.GeneradorDataset;
import com.senati.supermercado.io.CSVReader;
import com.senati.supermercado.model.Cliente;
import com.senati.supermercado.preprocessing.LabelEncoder;
import com.senati.supermercado.preprocessing.StandardScaler;
import com.senati.supermercado.report.ClusterReport;
import com.senati.supermercado.visualization.ScatterPlot;

import java.util.List;

/**
 * Pipeline completo del caso de estudio:
 * 1. Generación del dataset sintético
 * 2. Lectura y limpieza
 * 3. Codificación de variables categóricas
 * 4. Escalamiento
 * 5. Clustering K-Means
 * 6. Visualización (scatter plot)
 * 7. Reporte de centroides y perfilamiento comercial
 */
public class Main {

    // Cambia este valor entre 3 y 5 para experimentar, según el enunciado
    private static final int K = 3;
    private static final int CANTIDAD_CLIENTES = 5000;
    private static final String RUTA_CSV = "data/clientes_supermercado.csv";
    private static final String RUTA_SCATTER = "data/scatter_clusters.png";

    public static void main(String[] args) throws Exception {

        // ---------- 1. Generar el dataset sintético ----------
        System.out.println("Paso 1: Generando dataset sintético...");
        GeneradorDataset generador = new GeneradorDataset(42);
        List<Cliente> clientesGenerados = generador.generar(CANTIDAD_CLIENTES);
        generador.exportarCSV(clientesGenerados, RUTA_CSV);
        System.out.println("  -> " + CANTIDAD_CLIENTES + " clientes generados en " + RUTA_CSV);

        // ---------- 2. Leer y limpiar ----------
        System.out.println("\nPaso 2: Leyendo y limpiando el CSV...");
        CSVReader reader = new CSVReader();
        List<Cliente> clientes = reader.leer(RUTA_CSV);
        System.out.println("  -> " + clientes.size() + " clientes leídos");

        // ---------- 3. Codificar formato_predominante ----------
        System.out.println("\nPaso 3: Codificando variables categóricas...");
        LabelEncoder encoder = new LabelEncoder();

        // Armamos la matriz numérica completa con las 18 variables + formato codificado
        double[][] datos = new double[clientes.size()][19];
        for (int i = 0; i < clientes.size(); i++) {
            Cliente c = clientes.get(i);
            datos[i][0] = c.getGastoTotalAnual();
            datos[i][1] = c.getFrecuenciaAnual();
            datos[i][2] = c.getRecenciaDias();
            datos[i][3] = c.getTicketPromedio();
            datos[i][4] = c.getAntiguedadMeses();
            datos[i][5] = c.getPctVisitasHiper();
            datos[i][6] = c.getPctVisitasSuper();
            datos[i][7] = c.getPctVisitasMercado();
            datos[i][8] = c.getNumCiudadesVisitadas();
            datos[i][9] = c.getPctGastoFrescos();
            datos[i][10] = c.getPctGastoAbarrotes();
            datos[i][11] = c.getPctGastoElectro();
            datos[i][12] = c.getVariedadCategorias();
            datos[i][13] = c.getTicketMaximo();
            datos[i][14] = c.getPctComprasDescuento();
            datos[i][15] = c.getPctGastoMarcaPropia();
            datos[i][16] = c.getPctTransaccionesApp();
            datos[i][17] = c.getPctComprasFinSemana();
            datos[i][18] = encoder.codificar(c.getFormatoPredominante());
        }
        System.out.println("  -> Mapa de códigos: " + encoder.getMapaCodigos());

        // ---------- 4. Escalar ----------
        System.out.println("\nPaso 4: Escalando variables (StandardScaler)...");
        StandardScaler scaler = new StandardScaler();
        double[][] datosEscalados = scaler.ajustarYTransformar(datos);
        System.out.println("  -> Escalamiento completado");

        // ---------- 5. Entrenar K-Means ----------
        System.out.println("\nPaso 5: Entrenando K-Means con K=" + K + "...");
        KMeansModel kmeans = new KMeansModel();
        kmeans.entrenar(datosEscalados, K);

        int[] asignaciones = kmeans.getAsignaciones();
        for (int i = 0; i < clientes.size(); i++) {
            clientes.get(i).setClusterId(asignaciones[i]);
        }
        System.out.println("  -> Distorsión total: " + kmeans.getDistorsion());

        // ---------- 6. Generar scatter plot ----------
        System.out.println("\nPaso 6: Generando gráfico de dispersión...");
        ScatterPlot scatterPlot = new ScatterPlot();
        scatterPlot.generar(clientes, K, RUTA_SCATTER);
        System.out.println("  -> Gráfico guardado en " + RUTA_SCATTER);

        // ---------- 7. Reporte de centroides ----------
        System.out.println("\nPaso 7: Calculando matriz de centroides...");
        ClusterReport report = new ClusterReport();
        report.imprimirReporte(clientes, K);

        // ---------- 8. Exportar CSV con la columna Cluster ----------
        exportarClientesClusterizados(clientes, "data/clientes_clusterizados.csv");
        System.out.println("\nProceso completo. Archivo final: data/clientes_clusterizados.csv");
    }

    /**
     * Exporta el CSV final con todas las variables originales más la
     * columna Cluster, tal como pide el "Resultado final" del enunciado.
     */
    private static void exportarClientesClusterizados(List<Cliente> clientes, String ruta) throws java.io.IOException {
        try (java.io.FileWriter writer = new java.io.FileWriter(ruta)) {
            writer.append("id_cliente,gasto_total_anual,frecuencia_anual,recencia_dias,")
                    .append("ticket_promedio,antiguedad_meses,formato_predominante,")
                    .append("pct_visitas_hiper,pct_visitas_super,pct_visitas_mercado,")
                    .append("num_ciudades_visitadas,pct_gasto_frescos,pct_gasto_abarrotes,")
                    .append("pct_gasto_electro,variedad_categorias,ticket_maximo,")
                    .append("pct_compras_descuento,pct_gasto_marca_propia,")
                    .append("pct_transacciones_app,pct_compras_fin_semana,cluster\n");

            for (Cliente c : clientes) {
                writer.append(c.getIdCliente()).append(",")
                        .append(String.valueOf(c.getGastoTotalAnual())).append(",")
                        .append(String.valueOf(c.getFrecuenciaAnual())).append(",")
                        .append(String.valueOf(c.getRecenciaDias())).append(",")
                        .append(String.valueOf(c.getTicketPromedio())).append(",")
                        .append(String.valueOf(c.getAntiguedadMeses())).append(",")
                        .append(c.getFormatoPredominante()).append(",")
                        .append(String.valueOf(c.getPctVisitasHiper())).append(",")
                        .append(String.valueOf(c.getPctVisitasSuper())).append(",")
                        .append(String.valueOf(c.getPctVisitasMercado())).append(",")
                        .append(String.valueOf(c.getNumCiudadesVisitadas())).append(",")
                        .append(String.valueOf(c.getPctGastoFrescos())).append(",")
                        .append(String.valueOf(c.getPctGastoAbarrotes())).append(",")
                        .append(String.valueOf(c.getPctGastoElectro())).append(",")
                        .append(String.valueOf(c.getVariedadCategorias())).append(",")
                        .append(String.valueOf(c.getTicketMaximo())).append(",")
                        .append(String.valueOf(c.getPctComprasDescuento())).append(",")
                        .append(String.valueOf(c.getPctGastoMarcaPropia())).append(",")
                        .append(String.valueOf(c.getPctTransaccionesApp())).append(",")
                        .append(String.valueOf(c.getPctComprasFinSemana())).append(",")
                        .append(String.valueOf(c.getClusterId())).append("\n");
            }
        }
    }
}