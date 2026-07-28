package com.senati.supermercado.visualization;

import com.senati.supermercado.model.Cliente;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Genera un diagrama de dispersión (scatter plot) de gasto_total_anual (Y)
 * vs frecuencia_anual (X), coloreando cada punto según su cluster asignado.
 *
 * Requerimiento 3 del enunciado.
 */
public class ScatterPlot {

    // Paleta de colores fija: hasta 5 clusters (K máximo permitido por el enunciado)
    private static final Color[] COLORES = {
            new Color(0, 102, 204),   // azul
            new Color(220, 53, 69),   // rojo
            new Color(40, 167, 69),   // verde
            new Color(255, 193, 7),   // amarillo
            new Color(111, 66, 193)   // morado
    };

    /**
     * @param clientes lista completa de clientes, cada uno ya con su clusterId asignado
     * @param k número de clusters (para saber cuántas series crear)
     * @param rutaSalida ruta del archivo .png a generar (ej. "data/scatter_clusters.png")
     */
    public void generar(List<Cliente> clientes, int k, String rutaSalida) throws IOException {

        // 1. Crear una serie de puntos por cada cluster
        XYSeries[] series = new XYSeries[k];
        for (int i = 0; i < k; i++) {
            series[i] = new XYSeries("Cluster " + i);
        }

        // 2. Repartir cada cliente en la serie de su cluster correspondiente
        for (Cliente c : clientes) {
            int cluster = c.getClusterId();
            // eje X = frecuencia_anual, eje Y = gasto_total_anual
            series[cluster].add(c.getFrecuenciaAnual(), c.getGastoTotalAnual());
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        for (XYSeries serie : series) {
            dataset.addSeries(serie);
        }

        // 3. Crear el gráfico
        JFreeChart chart = ChartFactory.createScatterPlot(
                "Segmentación de Clientes - K-Means",  // título
                "Frecuencia Anual (número de compras)", // eje X
                "Gasto Total Anual (S/)",                // eje Y
                dataset,
                PlotOrientation.VERTICAL,
                true,   // mostrar leyenda
                true,   // tooltips
                false   // urls
        );

        // 4. Colorear cada serie (cluster) con un color distinto
        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        for (int i = 0; i < k; i++) {
            renderer.setSeriesLinesVisible(i, false);   // sin líneas, solo puntos
            renderer.setSeriesShapesVisible(i, true);
            renderer.setSeriesPaint(i, COLORES[i % COLORES.length]);
        }
        plot.setRenderer(renderer);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        // 5. Exportar como imagen PNG
        File archivo = new File(rutaSalida);
        ChartUtils.saveChartAsPNG(archivo, chart, 900, 600);
    }
}