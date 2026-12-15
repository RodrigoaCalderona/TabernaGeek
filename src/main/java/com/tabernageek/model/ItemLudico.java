package com.tabernageek.model;

import java.time.Year;

public abstract class ItemLudico implements Revisable {
    public static final String ESTADO_ARRENDADO = "Arrendado";
    public static final String[] ESTADOS = {ESTADO_ARRENDADO, "En revisión", "Disponible", "Dado de baja"};
    public static final int ANIO_MINIMO = 1970;

    private int id;
    private final String codigo;
    private String titulo;
    private String editorial;
    private int anioLanzamiento;
    private int piezas;
    private String estado;
    private Cliente cliente;

    protected ItemLudico(String codigo, String titulo, String editorial, int anioLanzamiento,
                         int piezas, String estado, Cliente cliente) {
        String codigoLimpio = codigo == null ? "" : codigo.trim().toUpperCase();
        if (codigoLimpio.isEmpty()) {
            throw new IllegalArgumentException("Código: es obligatorio, no puede quedar vacío.");
        }
        if (!formatoCodigoValido(codigoLimpio)) {
            throw new IllegalArgumentException("Código: formato inválido para " + getTipo().toLowerCase()
                    + ". Debe tener " + getDescripcionCodigo() + ".");
        }
        this.codigo = codigoLimpio;
        setTitulo(titulo);
        setEditorial(editorial);
        setAnioLanzamiento(anioLanzamiento);
        setPiezas(piezas);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract int calcularCosto();

    public int calcularCosto(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 1) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 1.");
        }
        return (int) Math.round(calcularCosto() * (1 - porcentajeDescuento));
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public abstract int getCapacidadMaxima();

    protected abstract boolean formatoCodigoValido(String codigo);

    protected abstract String getDescripcionCodigo();

    public boolean estaArrendado() {
        return estado.equals(ESTADO_ARRENDADO);
    }

    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(buscado)
                || cliente.getRut().toLowerCase().contains(buscado)
                || cliente.getNombre().toLowerCase().contains(buscado)
                || cliente.getTelefono().contains(buscado);
    }

    protected static String validarTexto(String valor, String campo, int minimo, int maximo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException(campo + ": es obligatorio, no puede quedar vacío.");
        }
        if (limpio.length() < minimo || limpio.length() > maximo) {
            throw new IllegalArgumentException(campo + ": debe tener entre " + minimo + " y " + maximo + " caracteres.");
        }
        return limpio;
    }

    protected static boolean estaEnLista(String valor, String[] opciones) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    protected static boolean tieneFormato(String codigo, int letras, int digitos) {
        if (codigo.length() != letras + digitos) {
            return false;
        }
        for (int i = 0; i < codigo.length(); i++) {
            char c = codigo.charAt(i);
            if (i < letras) {
                if (c < 'A' || c > 'Z') {
                    return false;
                }
            } else if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = validarTexto(titulo, "Título", 2, 60);
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = validarTexto(editorial, "Editorial o desarrolladora", 2, 40);
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        int anioActual = Year.now().getValue();
        if (anioLanzamiento < ANIO_MINIMO || anioLanzamiento > anioActual) {
            throw new IllegalArgumentException("Año de lanzamiento: debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public int getPiezas() {
        return piezas;
    }

    public void setPiezas(int piezas) {
        if (piezas < 1 || piezas > 500) {
            throw new IllegalArgumentException("Piezas o discos incluidos: debe estar entre 1 y 500.");
        }
        this.piezas = piezas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!estaEnLista(estado, ESTADOS)) {
            throw new IllegalArgumentException("Estado: seleccione una opción de la lista.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente: el ítem debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}
