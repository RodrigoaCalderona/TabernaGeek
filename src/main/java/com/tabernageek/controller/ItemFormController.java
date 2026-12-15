package com.tabernageek.controller;

import com.tabernageek.model.Cliente;
import com.tabernageek.model.ConsolaAccesorio;
import com.tabernageek.model.ItemLudico;
import com.tabernageek.model.JuegoMesa;
import com.tabernageek.model.Videojuego;
import com.tabernageek.repository.ClienteRepository;
import com.tabernageek.repository.ItemRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ItemFormController {
    @FXML
    private Label lblTitulo;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtTitulo;
    @FXML
    private TextField txtEditorial;
    @FXML
    private TextField txtAnio;
    @FXML
    private TextField txtPiezas;
    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private VBox paneVideojuego;
    @FXML
    private ComboBox<String> cmbPlataforma;
    @FXML
    private ComboBox<String> cmbClasificacion;

    @FXML
    private VBox paneJuegoMesa;
    @FXML
    private TextField txtMinJugadores;
    @FXML
    private TextField txtDuracion;

    @FXML
    private VBox paneConsola;
    @FXML
    private ComboBox<String> cmbTipoEquipo;
    @FXML
    private ComboBox<String> cmbCondicion;

    @FXML
    private ComboBox<Cliente> cmbCliente;
    @FXML
    private CheckBox chkClienteNuevo;
    @FXML
    private VBox paneClienteNuevo;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;

    @FXML
    private Label lblError;

    private ItemRepository itemRepository;
    private ClienteRepository clienteRepository;
    private ItemLudico original;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(Videojuego.TIPO, JuegoMesa.TIPO, ConsolaAccesorio.TIPO));
        cmbEstado.setItems(FXCollections.observableArrayList(ItemLudico.ESTADOS));
        cmbPlataforma.setItems(FXCollections.observableArrayList(Videojuego.PLATAFORMAS));
        cmbClasificacion.setItems(FXCollections.observableArrayList(Videojuego.CLASIFICACIONES));
        cmbTipoEquipo.setItems(FXCollections.observableArrayList(ConsolaAccesorio.TIPOS_EQUIPO));
        cmbCondicion.setItems(FXCollections.observableArrayList(ConsolaAccesorio.CONDICIONES));

        cmbTipo.valueProperty().addListener((observable, anterior, nuevo) -> habilitarDatosPropios(nuevo));
        habilitarDatosPropios(null);

        chkClienteNuevo.selectedProperty().addListener((observable, anterior, marcado) -> {
            paneClienteNuevo.setDisable(!marcado);
            cmbCliente.setDisable(marcado);
        });
        paneClienteNuevo.setDisable(true);

        cmbEstado.setValue(ItemLudico.ESTADOS[0]);
        cmbEstado.setDisable(true);
    }

    public void configurar(ItemRepository itemRepository, ClienteRepository clienteRepository, ItemLudico aEditar) {
        this.itemRepository = itemRepository;
        this.clienteRepository = clienteRepository;
        this.original = aEditar;
        cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
        if (aEditar != null) {
            cargarDatosParaEdicion(aEditar);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void habilitarDatosPropios(String tipo) {
        paneVideojuego.setDisable(!Videojuego.TIPO.equals(tipo));
        paneJuegoMesa.setDisable(!JuegoMesa.TIPO.equals(tipo));
        paneConsola.setDisable(!ConsolaAccesorio.TIPO.equals(tipo));
    }

    private void cargarDatosParaEdicion(ItemLudico item) {
        lblTitulo.setText("Editar ítem " + item.getCodigo());
        cmbTipo.setValue(item.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(item.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(item.getTitulo());
        txtEditorial.setText(item.getEditorial());
        txtAnio.setText(String.valueOf(item.getAnioLanzamiento()));
        txtPiezas.setText(String.valueOf(item.getPiezas()));
        cmbEstado.setDisable(false);
        cmbEstado.setValue(item.getEstado());
        cmbCliente.setValue(item.getCliente());

        if (item instanceof Videojuego juego) {
            cmbPlataforma.setValue(juego.getPlataforma());
            cmbClasificacion.setValue(juego.getClasificacion());
        } else if (item instanceof JuegoMesa juego) {
            txtMinJugadores.setText(String.valueOf(juego.getMinJugadores()));
            txtDuracion.setText(String.valueOf(juego.getDuracionMinutos()));
        } else if (item instanceof ConsolaAccesorio equipo) {
            cmbTipoEquipo.setValue(equipo.getTipoEquipo());
            cmbCondicion.setValue(equipo.getCondicionEnergia());
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            ItemLudico item = construirItem();
            itemRepository.validarReglas(item, original);
            if (chkClienteNuevo.isSelected()) {
                clienteRepository.insertar(item.getCliente());
                cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
                cmbCliente.setValue(item.getCliente());
                chkClienteNuevo.setSelected(false);
            }
            if (original == null) {
                itemRepository.insertar(item);
            } else {
                itemRepository.actualizar(original, item);
            }
            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        } catch (SQLException e) {
            lblError.setText("No se pudo guardar en la base de datos. " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) lblError.getScene().getWindow()).close();
    }

    private ItemLudico construirItem() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: seleccione una opción de la lista.");
        }
        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        String editorial = txtEditorial.getText();
        int anio = leerEntero(txtAnio, "Año de lanzamiento");
        int piezas = leerEntero(txtPiezas, "Piezas o discos incluidos");
        String estado = cmbEstado.getValue();

        if (tipo.equals(Videojuego.TIPO)) {
            Cliente cliente = obtenerCliente();
            return new Videojuego(codigo, titulo, editorial, anio, piezas, estado, cliente,
                    cmbPlataforma.getValue(), cmbClasificacion.getValue());
        }
        if (tipo.equals(JuegoMesa.TIPO)) {
            int minJugadores = leerEntero(txtMinJugadores, "Cantidad mínima de jugadores");
            int duracion = leerEntero(txtDuracion, "Duración estimada (minutos)");
            Cliente cliente = obtenerCliente();
            return new JuegoMesa(codigo, titulo, editorial, anio, piezas, estado, cliente, minJugadores, duracion);
        }
        Cliente cliente = obtenerCliente();
        return new ConsolaAccesorio(codigo, titulo, editorial, anio, piezas, estado, cliente,
                cmbTipoEquipo.getValue(), cmbCondicion.getValue());
    }

    private int leerEntero(TextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombre + ": es obligatorio, no puede quedar vacío.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + ": debe ser un número entero, sin puntos ni letras.");
        }
    }

    private Cliente obtenerCliente() {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        if (cmbCliente.getValue() == null) {
            throw new IllegalArgumentException("Cliente: seleccione un cliente de la lista o marque «Registrar cliente nuevo».");
        }
        return cmbCliente.getValue();
    }
}
