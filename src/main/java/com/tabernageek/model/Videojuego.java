package com.tabernageek.model;

public class Videojuego extends ItemLudico {
    public static final String TIPO = "Videojuego";
    public static final String PLATAFORMA_PC = "PC";
    public static final String CLASIFICACION_M = "M";
    public static final String[] PLATAFORMAS = {"PlayStation", "Xbox", "Nintendo", PLATAFORMA_PC};
    public static final String[] CLASIFICACIONES = {"E", "E10+", "T", CLASIFICACION_M};

    private static final int COSTO_BASE = 4500;
    private static final int RECARGO_CLASIFICACION_M = 1500;
    private static final int DESCUENTO_PC = 1000;
    private static final int CAPACIDAD_MAXIMA = 12;

    private String plataforma;
    private String clasificacion;

    public Videojuego(String codigo, String titulo, String editorial, int anioLanzamiento, int piezas,
                      String estado, Cliente cliente, String plataforma, String clasificacion) {
        super(codigo, titulo, editorial, anioLanzamiento, piezas, estado, cliente);
        setPlataforma(plataforma);
        setClasificacion(clasificacion);
    }

    @Override
    public int calcularCosto() {
        int costo = COSTO_BASE;
        if (clasificacion.equals(CLASIFICACION_M)) {
            costo += RECARGO_CLASIFICACION_M;
        }
        if (plataforma.equals(PLATAFORMA_PC)) {
            costo -= DESCUENTO_PC;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return plataforma + " - Clasificación " + clasificacion;
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    protected boolean formatoCodigoValido(String codigo) {
        return tieneFormato(codigo, 3, 3) || tieneFormato(codigo, 2, 4);
    }

    @Override
    protected String getDescripcionCodigo() {
        return "tres letras y tres dígitos (ej. VID101) o dos letras y cuatro dígitos (ej. VJ2045)";
    }

    @Override
    public String generarChecklistRevision() {
        return "1. Disco o cartucho sin rayas ni golpes.\n"
                + "2. Caja y carátula en buen estado.\n"
                + "3. Manual o código de descarga incluido.\n"
                + "4. Verificar que estén los " + getPiezas() + " disco(s) o pieza(s) del arriendo.";
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        if (!estaEnLista(plataforma, PLATAFORMAS)) {
            throw new IllegalArgumentException("Plataforma: seleccione una opción de la lista.");
        }
        this.plataforma = plataforma;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        if (!estaEnLista(clasificacion, CLASIFICACIONES)) {
            throw new IllegalArgumentException("Clasificación de edad: seleccione una opción de la lista.");
        }
        this.clasificacion = clasificacion;
    }
}
