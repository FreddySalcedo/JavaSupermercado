package com.senati.supermercado.generator;

import com.senati.supermercado.model.Cliente;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Genera un dataset sintético de clientes para la cadena de supermercados.
 *
 * Estrategia: en vez de generar 20 valores puramente aleatorios por cliente
 * (lo cual produciría clusters sin sentido comercial), se generan 3 "perfiles
 * base" con correlaciones realistas entre variables, y luego se les agrega
 * ruido aleatorio. Esto permite que, más adelante, el K-Means encuentre
 * segmentos que sí se puedan interpretar comercialmente.
 */
public class GeneradorDataset {

    private final Random random;
    private static final String[] FORMATOS = {"MERCADO", "SUPERMERCADO", "HIPERMERCADO"};

    public GeneradorDataset(long seed) {
        // Semilla fija para que el dataset sea reproducible entre corridas
        this.random = new Random(seed);
    }

    /**
     * Genera 'cantidad' clientes ficticios.
     */
    public List<Cliente> generar(int cantidad) {
        List<Cliente> clientes = new ArrayList<>(cantidad);

        for (int i = 1; i <= cantidad; i++) {
            String id = String.format("CLI-%04d", i);

            // Elegimos aleatoriamente a qué "perfil base" pertenece este cliente.
            // Esto es solo para generar los datos -- el K-Means NO conocerá
            // este número, lo tiene que descubrir solo a partir de las 20 variables.
            int perfil = random.nextInt(3); // 0 = Hiper, 1 = Mercado/cercanía, 2 = Cazador de ofertas

            Cliente c = generarClientePorPerfil(id, perfil);
            clientes.add(c);
        }

        return clientes;
    }

    private Cliente generarClientePorPerfil(String id, int perfil) {
        double gastoTotalAnual;
        int frecuenciaAnual;
        int recenciaDias;
        double ticketPromedio;
        int antiguedadMeses;
        String formatoPredominante;
        double pctHiper, pctSuper, pctMercado;
        int numCiudades;
        double pctFrescos, pctAbarrotes, pctElectro;
        int variedadCategorias;
        double ticketMaximo;
        double pctDescuento, pctMarcaPropia, pctApp, pctFinSemana;

        switch (perfil) {

            case 0 -> { // Perfil "Aprovisionador de Hipermercado"
                formatoPredominante = "HIPERMERCADO";
                pctHiper = randomEnRango(0.65, 0.95);
                pctSuper = randomEnRango(0.03, 0.20);
                pctMercado = Math.max(0, 1.0 - pctHiper - pctSuper);

                ticketPromedio = randomEnRango(180, 450);       // compras grandes
                frecuenciaAnual = randomEntero(8, 24);           // no tan seguido
                gastoTotalAnual = ticketPromedio * frecuenciaAnual * randomEnRango(0.9, 1.1);
                ticketMaximo = ticketPromedio * randomEnRango(1.5, 3.0);

                pctAbarrotes = randomEnRango(0.35, 0.55);
                pctFrescos = randomEnRango(0.20, 0.35);
                pctElectro = Math.max(0, 1.0 - pctAbarrotes - pctFrescos);

                pctDescuento = randomEnRango(0.10, 0.30);
                pctMarcaPropia = randomEnRango(0.10, 0.25);
                pctApp = randomEnRango(0.05, 0.30);
                pctFinSemana = randomEnRango(0.55, 0.85); // predominan fines de semana
            }

            case 1 -> { // Perfil "Cliente de Cercanía / Mercado"
                formatoPredominante = "MERCADO";
                pctMercado = randomEnRango(0.60, 0.90);
                pctSuper = randomEnRango(0.05, 0.25);
                pctHiper = Math.max(0, 1.0 - pctMercado - pctSuper);

                ticketPromedio = randomEnRango(15, 60);          // compras pequeñas
                frecuenciaAnual = randomEntero(40, 120);         // muy frecuente
                gastoTotalAnual = ticketPromedio * frecuenciaAnual * randomEnRango(0.9, 1.1);
                ticketMaximo = ticketPromedio * randomEnRango(2.0, 4.0);

                pctFrescos = randomEnRango(0.45, 0.65);          // perecibles del día a día
                pctAbarrotes = randomEnRango(0.25, 0.40);
                pctElectro = Math.max(0, 1.0 - pctFrescos - pctAbarrotes);

                pctDescuento = randomEnRango(0.05, 0.20);
                pctMarcaPropia = randomEnRango(0.05, 0.15);
                pctApp = randomEnRango(0.0, 0.10);               // canal físico, poco digital
                pctFinSemana = randomEnRango(0.20, 0.45);        // compras entre semana
            }

            default -> { // Perfil "Cazador de Ofertas Omnicanal"
                formatoPredominante = FORMATOS[random.nextInt(3)];
                pctSuper = randomEnRango(0.40, 0.70);
                pctHiper = randomEnRango(0.10, 0.30);
                pctMercado = Math.max(0, 1.0 - pctSuper - pctHiper);

                ticketPromedio = randomEnRango(40, 150);
                frecuenciaAnual = randomEntero(20, 60);
                gastoTotalAnual = ticketPromedio * frecuenciaAnual * randomEnRango(0.9, 1.1);
                ticketMaximo = ticketPromedio * randomEnRango(1.8, 3.5);

                pctFrescos = randomEnRango(0.20, 0.35);
                pctAbarrotes = randomEnRango(0.30, 0.45);
                pctElectro = Math.max(0, 1.0 - pctFrescos - pctAbarrotes);

                pctDescuento = randomEnRango(0.45, 0.80);        // clave de este perfil
                pctMarcaPropia = randomEnRango(0.35, 0.65);      // clave de este perfil
                pctApp = randomEnRango(0.50, 0.90);              // clave de este perfil
                pctFinSemana = randomEnRango(0.30, 0.60);
            }
        }

        recenciaDias = randomEntero(1, 180);
        antiguedadMeses = randomEntero(1, 96);
        numCiudades = randomEntero(1, 5);
        variedadCategorias = randomEntero(1, 30);

        return new Cliente(
                id, redondear(gastoTotalAnual), frecuenciaAnual, recenciaDias,
                redondear(ticketPromedio), antiguedadMeses, formatoPredominante,
                redondear(pctHiper), redondear(pctSuper), redondear(pctMercado),
                numCiudades, redondear(pctFrescos), redondear(pctAbarrotes),
                redondear(pctElectro), variedadCategorias, redondear(ticketMaximo),
                redondear(pctDescuento), redondear(pctMarcaPropia),
                redondear(pctApp), redondear(pctFinSemana)
        );
    }

