package com.senati.supermercado.model;

/**
 * Representa a un cliente de la cadena de supermercados con las 20
 * variables definidas en el requerimiento del caso de estudio.
 */
public class Cliente {

    // --- Identificación ---
    private String idCliente;

    // --- Variables de comportamiento de compra ---
    private double gastoTotalAnual;
    private int frecuenciaAnual;
    private int recenciaDias;
    private double ticketPromedio;
    private int antiguedadMeses;

    // --- Formato de tienda ---
    private String formatoPredominante;   // MERCADO, SUPERMERCADO, HIPERMERCADO
    private double pctVisitasHiper;
    private double pctVisitasSuper;
    private double pctVisitasMercado;

    // --- Alcance geográfico ---
    private int numCiudadesVisitadas;

    // --- Composición del gasto ---
    private double pctGastoFrescos;
    private double pctGastoAbarrotes;
    private double pctGastoElectro;
    private int variedadCategorias;
    private double ticketMaximo;

    // --- Comportamiento adicional ---
    private double pctComprasDescuento;
    private double pctGastoMarcaPropia;
    private double pctTransaccionesApp;
    private double pctComprasFinSemana;

    // --- Resultado del clustering (se llena en el Paso 5) ---
    private int clusterId = -1;

    public Cliente() {
    }

    public Cliente(String idCliente, double gastoTotalAnual, int frecuenciaAnual,
                   int recenciaDias, double ticketPromedio, int antiguedadMeses,
                   String formatoPredominante, double pctVisitasHiper,
                   double pctVisitasSuper, double pctVisitasMercado,
                   int numCiudadesVisitadas, double pctGastoFrescos,
                   double pctGastoAbarrotes, double pctGastoElectro,
                   int variedadCategorias, double ticketMaximo,
                   double pctComprasDescuento, double pctGastoMarcaPropia,
                   double pctTransaccionesApp, double pctComprasFinSemana) {
        this.idCliente = idCliente;
        this.gastoTotalAnual = gastoTotalAnual;
        this.frecuenciaAnual = frecuenciaAnual;
        this.recenciaDias = recenciaDias;
        this.ticketPromedio = ticketPromedio;
        this.antiguedadMeses = antiguedadMeses;
        this.formatoPredominante = formatoPredominante;
        this.pctVisitasHiper = pctVisitasHiper;
        this.pctVisitasSuper = pctVisitasSuper;
        this.pctVisitasMercado = pctVisitasMercado;
        this.numCiudadesVisitadas = numCiudadesVisitadas;
        this.pctGastoFrescos = pctGastoFrescos;
        this.pctGastoAbarrotes = pctGastoAbarrotes;
        this.pctGastoElectro = pctGastoElectro;
        this.variedadCategorias = variedadCategorias;
        this.ticketMaximo = ticketMaximo;
        this.pctComprasDescuento = pctComprasDescuento;
        this.pctGastoMarcaPropia = pctGastoMarcaPropia;
        this.pctTransaccionesApp = pctTransaccionesApp;
        this.pctComprasFinSemana = pctComprasFinSemana;
    }

    public String getIdCliente() { return idCliente; }
    public void setIdCliente(String idCliente) { this.idCliente = idCliente; }

    public double getGastoTotalAnual() { return gastoTotalAnual; }
    public void setGastoTotalAnual(double v) { this.gastoTotalAnual = v; }

    public int getFrecuenciaAnual() { return frecuenciaAnual; }
    public void setFrecuenciaAnual(int v) { this.frecuenciaAnual = v; }

    public int getRecenciaDias() { return recenciaDias; }
    public void setRecenciaDias(int v) { this.recenciaDias = v; }

    public double getTicketPromedio() { return ticketPromedio; }
    public void setTicketPromedio(double v) { this.ticketPromedio = v; }

    public int getAntiguedadMeses() { return antiguedadMeses; }
    public void setAntiguedadMeses(int v) { this.antiguedadMeses = v; }

    public String getFormatoPredominante() { return formatoPredominante; }
    public void setFormatoPredominante(String v) { this.formatoPredominante = v; }

    public double getPctVisitasHiper() { return pctVisitasHiper; }
    public void setPctVisitasHiper(double v) { this.pctVisitasHiper = v; }

    public double getPctVisitasSuper() { return pctVisitasSuper; }
    public void setPctVisitasSuper(double v) { this.pctVisitasSuper = v; }

    public double getPctVisitasMercado() { return pctVisitasMercado; }
    public void setPctVisitasMercado(double v) { this.pctVisitasMercado = v; }

    public int getNumCiudadesVisitadas() { return numCiudadesVisitadas; }
    public void setNumCiudadesVisitadas(int v) { this.numCiudadesVisitadas = v; }

    public double getPctGastoFrescos() { return pctGastoFrescos; }
    public void setPctGastoFrescos(double v) { this.pctGastoFrescos = v; }

    public double getPctGastoAbarrotes() { return pctGastoAbarrotes; }
    public void setPctGastoAbarrotes(double v) { this.pctGastoAbarrotes = v; }

    public double getPctGastoElectro() { return pctGastoElectro; }
    public void setPctGastoElectro(double v) { this.pctGastoElectro = v; }

    public int getVariedadCategorias() { return variedadCategorias; }
    public void setVariedadCategorias(int v) { this.variedadCategorias = v; }

    public double getTicketMaximo() { return ticketMaximo; }
    public void setTicketMaximo(double v) { this.ticketMaximo = v; }

    public double getPctComprasDescuento() { return pctComprasDescuento; }
    public void setPctComprasDescuento(double v) { this.pctComprasDescuento = v; }

    public double getPctGastoMarcaPropia() { return pctGastoMarcaPropia; }
    public void setPctGastoMarcaPropia(double v) { this.pctGastoMarcaPropia = v; }

    public double getPctTransaccionesApp() { return pctTransaccionesApp; }
    public void setPctTransaccionesApp(double v) { this.pctTransaccionesApp = v; }

    public double getPctComprasFinSemana() { return pctComprasFinSemana; }
    public void setPctComprasFinSemana(double v) { this.pctComprasFinSemana = v; }

    public int getClusterId() { return clusterId; }
    public void setClusterId(int clusterId) { this.clusterId = clusterId; }

    @Override
    public String toString() {
        return "Cliente{" + idCliente + ", cluster=" + clusterId + "}";
    }
}