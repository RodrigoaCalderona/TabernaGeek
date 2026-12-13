package com.tabernageek.model;

public class ConsolaAccesorio extends ItemLudico {
    public static final String TIPO = "Consola o accesorio";
    public static final String EQUIPO_CONSOLA_PORTATIL = "Consola portátil";
    public static final String[] TIPOS_EQUIPO = {EQUIPO_CONSOLA_PORTATIL, "Control adicional", "Set electrónico de mesa"};
    public static final String[] CONDICIONES = {"Excelente", "Buena", "Baja"};

    private static final int COSTO_BASE = 4000;
    private static final int RECARGO_CONSOLA_PORTATIL = 6000;
    private static final int CAPACIDAD_MAXIMA = 4;

    private String tipoEquipo;
    private String condicionEnergia;

    public ConsolaAccesorio(String codigo, String titulo, String editorial, int anioLanzamiento, int piezas,
                            String estado, Cliente cliente, String tipoEquipo, String condicionEnergia) {
        super(codigo, titulo, editorial, anioLanzamiento, piezas, estado, cliente);
        setTipoEquipo(tipoEquipo);
        setCondicionEnergia(condicionEnergia);
    }

    @Override
    public int calcularCosto() {
        int costo = COSTO_BASE;
        if (tipoEquipo.equals(EQUIPO_CONSOLA_PORTATIL)) {
            costo += RECARGO_CONSOLA_PORTATIL;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return tipoEquipo + " - Energía " + condicionEnergia;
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
        return "tres letras y tres dígitos (ej. CON204) o dos letras y cuatro dígitos (ej. AC1020)";
    }

    @Override
    public String generarChecklistRevision() {
        return "1. Batería: condición registrada \"" + condicionEnergia + "\"; probar una carga completa.\n"
                + "2. Cargador y cables incluidos.\n"
                + "3. Pantalla, botones y joysticks sin daños.\n"
                + "4. Verificar que estén las " + getPiezas() + " pieza(s) del equipo.";
    }

    public String getTipoEquipo() {
        return tipoEquipo;
    }

    public void setTipoEquipo(String tipoEquipo) {
        if (!estaEnLista(tipoEquipo, TIPOS_EQUIPO)) {
            throw new IllegalArgumentException("Tipo de equipo: seleccione una opción de la lista.");
        }
        this.tipoEquipo = tipoEquipo;
    }

    public String getCondicionEnergia() {
        return condicionEnergia;
    }

    public void setCondicionEnergia(String condicionEnergia) {
        if (!estaEnLista(condicionEnergia, CONDICIONES)) {
            throw new IllegalArgumentException("Condición de energía: seleccione una opción de la lista.");
        }
        this.condicionEnergia = condicionEnergia;
    }
}