    // --- Utilidades de generación aleatoria ---

    private double randomEnRango(double min, double max) {
        return min + (max - min) * random.nextDouble();
    }

    private int randomEntero(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    /**
     * Exporta la lista de clientes a un archivo CSV con las 20 columnas
     * solicitadas en el requerimiento 1.
     */
    public void exportarCSV(List<Cliente> clientes, String rutaArchivo) throws IOException {
        try (FileWriter writer = new FileWriter(rutaArchivo)) {

            // Encabezado (nombres exactos de las 20 variables del enunciado)
            writer.append("id_cliente,gasto_total_anual,frecuencia_anual,recencia_dias,")
                    .append("ticket_promedio,antiguedad_meses,formato_predominante,")
                    .append("pct_visitas_hiper,pct_visitas_super,pct_visitas_mercado,")
                    .append("num_ciudades_visitadas,pct_gasto_frescos,pct_gasto_abarrotes,")
                    .append("pct_gasto_electro,variedad_categorias,ticket_maximo,")
                    .append("pct_compras_descuento,pct_gasto_marca_propia,")
                    .append("pct_transacciones_app,pct_compras_fin_semana\n");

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
                        .append(String.valueOf(c.getPctComprasFinSemana())).append("\n");
            }
        }
    }

    /**
     * Punto de entrada para probar el generador de forma aislada,
     * sin depender todavía de Main.java (que armaremos al final).
     */
    public static void main(String[] args) {
        GeneradorDataset generador = new GeneradorDataset(42); // semilla fija = reproducible
        List<Cliente> clientes = generador.generar(5000);

        try {
            generador.exportarCSV(clientes, "data/clientes_supermercado.csv");
            System.out.println("Dataset generado: " + clientes.size() + " clientes.");
            System.out.println("Archivo guardado en: data/clientes_supermercado.csv");
        } catch (IOException e) {
            System.err.println("Error al exportar el CSV: " + e.getMessage());
        }
    }
}