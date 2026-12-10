package cl.duoc.andesoutdoor.controller;

import cl.duoc.andesoutdoor.dao.PersistenciaException;
import cl.duoc.andesoutdoor.model.ArriendoEquipo;
import cl.duoc.andesoutdoor.model.Carpa;
import cl.duoc.andesoutdoor.model.Cliente;
import cl.duoc.andesoutdoor.model.Cocinilla;
import cl.duoc.andesoutdoor.model.Combustible;
import cl.duoc.andesoutdoor.model.EstadoArriendo;
import cl.duoc.andesoutdoor.model.Higienizable;
import cl.duoc.andesoutdoor.model.Relleno;
import cl.duoc.andesoutdoor.model.SacoDeDormir;
import cl.duoc.andesoutdoor.model.Temporada;
import cl.duoc.andesoutdoor.service.ReglaNegocioException;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import cl.duoc.andesoutdoor.repository.AndesRepository;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class ArriendoController {

    private final AndesRepository repositorio = new AndesRepository();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private VBox formulario;
    @FXML private javafx.scene.layout.HBox contenido;
    @FXML private Label lblFormulario;
    private Stage ventanaFormulario;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtDias;
    @FXML private TextField txtCapacidad;
    @FXML private ComboBox<Temporada> cbTemporada;
    @FXML private TextField txtConfort;
    @FXML private ComboBox<Relleno> cbRelleno;
    @FXML private TextField txtQuemadores;
    @FXML private ComboBox<Combustible> cbCombustible;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TextField txtBuscar;
    @FXML private TableView<ArriendoEquipo> tabla;
    private final javafx.collections.ObservableList<ArriendoEquipo> registros = FXCollections.observableArrayList();
    @FXML private TableColumn<ArriendoEquipo, String> colCodigo;
    @FXML private TableColumn<ArriendoEquipo, String> colTipo;
    @FXML private TableColumn<ArriendoEquipo, String> colCliente;
    @FXML private TableColumn<ArriendoEquipo, String> colEquipo;
    @FXML private TableColumn<ArriendoEquipo, String> colDetalle;
    @FXML private TableColumn<ArriendoEquipo, Integer> colDias;
    @FXML private TableColumn<ArriendoEquipo, String> colEstado;
    @FXML private TableColumn<ArriendoEquipo, String> colCosto;

    @FXML private Label lblMensaje;

    private ArriendoEquipo arriendoEnEdicion;

    @FXML
    private void initialize() {
        var filtrados = new FilteredList<>(registros);
        var ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String criterio = texto.strip().toLowerCase(Locale.ROOT);
            filtrados.setPredicate(dato -> (dato.getCodigo() + " " + dato.getTipo() + " " + dato.getCliente().getNombreCompleto() + " " + dato.getEstado())
                    .toLowerCase(Locale.ROOT).contains(criterio));
        });
        cbTipo.setItems(FXCollections.observableArrayList(Carpa.TIPO, SacoDeDormir.TIPO, Cocinilla.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbTemporada.setItems(FXCollections.observableArrayList(Temporada.values()));
        cbRelleno.setItems(FXCollections.observableArrayList(Relleno.values()));
        cbCombustible.setItems(FXCollections.observableArrayList(Combustible.values()));

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colEquipo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colDias.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDias()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getDescripcion()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoTotal())));
        tabla.setPlaceholder(new Label("No hay arriendos registrados."));

        contenido.getChildren().remove(formulario);
        limpiarFormulario();
        cargarTabla();
    }

    /** Se ejecuta al desplegar la lista de clientes, para incluir los registrados en la otra pestaña. */
    @FXML
    private void onMostrarClientes() {
        cargarClientes();
    }

    @FXML
    private void onRegistrar() {
        ArriendoEquipo arriendo;
        try {
            arriendo = crearArriendoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (arriendoEnEdicion == null) {
                repositorio.registrar(arriendo);
                cargarTabla();
                ventanaFormulario.close();
                mostrarExito(describir(arriendo) + " registrado correctamente. Estado inicial: Reservado.");
            } else {
                repositorio.actualizar(arriendo);
                cargarTabla();
                ventanaFormulario.close();
                mostrarExito(describir(arriendo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException | ReglaNegocioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        ArriendoEquipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un arriendo de la tabla para editar.");
            return;
        }
        arriendoEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        cbCliente.setValue(seleccionado.getCliente());
        txtMarca.setText(seleccionado.getMarca());
        txtModelo.setText(seleccionado.getModelo());
        txtDias.setText(String.valueOf(seleccionado.getDias()));
        if (seleccionado instanceof Carpa carpa) {
            txtCapacidad.setText(String.valueOf(carpa.getCapacidadPersonas()));
            cbTemporada.setValue(carpa.getTemporada());
        } else if (seleccionado instanceof SacoDeDormir saco) {
            txtConfort.setText(String.valueOf(saco.getTemperaturaConfort()));
            cbRelleno.setValue(saco.getRelleno());
        } else if (seleccionado instanceof Cocinilla cocinilla) {
            txtQuemadores.setText(String.valueOf(cocinilla.getCantidadQuemadores()));
            cbCombustible.setValue(cocinilla.getCombustible());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        abrirFormulario("Editar arriendo");
        txtMarca.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado) + ". El código y el tipo no se pueden modificar; "
                + "el estado cambia solo con Avanzar estado.");
    }

    @FXML
    private void onCancelar() {
        ventanaFormulario.close();
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        abrirFormulario("Registrar arriendo");
    }

    private void abrirFormulario(String titulo) {
        cargarClientes();
        lblFormulario.setText("");
        ventanaFormulario = new Stage();
        ventanaFormulario.initOwner(tabla.getScene().getWindow());
        ventanaFormulario.initModality(Modality.WINDOW_MODAL);
        ventanaFormulario.setTitle(titulo);
        StackPane contenedor = new StackPane(formulario);
        contenedor.setPadding(new Insets(18));
        Scene escena = new Scene(contenedor, 490, 640);
        escena.getStylesheets().addAll(tabla.getScene().getStylesheets());
        ventanaFormulario.setScene(escena);
        ventanaFormulario.setOnHidden(evento -> {
            contenedor.getChildren().clear();
            limpiarFormulario();
        });
        ventanaFormulario.show();
    }

    @FXML
    private void onNuevoCliente() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(ventanaFormulario);
        dialogo.setTitle("Registrar cliente");
        dialogo.getDialogPane().getStylesheets().addAll(ventanaFormulario.getScene().getStylesheets());
        ButtonType guardar = new ButtonType("Registrar", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, ButtonType.CANCEL);
        TextField rut = new TextField();
        TextField nombre = new TextField();
        TextField telefono = new TextField();
        Label aviso = new Label();
        aviso.setWrapText(true);
        GridPane campos = new GridPane();
        campos.setHgap(10);
        campos.setVgap(8);
        campos.addRow(0, new Label("RUT"), rut);
        campos.addRow(1, new Label("Nombre completo"), nombre);
        campos.addRow(2, new Label("Teléfono"), telefono);
        campos.add(aviso, 0, 3, 2, 1);
        dialogo.getDialogPane().setContent(campos);
        dialogo.getDialogPane().lookupButton(guardar).addEventFilter(javafx.event.ActionEvent.ACTION, evento -> {
            try {
                Cliente cliente = new Cliente(rut.getText(), nombre.getText(), telefono.getText());
                repositorio.registrar(cliente);
                cargarClientes();
                cbCliente.setValue(cliente);
            } catch (IllegalArgumentException | PersistenciaException ex) {
                aviso.setText(ex.getMessage());
                evento.consume();
            }
        });
        dialogo.showAndWait();
    }

    @FXML
    private void onEliminar() {
        ArriendoEquipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un arriendo de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el arriendo " + seleccionado.getCodigo() + "?", ButtonType.CANCEL, ButtonType.OK);
        confirmacion.initOwner(tabla.getScene().getWindow());
        confirmacion.getDialogPane().getStylesheets().addAll(tabla.getScene().getStylesheets());
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            repositorio.eliminarArriendo(seleccionado.getCodigo());
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        ArriendoEquipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un arriendo de la tabla para avanzar su estado.");
            return;
        }
        try {
            EstadoArriendo nuevo = repositorio.avanzarEstado(seleccionado.getCodigo());
            cargarTabla();
            mostrarExito(describir(seleccionado) + " ahora está " + nuevo.getDescripcion() + ".");
        } catch (PersistenciaException | ReglaNegocioException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onVerLimpieza() {
        ArriendoEquipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un arriendo de la tabla para ver su procedimiento de limpieza.");
            return;
        }
        if (seleccionado instanceof Higienizable higienizable) {
            mostrarInfo("Limpieza de " + describir(seleccionado) + ": " + higienizable.procedimientoLimpieza());
        } else {
            mostrarInfo(describir(seleccionado) + " no tiene procedimiento de limpieza.");
        }
    }

    private void cargarTabla() {
        try {
            registros.setAll(repositorio.listarArriendos());
        } catch (PersistenciaException e) {
            registros.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    /** Recarga la lista de clientes conservando el cliente seleccionado. */
    @FXML
    private void onSeleccionarCliente() {
        try {
            var cargador = new javafx.fxml.FXMLLoader(getClass().getResource("/cl/duoc/andesoutdoor/view/seleccionar-cliente.fxml"));
            var ventana = new javafx.stage.Stage();
            ventana.setTitle("Seleccionar cliente");
            ventana.initOwner(cbCliente.getScene().getWindow());
            ventana.initModality(javafx.stage.Modality.WINDOW_MODAL);
            ventana.setScene(new Scene(cargador.load()));
            ventana.getScene().getStylesheets().addAll(tabla.getScene().getStylesheets());
            SeleccionarClienteController selector = cargador.getController();
            selector.cargar(repositorio.listarClientes(), cbCliente.getValue());
            ventana.showAndWait();
            if (selector.getElegido() != null) {
                cargarClientes();
                cbCliente.setValue(selector.getElegido());
            }
        } catch (java.io.IOException | PersistenciaException ex) {
            mostrarError("No se pudo abrir el selector de clientes: " + ex.getMessage());
        }
    }

    private void cargarClientes() {
        Cliente seleccionado = cbCliente.getValue();
        try {
            cbCliente.setItems(FXCollections.observableArrayList(repositorio.listarClientes()));
            cbCliente.setValue(seleccionado);
        } catch (PersistenciaException e) {
            cbCliente.getItems().clear();
            mostrarError("Error al leer los clientes: " + e.getMessage());
        }
    }

    private ArriendoEquipo crearArriendoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de equipo.");
        }
        String codigo = txtCodigo.getText();
        Cliente cliente = cbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona el cliente del arriendo.");
        }
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int dias = leerEntero(txtDias.getText(), "Los días de arriendo deben ser un número entero entre 1 y 30.");

        if (Carpa.TIPO.equals(tipo)) {
            int capacidad = leerEntero(txtCapacidad.getText(),
                    "La capacidad debe ser un número entero entre 1 y 8 personas.");
            return new Carpa(codigo, marca, modelo, dias, cliente, capacidad, cbTemporada.getValue());
        }
        if (SacoDeDormir.TIPO.equals(tipo)) {
            int confort = leerEntero(txtConfort.getText(),
                    "La temperatura de confort debe ser un número entero entre -25 y 15 °C.");
            return new SacoDeDormir(codigo, marca, modelo, dias, cliente, confort, cbRelleno.getValue());
        }
        int quemadores = leerEntero(txtQuemadores.getText(),
                "La cantidad de quemadores debe ser un número entero entre 1 y 4.");
        return new Cocinilla(codigo, marca, modelo, dias, cliente, quemadores, cbCombustible.getValue());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esCarpa = Carpa.TIPO.equals(cbTipo.getValue());
        boolean esSaco = SacoDeDormir.TIPO.equals(cbTipo.getValue());
        boolean esCocinilla = Cocinilla.TIPO.equals(cbTipo.getValue());
        txtCapacidad.setDisable(!esCarpa);
        cbTemporada.setDisable(!esCarpa);
        txtConfort.setDisable(!esSaco);
        cbRelleno.setDisable(!esSaco);
        txtQuemadores.setDisable(!esCocinilla);
        cbCombustible.setDisable(!esCocinilla);
    }

    private void limpiarFormulario() {
        arriendoEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        cbCliente.setValue(null);
        txtMarca.clear();
        txtModelo.clear();
        txtDias.clear();
        txtCapacidad.clear();
        cbTemporada.setValue(null);
        txtConfort.clear();
        cbRelleno.setValue(null);
        txtQuemadores.clear();
        cbCombustible.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(false);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(ArriendoEquipo arriendo) {
        return arriendo.getCodigo() + " (" + arriendo.getTipo() + ")";
    }

    private String formatearCosto(int costo) {
        return String.format(LOCALE_CL, "$%,d", costo);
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
        if (ventanaFormulario != null && ventanaFormulario.isShowing()) {
            lblFormulario.setStyle(lblMensaje.getStyle());
            lblFormulario.setText(mensaje);
        }
    }
}
