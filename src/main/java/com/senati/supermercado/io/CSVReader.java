package com.senati.supermercado.io;

import com.senati.supermercado.model.Cliente;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lee el archivo CSV de clientes y lo convierte en una lista de objetos
 * Cliente. Aplica limpieza básica: si un valor numérico viene vacío o nulo,
 * se reemplaza por 0 en vez de fallar.
 */
public class CSVReader {

    public List<Cliente> leer(String rutaArchivo) throws IOException {
        List<Cliente> clientes = new ArrayList<>();

        try (FileReader reader = new FileReader(rutaArchivo);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : parser) {
                Cliente c = new Cliente();

                c.setIdCliente(record.get("id_cliente"));
                c.setGastoTotalAnual(parseDouble(record.get("gasto_total_anual")));
                c.setFrecuenciaAnual(parseInt(record.get("frecuencia_anual")));
                c.setRecenciaDias(parseInt(record.get("recencia_dias")));
                c.setTicketPromedio(parseDouble(record.get("ticket_promedio")));
                c.setAntiguedadMeses(parseInt(record.get("antiguedad_meses")));
                c.setFormatoPredominante(record.get("formato_predominante"));
                c.setPctVisitasHiper(parseDouble(record.get("pct_visitas_hiper")));
                c.setPctVisitasSuper(parseDouble(record.get("pct_visitas_super")));
                c.setPctVisitasMercado(parseDouble(record.get("pct_visitas_mercado")));
                c.setNumCiudadesVisitadas(parseInt(record.get("num_ciudades_visitadas")));
                c.setPctGastoFrescos(parseDouble(record.get("pct_gasto_frescos")));
                c.setPctGastoAbarrotes(parseDouble(record.get("pct_gasto_abarrotes")));
                c.setPctGastoElectro(parseDouble(record.get("pct_gasto_electro")));
                c.setVariedadCategorias(parseInt(record.get("variedad_categorias")));
                c.setTicketMaximo(parseDouble(record.get("ticket_maximo")));
                c.setPctComprasDescuento(parseDouble(record.get("pct_compras_descuento")));
                c.setPctGastoMarcaPropia(parseDouble(record.get("pct_gasto_marca_propia")));
                c.setPctTransaccionesApp(parseDouble(record.get("pct_transacciones_app")));
                c.setPctComprasFinSemana(parseDouble(record.get("pct_compras_fin_semana")));

                clientes.add(c);
            }
        }

        return clientes;
    }

    /**
     * Convierte texto a double. Si viene vacío, nulo, o no es un número
     * válido, retorna 0.0 en vez de lanzar una excepción (limpieza de datos).
     */
    private double parseDouble(String valor) {
        if (valor == null || valor.isBlank()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(valor.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private int parseInt(String valor) {
        if (valor == null || valor.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}