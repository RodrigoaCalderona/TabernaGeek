package com.tabernageek.controller;

import com.tabernageek.model.ItemLudico;
import com.tabernageek.repository.ClienteRepository;
import com.tabernageek.repository.ItemRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {
    private static final String RUTA_FORMULARIO = "/com/tabernageek/view/item-form-view.fxml";
    private static final String RUTA_ESTILOS = "/com/tabernageek/view/estilos.css";

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<ItemLudico> tablaItems;
    @FXML
    private TableColumn<ItemLudico, String> colCodigo;
    @FXML
    private TableColumn<ItemLudico, String> colTipo;
    @FXML
    private TableColumn<ItemLudico, String> colTitulo;
    @FXML
    private TableColumn<ItemLudico, String> colDetalle;
    @FXML
    private TableColumn<ItemLudico, String> colCliente;
    @FXML
    private TableColumn<ItemLudico, String> colEstado;
    @FXML
    private TableColumn<ItemLudico, String> colCosto;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnChecklist;
    @FXML
    private Label lblResumen;
    @FXML
    private Label lblMensaje;

    private final ObservableList<ItemLudico> datos = FXCollections.observableArrayList();
    private ItemRepository itemRepository;
    private ClienteRepository clienteRepository;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCodigo()));
        colTipo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getTipo()));
        colTitulo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getTitulo()));
        colDetalle.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getDetalle()));
        colCliente.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getEstado()));
        colCosto.setCellValueFactory(fila -> new SimpleStringProperty(
                formatearPesos(itemRepository.calcularCostoFinal(fila.getValue()))));

        tablaItems.setItems(datos);
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> filtrarTabla(nuevo));

        btnEditar.disableProperty().bind(tablaItems.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaItems.getSelectionModel().selectedItemProperty().isNull());
        btnChecklist.disableProperty().bind(tablaItems.getSelectionModel().selectedItemProperty().isNull());
        tablaItems.setPlaceholder(new Label("No hay ítems que mostrar."));
    }

    public void setRepositorios(ItemRepository itemRepository, ClienteRepository clienteRepository) {
        this.itemRepository = itemRepository;
        this.clienteRepository = clienteRepository;
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            itemRepository.cargar();
            clienteRepository.cargar();
            refrescarTabla();
            mostrarMensaje("Datos cargados desde la base de datos.", false);
        } catch (SQLException e) {
            mostrarMensaje("No se pudo leer la base de datos. ¿Está encendido Docker? " + e.getMessage(), true);
        } catch (IllegalArgumentException e) {
            mostrarMensaje("Hay datos inválidos en la base de datos. " + e.getMessage(), true);
        }
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ItemLudico seleccionado = tablaItems.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un ítem de la tabla para editarlo.", true);
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        ItemLudico seleccionado = tablaItems.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un ítem de la tabla para eliminarlo.", true);
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el ítem " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText(seleccionado.getTitulo() + ", arrendado por "
                + seleccionado.getCliente().getNombre() + ". Esta acción no se puede deshacer.");
        aplicarEstilos(confirmacion.getDialogPane());

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                itemRepository.eliminar(seleccionado);
                refrescarTabla();
                mostrarMensaje("Ítem " + seleccionado.getCodigo() + " eliminado.", false);
            } catch (SQLException e) {
                mostrarMensaje("No se pudo eliminar: " + e.getMessage(), true);
            }
        }
    }

    @FXML
    private void onChecklist() {
        ItemLudico seleccionado = tablaItems.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un ítem de la tabla para ver su checklist.", true);
            return;
        }
        Alert aviso = new Alert(Alert.AlertType.INFORMATION);
        aviso.setTitle("Checklist de revisión");
        aviso.setHeaderText(seleccionado.getTipo() + " " + seleccionado.getCodigo());
        aviso.setContentText(seleccionado.generarChecklistRevision());
        aplicarEstilos(aviso.getDialogPane());
        aviso.showAndWait();
    }

    private void abrirFormulario(ItemLudico aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_FORMULARIO));
            Parent raiz = loader.load();
            ItemFormController formulario = loader.getController();
            formulario.configurar(itemRepository, clienteRepository, aEditar);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaItems.getScene().getWindow());
            ventana.setTitle(aEditar == null ? "Registrar ítem" : "Editar ítem " + aEditar.getCodigo());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource(RUTA_ESTILOS).toExternalForm());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                refrescarTabla();
                mostrarMensaje(aEditar == null ? "Ítem registrado correctamente." : "Ítem actualizado correctamente.", false);
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage(), true);
        }
    }

    private void refrescarTabla() {
        filtrarTabla(txtBuscar.getText());
        tablaItems.refresh();
        List<ItemLudico> todos = itemRepository.obtenerTodos();
        int arrendados = 0;
        for (ItemLudico item : todos) {
            if (item.estaArrendado()) {
                arrendados++;
            }
        }
        lblResumen.setText(todos.size() + " ítems en el inventario - " + arrendados + " arrendados");
    }

    private void filtrarTabla(String texto) {
        List<ItemLudico> coincidencias = new ArrayList<>();
        for (ItemLudico item : itemRepository.obtenerTodos()) {
            if (item.coincideCon(texto)) {
                coincidencias.add(item);
            }
        }
        datos.setAll(coincidencias);
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje-ok", "mensaje-error");
        lblMensaje.getStyleClass().add(esError ? "mensaje-error" : "mensaje-ok");
    }

    private void aplicarEstilos(DialogPane panel) {
        panel.getStylesheets().add(getClass().getResource(RUTA_ESTILOS).toExternalForm());
    }

    private String formatearPesos(int valor) {
        return "$" + String.format(Locale.US, "%,d", valor).replace(',', '.');
    }
}
