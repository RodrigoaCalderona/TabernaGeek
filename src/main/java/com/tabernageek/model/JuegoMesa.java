package com.tabernageek.model;

public class JuegoMesa extends ItemLudico {
    public static final String TIPO = "Juego de mesa";

    private static final int COSTO_BASE = 3500;
    private static final int RECARGO_JUEGO_LARGO = 1000;
    private static final int MINUTOS_JUEGO_LARGO = 120;
    private static final int CAPACIDAD_MAXIMA = 8;

    private int minJugadores;
    private int duracionMinutos;

    public JuegoMesa(String codigo, String titulo, String editorial, int anioLanzamiento, int piezas,
                     String estado, Cliente cliente, int minJugadores, int duracionMinutos) {
        super(codigo, titulo, editorial, anioLanzamiento, piezas, estado, cliente);
        setMinJugadores(minJugadores);
        setDuracionMinutos(duracionMinutos);
    }

    @Override
    public int calcularCosto() {
        int costo = COSTO_BASE;
        if (duracionMinutos > MINUTOS_JUEGO_LARGO) {
            costo += RECARGO_JUEGO_LARGO;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return "Desde " + minJugadores + " jugador(es) - " + duracionMinutos + " min";
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    protected boolean formatoCodigoValido(String codigo) {
        return tieneFormato(codigo, 4, 2);
    }

    @Override
    protected String getDescripcionCodigo() {
        return "cuatro letras y dos dígitos (ej. JMES12)";
    }

    @Override
    public String generarChecklistRevision() {
        return "1. Contar las " + getPiezas() + " piezas (fichas, cartas y dados).\n"
                + "2. Tablero sin dobleces ni manchas.\n"
                + "3. Reglamento incluido.\n"
                + "4. La caja cierra bien.";
    }

    public int getMinJugadores() {
        return minJugadores;
    }

    public void setMinJugadores(int minJugadores) {
        if (minJugadores < 1 || minJugadores > 8) {
            throw new IllegalArgumentException("Cantidad mínima de jugadores: debe estar entre 1 y 8.");
        }
        this.minJugadores = minJugadores;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        if (duracionMinutos < 15 || duracionMinutos > 300) {
            throw new IllegalArgumentException("Duración estimada (minutos): debe estar entre 15 y 300.");
        }
        this.duracionMinutos = duracionMinutos;
    }
}
