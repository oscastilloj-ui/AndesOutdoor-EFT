package cl.duoc.andesoutdoor.controller;

import cl.duoc.andesoutdoor.dao.PersistenciaException;
import cl.duoc.andesoutdoor.model.Cliente;
import javafx.beans.property.SimpleStringProperty;
import cl.duoc.andesoutdoor.repository.AndesRepository;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClienteController {

    private final AndesRepository repositorio = new AndesRepository();@FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TextField txtBuscar;
    @FXML private TableView<Cliente> tabla;
    private final javafx.collections.ObservableList<Cliente> registros = FXCollections.observableArrayList();
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;

    @FXML private Label lblMensaje;

    private Cliente clienteEnEdicion;

    @FXML
    private void initialize() {
        var filtrados = new FilteredList<>(registros);
        var ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String criterio = texto.strip().toLowerCase(Locale.ROOT);
            filtrados.setPredicate(dato -> (dato.getRut() + " " + dato.getNombreCompleto())
                    .toLowerCase(Locale.ROOT).contains(criterio));
        });
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tabla.setPlaceholder(new Label("No hay clientes registrados."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Cliente cliente;
        try {
            cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (clienteEnEdicion == null) {
                repositorio.registrar(cliente);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Cliente " + cliente.getNombreCompleto() + " registrado correctamente.");
            } else {
                repositorio.actualizar(cliente);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Cliente " + cliente.getNombreCompleto() + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para editar.");
            return;
        }
        clienteEnEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(seleccionado.getTelefono());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando a " + seleccionado.getNombreCompleto()
                + ". El RUT no se puede modificar; cambia los demás datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        try {
            repositorio.eliminarCliente(seleccionado.getRut());
            if (clienteEnEdicion != null && clienteEnEdicion.equals(seleccionado)) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Cliente " + seleccionado.getNombreCompleto() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            registros.setAll(repositorio.listarClientes());
        } catch (PersistenciaException e) {
            registros.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        clienteEnEdicion = null;
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tabla.getSelectionModel().clearSelection();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
